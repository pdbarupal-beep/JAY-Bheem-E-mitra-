package com.example.ui
import kotlinx.coroutines.tasks.await

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

sealed class Screen {
    object Home : Screen()
    data class ServiceDetail(val service: EMitraService) : Screen()
    data class BookingForm(val service: EMitraService) : Screen()
    object MyBookings : Screen()
    object SupportHelp : Screen()
    object WebPortal : Screen()
    object PaymentQr : Screen()
    object OperatorDashboard : Screen()
    object AdminDashboard : Screen()
    object Login : Screen()
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class EMitraViewModel(application: Application) : AndroidViewModel(application) {

    private val db = EMitraDatabase.getDatabase(application)
    private val repository = EMitraRepository(db)

    // Language State: "HINDI" or "ENGLISH"
    private val _currentLanguage = MutableStateFlow("HINDI")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Current Screen Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Login)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Active Selected Profile Panel
    private val _activeRole = MutableStateFlow("CUSTOMER") // "CUSTOMER", "OPERATOR", "ADMIN"
    val activeRole: StateFlow<String> = _activeRole.asStateFlow()

    // Active User Information
    private val _currentProfile = MutableStateFlow<UserProfile?>(null)
    val currentProfile: StateFlow<UserProfile?> = _currentProfile.asStateFlow()

    // Database flows
    val services: StateFlow<List<EMitraService>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<DoorstepBooking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProfiles: StateFlow<List<UserProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered bookings
    val customerBookings: StateFlow<List<DoorstepBooking>> = _currentProfile
        .flatMapLatest { profile ->
            profile?.let { repository.getBookingsForCustomer(it.mobile) } ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val operatorBookings: StateFlow<List<DoorstepBooking>> = _currentProfile
        .flatMapLatest { profile ->
            if (profile != null) {
                // If it is main operator, they see either assigned or all pending bookings
                repository.allBookings.map { list ->
                    list.filter { it.operatorId == profile.id || it.operatorId.isEmpty() }
                }
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Real-time Notifications for Logged-In Customer
    val userNotifications: StateFlow<List<UserNotification>> = _currentProfile
        .flatMapLatest { profile ->
            profile?.let { repository.getNotifications(it.mobile) } ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active in-app alert notifier
    private val _activeRealtimeAlert = MutableStateFlow<UserNotification?>(null)
    val activeRealtimeAlert: StateFlow<UserNotification?> = _activeRealtimeAlert.asStateFlow()

    fun dismissRealtimeAlert() {
        _activeRealtimeAlert.value = null
    }

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            val phone = _currentProfile.value?.mobile ?: return@launch
            repository.markAllAsRead(phone)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            val phone = _currentProfile.value?.mobile ?: return@launch
            repository.clearAllNotifications(phone)
        }
    }

    // Simulating Secure Document Upload State (Can store simulated template name)
    private val _selectedUploadDocName = MutableStateFlow<String?>(null)
    val selectedUploadDocName: StateFlow<String?> = _selectedUploadDocName.asStateFlow()

    init {
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
            // Set starting state with no profile loaded initially, forcing Login screen
            _currentProfile.value = null
        }
    }

    fun secureLogin(usernameInput: String, passwordInput: String, role: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (role == "ADMIN") {
                val isCorrectAdmin = usernameInput.trim().equals("pdbarupal", ignoreCase = true) && passwordInput == "Bhim@9351"
                if (!isCorrectAdmin) {
                    onResult(false, "")
                    return@launch
                }
            }
            
            // Generate a valid email from the username
            val email = if (usernameInput.contains("@")) usernameInput.trim() else "${usernameInput.replace(Regex("[^a-zA-Z0-9]"), "")}@emitra.in"
            
            try {
                // Try Firebase Auth First
                com.google.firebase.auth.FirebaseAuth.getInstance().signInWithEmailAndPassword(email, passwordInput).await()
                finishLocalLogin(usernameInput, passwordInput, role, onResult)
            } catch (e: Exception) {
                // Fallback to local auth if Firebase is not configured or fails
                finishLocalLogin(usernameInput, passwordInput, role, onResult)
            }
        }
    }

    private fun finishLocalLogin(usernameInput: String, passwordInput: String, role: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val profiles = repository.allProfiles.first()
            val matchedProfile = profiles.find {
                it.username.equals(usernameInput.trim(), ignoreCase = true) &&
                it.password == passwordInput &&
                it.role == role
            }
            if (matchedProfile != null) {
                if (role == "OPERATOR" && matchedProfile.ipAddress == "PENDING") {
                    onResult(false, "PENDING_APPROVAL")
                    return@launch
                }
                _currentProfile.value = matchedProfile
                _activeRole.value = role
                navigateToHomeForRole(role)
                onResult(true, matchedProfile.name)
            } else {
                onResult(false, "")
            }
        }
    }

    // OTP Verification System state variables
    private val _sentOtp = MutableStateFlow<String?>(null)
    val sentOtp: StateFlow<String?> = _sentOtp.asStateFlow()

    private val _otpVerificationState = MutableStateFlow(false)
    val otpVerificationState: StateFlow<Boolean> = _otpVerificationState.asStateFlow()

    fun sendOtp(phone: String): String {
        // Generates a simple, robust 4-digit numeric code
        val otpCode = (1000..9999).random().toString()
        _sentOtp.value = otpCode
        _otpVerificationState.value = false
        return otpCode
    }

    fun verifyOtp(enteredOtp: String): Boolean {
        val isValid = _sentOtp.value != null && _sentOtp.value == enteredOtp
        if (isValid) {
            _otpVerificationState.value = true
        }
        return isValid
    }

    fun clearOtpState() {
        _sentOtp.value = null
        _otpVerificationState.value = false
    }

    fun payAndGenerateOperatorId(
        fullName: String,
        phone: String,
        selectedUsername: String,
        selectedPass: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val profiles = repository.allProfiles.first()
            val exists = profiles.any { it.username.equals(selectedUsername, ignoreCase = true) }
            if (exists) {
                onResult(false, "Username already exists")
            } else {
                try {
                    val email = if (selectedUsername.contains("@")) selectedUsername.trim() else "${selectedUsername.replace(Regex("[^a-zA-Z0-9]"), "")}@emitra.in"
                    com.google.firebase.auth.FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, selectedPass).await()
                } catch (e: Exception) {
                    // Ignore firebase error if not setup
                }
                val newOperator = UserProfile(
                    id = "opr_" + System.currentTimeMillis(),
                    role = "OPERATOR",
                    name = fullName,
                    mobile = phone,
                    address = "जय भीम डिजिटल ई-मित्र संचालक (प्रीमियम)",
                    username = selectedUsername,
                    password = selectedPass,
                    referralCode = "OPR-$phone",
                    earnings = 0,
                    ipAddress = "PENDING"
                )
                repository.saveProfile(newOperator)
                onResult(true, "Created official operator successfully. ID: $selectedUsername")
            }
        }
    }

    fun approveOperator(profileId: String) {
        viewModelScope.launch {
            val profile = repository.getProfileById(profileId)
            if (profile != null) {
                val approved = profile.copy(ipAddress = "APPROVED")
                repository.saveProfile(approved)
            }
        }
    }

    fun addOperatorByProfile(
        name: String,
        phone: String,
        address: String,
        usernameInput: String,
        passwordInput: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val profiles = repository.allProfiles.first()
            val exists = profiles.any { it.username.equals(usernameInput, ignoreCase = true) }
            if (exists) {
                onResult(false)
            } else {
                try {
                    val email = if (usernameInput.contains("@")) usernameInput.trim() else "${usernameInput.replace(Regex("[^a-zA-Z0-9]"), "")}@emitra.in"
                    com.google.firebase.auth.FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, passwordInput).await()
                } catch (e: Exception) {
                    // Ignore firebase error if not setup
                }
                val newOperator = UserProfile(
                    id = "opr_" + System.currentTimeMillis(),
                    role = "OPERATOR",
                    name = name,
                    mobile = phone,
                    address = address,
                    username = usernameInput,
                    password = passwordInput,
                    referralCode = "OPR-$phone",
                    earnings = 0
                )
                repository.saveProfile(newOperator)
                onResult(true)
            }
        }
    }

    fun registerCustomer(
        name: String,
        phone: String,
        address: String,
        usernameInput: String,
        passwordInput: String,
        aadharCard: String = "",
        janAadhar: String = "",
        userEmail: String = "",
        userDob: String = "",
        userGender: String = "",
        referredByMobile: String = "",
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val profiles = repository.allProfiles.first()
            val exists = profiles.any { it.username.equals(usernameInput, ignoreCase = true) }
            if (exists) {
                onResult(false)
            } else {
                try {
                    val emailForFirebase = if (userEmail.isNotBlank() && userEmail.contains("@")) userEmail.trim()
                        else if (usernameInput.contains("@")) usernameInput.trim() 
                        else "${usernameInput.replace(Regex("[^a-zA-Z0-9]"), "")}@emitra.in"
                    com.google.firebase.auth.FirebaseAuth.getInstance().createUserWithEmailAndPassword(emailForFirebase, passwordInput).await()
                } catch (e: Exception) {
                    // Ignore firebase error if not setup
                }
                val myReferralCode = "JAYBHEEM-$phone"
                val newProfile = UserProfile(
                    id = "cust_" + System.currentTimeMillis(),
                    role = "CUSTOMER",
                    name = name,
                    mobile = phone,
                    address = address,
                    username = usernameInput,
                    password = passwordInput,
                    aadharNo = aadharCard,
                    janAadharNo = janAadhar,
                    email = userEmail,
                    dob = userDob,
                    gender = userGender,
                    referralCode = myReferralCode,
                    earnings = 0
                )
                repository.saveProfile(newProfile)

                // If referred by someone, credit them ₹20
                if (referredByMobile.isNotEmpty()) {
                    val referrer = profiles.find { 
                        it.mobile == referredByMobile || 
                        it.referralCode.equals(referredByMobile, ignoreCase = true) 
                    }
                    if (referrer != null) {
                        val updatedReferrer = referrer.copy(earnings = referrer.earnings + 20)
                        repository.saveProfile(updatedReferrer)
                    }
                }

                _currentProfile.value = newProfile
                _activeRole.value = "CUSTOMER"
                _currentScreen.value = Screen.Home
                onResult(true)
            }
        }
    }

    fun logout() {
        _currentProfile.value = null
        _currentScreen.value = Screen.Login
    }

    fun updateFullCustomerProfile(
        name: String,
        mobile: String,
        address: String,
        email: String,
        gender: String,
        dob: String,
        aadharNo: String,
        janAadharNo: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val current = _currentProfile.value ?: return@launch
            val updated = current.copy(
                name = name,
                mobile = mobile,
                address = address,
                email = email,
                gender = gender,
                dob = dob,
                aadharNo = aadharNo,
                janAadharNo = janAadharNo
            )
            repository.saveProfile(updated)
            _currentProfile.value = updated
            onComplete()
        }
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == "HINDI") "ENGLISH" else "HINDI"
    }

    fun setLanguage(lang: String) {
        if (lang == "HINDI" || lang == "ENGLISH") {
            _currentLanguage.value = lang
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectSimulatedDoc(docName: String) {
        _selectedUploadDocName.value = docName
    }

    fun clearSimulatedDoc() {
        _selectedUploadDocName.value = null
    }

    fun loadProfile(profileId: String) {
        viewModelScope.launch {
            val profile = repository.getProfileById(profileId)
            if (profile != null) {
                _currentProfile.value = profile
                _activeRole.value = profile.role
            }
        }
    }

    fun switchRoleDirectly(role: String) {
        _activeRole.value = role
        val demoId = when (role) {
            "CUSTOMER" -> "customer_demo"
            "OPERATOR" -> "operator_demo"
            "ADMIN" -> "admin_demo"
            else -> "customer_demo"
        }
        loadProfile(demoId)
        navigateToHomeForRole(role)
    }

    private fun navigateToHomeForRole(role: String) {
        when (role) {
            "CUSTOMER" -> _currentScreen.value = Screen.Home
            "OPERATOR" -> _currentScreen.value = Screen.OperatorDashboard
            "ADMIN" -> _currentScreen.value = Screen.AdminDashboard
        }
    }

    fun bookDoorstepService(
        service: EMitraService,
        name: String,
        phone: String,
        address: String,
        date: String,
        time: String,
        uploadedDoc: String,
        remark: String
    ) {
        viewModelScope.launch {
            val booking = DoorstepBooking(
                customerName = name,
                customerPhone = phone,
                address = address,
                serviceId = service.id,
                serviceNameHindi = service.nameHindi,
                serviceNameEnglish = service.nameEnglish,
                bookingDate = date,
                bookingTime = time,
                status = "PENDING",
                documentPath = uploadedDoc,
                remark = remark
            )
            repository.createBooking(booking)
            clearSimulatedDoc()
            _currentScreen.value = Screen.MyBookings
        }
    }

    fun updateBookingStatus(bookingId: Int, status: String, notes: String, operatorId: String = "", operatorName: String = "") {
        viewModelScope.launch {
            // Retrieve bookings to discover the old status and the target customer's phone
            val currentBookings = repository.allBookings.first()
            val targetBooking = currentBookings.find { it.id == bookingId }
            val oldStatus = targetBooking?.status ?: "PENDING"
            val customerPhone = targetBooking?.customerPhone ?: ""
            val serviceNameE = targetBooking?.serviceNameEnglish ?: "Service"
            val serviceNameH = targetBooking?.serviceNameHindi ?: "सेवा"

            if (operatorId.isNotEmpty()) {
                repository.updateStatusAndOperator(bookingId, status, notes, operatorId, operatorName)
            } else {
                repository.updateStatusOnly(bookingId, status, notes)
            }

            // If the status is altered, generate a persistent notification
            if (customerPhone.isNotEmpty() && oldStatus != status) {
                val notification = UserNotification(
                    customerPhone = customerPhone,
                    bookingId = bookingId,
                    serviceNameEnglish = serviceNameE,
                    serviceNameHindi = serviceNameH,
                    oldStatus = oldStatus,
                    newStatus = status,
                    remark = notes,
                    timestamp = System.currentTimeMillis(),
                    isRead = false
                )
                repository.createNotification(notification)

                // Dispatch to active real-time notifier if the targeted customer is currently logged in
                val activeCustomer = _currentProfile.value
                if (activeCustomer != null && activeCustomer.mobile == customerPhone) {
                    _activeRealtimeAlert.value = notification
                }
            }
        }
    }

    fun updatePaymentStatus(bookingId: Int, paymentStatus: String) {
        viewModelScope.launch {
            repository.updatePaymentStatus(bookingId, paymentStatus)
        }
    }

    fun deleteBooking(bookingId: Int) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
        }
    }

    fun deleteService(serviceId: Int) {
        viewModelScope.launch {
            repository.deleteService(serviceId)
        }
    }

    fun createNewService(
        nameH: String, nameE: String,
        catH: String, catE: String,
        link: String,
        descH: String, descE: String,
        docsH: String, docsE: String,
        isGov: Boolean
    ) {
        viewModelScope.launch {
            val service = EMitraService(
                nameHindi = nameH,
                nameEnglish = nameE,
                categoryHindi = catH,
                categoryEnglish = catE,
                directLink = link,
                descriptionHindi = descH,
                descriptionEnglish = descE,
                requiredDocumentsHindi = docsH,
                requiredDocumentsEnglish = docsE,
                isGovernment = isGov
            )
            repository.addService(service)
        }
    }

    fun updateProfileDetails(name: String, mobile: String, address: String) {
        viewModelScope.launch {
            val current = _currentProfile.value ?: return@launch
            val updated = current.copy(name = name, mobile = mobile, address = address)
            repository.saveProfile(updated)
            _currentProfile.value = updated
        }
    }

    // Chat states
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(
            text = "नमस्ते! मैं जय भीम ई-मित्र डिजिटल सहायक हूँ। मैं आपको आधार कार्ड, पैन कार्ड, जन आधार, राशन कार्ड, वोटर आईडी, एसएसओ और जन सूचना जैसी सरकारी सेवाओं की जानकारी दे सकता हूँ। आप मुझसे हिन्दी या English में सवाल पूछ सकते हैं।\n\nHello! I am your Jay Bheem E-Mitra digital assistant. Ask me anything about our services!",
            isUser = false
        )
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun sendChatToAI(prompt: String) {
        if (prompt.isBlank()) return
        val userMsg = ChatMessage(text = prompt, isUser = true)
        _chatMessages.update { it + userMsg }
        _isChatLoading.value = true
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // BuildConfig is generated secure key
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    _chatMessages.update { it + ChatMessage(
                        text = "सिस्टम जानकारी: जय भीम ई-मित्र डिजिटल सहायक ऑफलाइन मोड में काम कर रहा है। त्वरित सहायता के लिए कृपया व्हाट्सएप या सीधे फोन पर पवन कुमार बारूपाल से संपर्क करें (+91 7231005148)।\n\n(Note: Assistant is in offline fallback mode. Please contact Pawan Kumar Barupal directly via WhatsApp or call +91 7231005148.)",
                        isUser = false
                    ) }
                    _isChatLoading.value = false
                    return@launch
                }
                
                val urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
                val client = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                
                val systemInstruction = "You are the expert digital support assistant of 'Jay Bheem E-Mitra Center' located in Udrasar, Sri Dungargarh, Bikaner, Rajasthan (331801). " +
                        "The center is run by Pd Barupal / Pawan Kumar Barupal (Mobile: +91 7231005148, Email: Pdbarupal@gmail.com). " +
                        "Answer customer queries about standard government and digital schemes in Rajasthan including: " +
                        "1. SSO ID Portal Registration & login help\n" +
                        "2. Jan Suchna Portal and checking scheme status\n" +
                        "3. Jan Aadhaar updates and registration\n" +
                        "4. Aadhaar Card mobile linking, address updates, PVC order\n" +
                        "5. Voter ID registration and digital corrections\n" +
                        "6. PAN Card applying and linking\n" +
                        "7. Ration Card duplicate, updates, status queries\n" +
                        "8. Caste, Domicile, and pension scheme approvals\n\n" +
                        "Here is the official pricing/fee structure of Jay Bheem E-Mitra center which you must reference when answering queries about fees, charges, or pricing:\n" +
                        "- Certificates (जाति / मूल निवास / EWS): ₹300\n" +
                        "- Ration Card (नया राशन कार्ड): ₹400, (नाम जोड़ने/हटाने): ₹250, (संशोधन): ₹250\n" +
                        "- Jan Aadhaar (नया जन आधार): ₹150, (संशोधन): ₹100, (नाम जोड़ने): ₹100, (2 सदस्यों से अधिक नाम जोड़ने पर): ₹200 से ₹250\n" +
                        "- Voter ID Card (वोटर आईडी सेवा): ₹100\n" +
                        "- Aadhaar Card (आधार कार्ड सेवा): ₹150\n" +
                        "- Forms (फॉर्म भरने की फीस): Actual government portal fee + ₹100 extra\n" +
                        "- Print Out Charges (प्रिंट आउट शुल्क): Aadhaar print ₹50, Voter ID print ₹50, Ration Card print ₹100, Jan Aadhaar print ₹50, Admit card print ₹20, Jamabandi (Land Record) print ₹20\n" +
                        "- Passport Photo Printing (फोटो निकालने का शुल्क): 12 photos for ₹50, 30 photos for ₹100\n\n" +
                        "Reply in a warm, friendly, local helpful tone in Hindi, Rajasthani Hindi, or Simple English. Use short bullet points to make the checklists highly legible. Always recommend contacting Pawan Kumar for doorstep assistance."

                // Assemble json request payloads
                val requestJson = org.json.JSONObject().apply {
                    val contentsArr = org.json.JSONArray().apply {
                        put(org.json.JSONObject().apply {
                            put("parts", org.json.JSONArray().apply {
                                put(org.json.JSONObject().apply {
                                    put("text", prompt)
                                })
                            })
                        })
                    }
                    put("contents", contentsArr)
                    
                    val sysInstructionObj = org.json.JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(org.json.JSONObject().apply {
                                put("text", systemInstruction)
                            })
                        })
                    }
                    put("systemInstruction", sysInstructionObj)
                }

                val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
                val requestBody = requestJson.toString().toRequestBody(mediaType)
                val request = okhttp3.Request.Builder()
                    .url(urlString)
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseBodyStr = response.body?.string()
                
                if (response.isSuccessful && responseBodyStr != null) {
                    val responseJson = org.json.JSONObject(responseBodyStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val contentObj = firstCandidate?.optJSONObject("content")
                    val partsArr = contentObj?.optJSONArray("parts")
                    val text = partsArr?.optJSONObject(0)?.optString("text")

                    val replyText = text ?: ("माफ़ कीजिये, अभी जवाब प्राप्त करने में असमर्थ हूँ। कृपया पुनः प्रयास करें।")
                    _chatMessages.update { it + ChatMessage(text = replyText, isUser = false) }
                } else {
                    _chatMessages.update { it + ChatMessage(
                        text = "सर्वर कनेक्शन में अस्थायी समस्या। कोड: ${response.code}। कृपया पुनः प्रयास करें या सीधे +91 7231005148 पर संपर्क करें।",
                        isUser = false
                    ) }
                }
            } catch (e: Exception) {
                _chatMessages.update { it + ChatMessage(
                    text = "एरर: कृपया इंटरनेट कनेक्शन की जांच करें। विस्तृत सहायता के लिए पवन कुमार बारूपाल से जुड़े (+91 7231005148)।",
                    isUser = false
                ) }
            } finally {
                _isChatLoading.value = false
            }
        }
    }
}
