package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class EMitraRepository(private val db: EMitraDatabase) {
    private val serviceDao = db.eMitraServiceDao()
    private val bookingDao = db.doorstepBookingDao()
    private val userProfileDao = db.userProfileDao()
    private val notificationDao = db.userNotificationDao()

    val allServices: Flow<List<EMitraService>> = serviceDao.getAllServices()
    val allBookings: Flow<List<DoorstepBooking>> = bookingDao.getAllBookings()
    val allProfiles: Flow<List<UserProfile>> = userProfileDao.getAllUserProfiles()

    fun getNotifications(phone: String): Flow<List<UserNotification>> {
        return notificationDao.getNotificationsByPhone(phone)
    }

    suspend fun createNotification(notification: UserNotification) {
        notificationDao.insertNotification(notification)
    }

    suspend fun markNotificationAsRead(id: Int) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllAsRead(phone: String) {
        notificationDao.markAllAsRead(phone)
    }

    suspend fun deleteNotification(id: Int) {
        notificationDao.deleteNotificationById(id)
    }

    suspend fun clearAllNotifications(phone: String) {
        notificationDao.clearAllNotifications(phone)
    }

    fun getBookingsForCustomer(phone: String): Flow<List<DoorstepBooking>> {
        return bookingDao.getBookingsByPhone(phone)
    }

    fun getBookingsForOperator(operatorId: String): Flow<List<DoorstepBooking>> {
        return bookingDao.getBookingsByOperator(operatorId)
    }

    suspend fun getProfileById(id: String): UserProfile? {
        return userProfileDao.getUserProfileById(id)
    }

    suspend fun saveProfile(profile: UserProfile) {
        userProfileDao.insertUserProfile(profile)
    }

    suspend fun createBooking(booking: DoorstepBooking) {
        bookingDao.insertBooking(booking)
    }

    suspend fun updateStatusAndOperator(id: Int, status: String, remark: String, operatorId: String, operatorName: String) {
        bookingDao.updateBookingStatusAndOperator(id, status, remark, operatorId, operatorName)
    }

    suspend fun updateStatusOnly(id: Int, status: String, remark: String) {
        bookingDao.updateBookingStatusOnly(id, status, remark)
    }

    suspend fun updatePaymentStatus(id: Int, paymentStatus: String) {
        bookingDao.updatePaymentStatus(id, paymentStatus)
    }

    suspend fun deleteBooking(id: Int) {
        bookingDao.deleteBookingById(id)
    }

    suspend fun addService(service: EMitraService) {
        serviceDao.insertService(service)
    }

    suspend fun deleteService(id: Int) {
        serviceDao.deleteServiceById(id)
    }

    // Prepopulate services and default profiles if database is empty
    suspend fun prepopulateIfNeeded() {
        val servicesList = serviceDao.getAllServices().first()
        if (servicesList.isEmpty()) {
            val defaultServices = listOf(
                EMitraService(
                    nameHindi = "जाति प्रमाण पत्र आवेदन",
                    nameEnglish = "Caste Certificate Application",
                    categoryHindi = "राजस्व विभाग व प्रमाणपत्र",
                    categoryEnglish = "Revenue & Certificates",
                    directLink = "https://sso.rajasthan.gov.in/",
                    descriptionHindi = "राजस्थान राज्य में जाति प्रमाण पत्र (SC/ST/OBC/EWS) बनवाने के लिए ऑनलाइन आवेदन और सत्यापन।",
                    descriptionEnglish = "Online application and verification for various Caste certificates (SC/ST/OBC/EWS) in Rajasthan.",
                    requiredDocumentsHindi = "1. राशन कार्ड की प्रतिलिपि\n2. आधार कार्ड और जन आधार कार्ड\n3. परिवार के किसी सदस्य का पुराना जाति प्रमाण पत्र या शजरा\n4. स्व-घोषणा पत्र (तहसीलदार / पटवारी द्वारा सत्यापित)\n5. प्रार्थी का रंगीन पासपोर्ट फोटो",
                    requiredDocumentsEnglish = "1. Copy of Ration Card\n2. Aadhaar & Jan Aadhaar card\n3. Family member's old caste certificate\n4. Self declaration (Verified by Patwari / Tehsildar)\n5. Applicant's passport photo"
                ),
                EMitraService(
                    nameHindi = "मूल निवास प्रमाण पत्र",
                    nameEnglish = "Bonafide/Domicile Certificate",
                    categoryHindi = "राजस्व विभाग व प्रमाणपत्र",
                    categoryEnglish = "Revenue & Certificates",
                    directLink = "https://sso.rajasthan.gov.in/",
                    descriptionHindi = "यह प्रमाणित करने के लिए कि आप राजस्थान के स्थायी निवासी हैं, डिजिटल प्रमाण पत्र हेतु आवेदन।",
                    descriptionEnglish = "Apply for residence proof digital certificate proving permanent domicile in the state of Rajasthan.",
                    requiredDocumentsHindi = "1. मतदाता सूची में नाम / भूमि रजिस्ट्री दस्तावेज़ / 10 साल पुराना बिजली बिल\n2. जन आधार कार्ड और आधार कार्ड\n3. प्रार्थी या पिता की शैक्षणिक योग्यता अंकतालिका (10वीं/12वीं)\n4. पटवारी सत्यापन पत्र\n5. पासपोर्ट फोटो",
                    requiredDocumentsEnglish = "1. Voter ID / Land registry / 10-year resident electricity bill\n2. Aadhaar Card and Jan Aadhaar\n3. Educational marksheets of applicant or parent (10th/12th)\n4. Patwari verification form\n5. Passport photo"
                ),
                EMitraService(
                    nameHindi = "आधार कार्ड सभी सेवाएँ",
                    nameEnglish = "Aadhaar Card All Services",
                    categoryHindi = "यूआईडीएआई सेवाएं (Aadhaar)",
                    categoryEnglish = "UIDAI Aadhaar Services",
                    directLink = "https://myaadhaar.uidai.gov.in/",
                    descriptionHindi = "आधार कार्ड डाउनलोड, नया पता सुधार, लिंक मोबाइल की पुष्टि करना तथा पीवीसी आधार कार्ड ऑनलाइन ऑर्डर करना।",
                    descriptionEnglish = "Aadhaar card download, physical PVC card order, mobile linkage confirmation, and demographic address correction.",
                    requiredDocumentsHindi = "1. पुराना आधार कार्ड नंबर\n2. लिंक मोबाइल नंबर (ओटीपी हेतु)\n3. पता सुधार के लिए वैध प्रमाण पत्र (जैसे राशन कार्ड, वोटर आईडी)",
                    requiredDocumentsEnglish = "1. Previous Aadhaar Number\n2. Registered mobile with OTP accessibility\n3. Address correction support credentials (e.g., Voter ID)"
                ),
                EMitraService(
                    nameHindi = "मतदाता पहचान पत्र सेवाएँ",
                    nameEnglish = "Voter ID All Services",
                    categoryHindi = "निर्वाचन विभाग (Voter)",
                    categoryEnglish = "Election Services",
                    directLink = "https://voters.eci.gov.in/",
                    descriptionHindi = "नया वोटर लिस्ट में नाम जोड़ना, पुराने वोटर कार्ड का ऑनलाइन डिजिटल सुधार तथा ई-एपिक डाउनलोड।",
                    descriptionEnglish = "New voter enrollment, correction of age or address, and high-quality e-EPIC card digital download.",
                    requiredDocumentsHindi = "1. आयु प्रमाण पत्र (10वीं मार्कशीट / जन्म प्रमाण)\n2. पासपोर्ट आकार का रंगीन फोटो\n3. निवास प्रमाण पत्र (बिजली बिल / आधार कार्ड)",
                    requiredDocumentsEnglish = "1. Age proof (10th marksheet or Birth certificate)\n2. Passport size color photo\n3. Address proof (Electricity Bill / Aadhaar Card)"
                ),
                EMitraService(
                    nameHindi = "नया पैन कार्ड व सुधार सेवाएँ",
                    nameEnglish = "PAN Card All Services",
                    categoryHindi = "आयकर विभाग (PAN)",
                    categoryEnglish = "Income Tax Services",
                    directLink = "https://www.onlineservices.nsdl.com/",
                    descriptionHindi = "नया पैन कार्ड आवेदन (कागजी या बिना दस्तखत डिजिटल), पैन-आधार लिंकिंग तथा कार्ड विवरण में सुधार।",
                    descriptionEnglish = "Application for fresh PAN Card (physical or paperless e-PAN), Aadhaar connection validation, and card correction.",
                    requiredDocumentsHindi = "1. आधार कार्ड (अनिवार्य)\n2. दो पासपोर्ट रंगीन फोटो (भौतिक आवेदन हेतु)\n3. आधार लिंक मोबाइल ओटीपी सत्यापन",
                    requiredDocumentsEnglish = "1. Aadhaar Card (Mandatory)\n2. Two passport size photographs (for traditional mode)\n3. Aadhaar connected mobile number (for e-Signature OTP)"
                ),
                EMitraService(
                    nameHindi = "राशन कार्ड सभी सेवाएँ",
                    nameEnglish = "Ration Card All Services",
                    categoryHindi = "खाद्य विभाग (Ration)",
                    categoryEnglish = "Food & Civil Supplies",
                    directLink = "https://food.rajasthan.gov.in/",
                    descriptionHindi = "नया राशन कार्ड प्राप्त करने, परिवार का नाम जुड़वाने या पुराना नाम कटवाने व संशोधन के लिए ऑनलाइन प्रक्रिया।",
                    descriptionEnglish = "Process for obtaining new ration card, adding or deleting family member names, or correcting records.",
                    requiredDocumentsHindi = "1. पुराने राशन कार्ड की एनओसी (नाम कटवाने हेतु संशोधन के लिए)\n2. परिवार के सभी सदस्यों का आधार कार्ड\n3. जन आधार कार्ड अनिवार्य\n4. नवविवाहितों के लिए विवाह प्रमाण पत्र\n5. मुखिया की दो पासपोर्ट फोटो",
                    requiredDocumentsEnglish = "1. NOC of previous ration card (for member transfer)\n2. Aadhaar Cards of all members\n3. Jan Aadhaar Card\n4. Marriage Certificate (for addition of spouse)\n5. Two Passport photos of Head of Household"
                ),
                EMitraService(
                    nameHindi = "जन आधार कार्ड नामांकन / सुधार",
                    nameEnglish = "Jan Aadhaar Card Registration/Updates",
                    categoryHindi = "आयोजना विभाग (Jan Aadhaar)",
                    categoryEnglish = "Planning Department",
                    directLink = "https://janadhaar.rajasthan.gov.in/",
                    descriptionHindi = "राजस्थान सरकार की सभी योजनाओं का एकमुश्त नकद व गैर-नकद लाभ प्राप्त करने का मुख्य कार्ड।",
                    descriptionEnglish = "Primary identification card used to receive unified financial and welfare benefits from Rajasthan State government.",
                    requiredDocumentsHindi = "1. प्रत्येक सदस्य का आधार कार्ड\n2. परिवार की मुख्य महिला सदस्या का बैंक खाता डायरी मुखपृष्ठ\n3. राशन कार्ड और मतदाता पहचान पत्र (वैकल्पिक)\n4. सभी सदस्यों की व्यक्तिगत तस्वीरें\n5. चालू मोबाइल नंबर",
                    requiredDocumentsEnglish = "1. Aadhaar Cards of all family members\n2. Bank passbook of female head of household\n3. Ration Card and Voter ID\n4. Passport photos of all members\n5. Active mobile number"
                ),
                EMitraService(
                    nameHindi = "एसएसओ लॉगिन और नागरिक पंजीकरण (SSO ID)",
                    nameEnglish = "SSO ID Portal Registration & Login",
                    categoryHindi = "सरकारी लॉगिन और योजनाएं",
                    categoryEnglish = "SSO & Govt Portals",
                    directLink = "https://sso.rajasthan.gov.in/",
                    descriptionHindi = "राजस्थान सिंगल साइन-ऑन (SSO) के माध्यम से सभी नागरिक सेवाओं हेतु नयी आईडी बनाना और पुराने पासवर्ड दुरुस्त करना।",
                    descriptionEnglish = "Create new SSO ID profile and resolve login credentials password recovery for all e-Mitra digital services.",
                    requiredDocumentsHindi = "1. आधार कार्ड या जन आधार कार्ड\n2. चालू मोबाइल नंबर\n3. ईमेल आईडी",
                    requiredDocumentsEnglish = "1. Aadhaar or Jan Aadhaar Card\n2. Active Mobile Number\n3. Email ID"
                ),
                EMitraService(
                    nameHindi = "जन सूचना पोर्टल योजना स्टेटस (Jan Suchna)",
                    nameEnglish = "Jan Suchna Portal Scheme Inquiries",
                    categoryHindi = "सरकारी लॉगिन और योजनाएं",
                    categoryEnglish = "SSO & Govt Portals",
                    directLink = "https://jansuchna.rajasthan.gov.in/",
                    descriptionHindi = "राजस्थान सरकार की 150+ योजनाओं और विभागों की विस्तृत जानकारी, लाभार्थी सूची तथा स्वयं का स्टेटस देखना।",
                    descriptionEnglish = "Examine detailed guidelines, beneficiary status tracking, and department listings for 150+ schemes in Rajasthan.",
                    requiredDocumentsHindi = "1. आधार नंबर या जन आधार नंबर\n2. योजना संबंधित विवरण (जैसे पीपीओ नंबर, राशन कार्ड नंबर)",
                    requiredDocumentsEnglish = "1. Aadhaar or Jan Aadhaar number\n2. Scheme identifiers (e.g., PPO number, Ration card number)"
                ),
                EMitraService(
                    nameHindi = "सभी योजनाओं का स्टेटस चेक",
                    nameEnglish = "Application Status Check All Services",
                    categoryHindi = "ट्रैकिंग व स्थिति",
                    categoryEnglish = "Tracking Services",
                    directLink = "https://sso.rajasthan.gov.in/",
                    descriptionHindi = "जाति, मूल निवास प्रमाण पत्र, जन आधार आवेदन या पेंशन वेरिफिकेशन की ताज़ा स्थिति की ऑनलाइन जांच।",
                    descriptionEnglish = "Perform secure realtime tracking for ongoing caste certificates, domicile credentials, or old-age pension approvals.",
                    requiredDocumentsHindi = "1. आवेदन प्राप्त ऑनलाइन रसीद संख्या / टोकन संख्या (Token Number)\n2. पंजीकृत मोबाइल नंबर",
                    requiredDocumentsEnglish = "1. Application/Token Number issued\n2. Registered mobile number"
                ),
                EMitraService(
                    nameHindi = "नवीनतम सरकारी नौकरियां (भर्ती फॉर्म)",
                    nameEnglish = "Latest Government Recruitment Forms",
                    categoryHindi = "रोजगार व शिक्षा",
                    categoryEnglish = "Jobs & Education",
                    directLink = "https://rsmssb.rajasthan.gov.in/",
                    descriptionHindi = "राजस्थान कर्मचारी चयन बोर्ड (RSMSSB), RPSC और पुलिस भर्ती के ऑनलाइन सरकारी नौकरी फॉर्म भरना।",
                    descriptionEnglish = "Apply for latest online state recruitment forms for RSSB, RPSC, State Police & central jobs.",
                    requiredDocumentsHindi = "1. विज्ञापन नंबर / एसएसओ आईडी (SSO ID) लॉगिन पासवर्ड\n2. शैक्षणिक योग्यता अंकतालिकाएं (10वीं, 12वीं, कॉलेज डिग्री/डिप्लोमा)\n3. जाति और श्रेणी प्रमाण पत्र (यदि लागू हो)\n4. स्कैन की गई नई फोटो और डिजिटल हस्ताक्षर\n5. ओटीआर (One Time Registration) रसीद",
                    requiredDocumentsEnglish = "1. Recruitment notification/SSO ID login details\n2. Educational qualification certificates (10th/12th/Degree/Diploma)\n3. Category certificate (SC/ST/OBC/EWS)\n4. Scanned formal photo and clean digital signature\n5. One-Time Registration details"
                ),
                EMitraService(
                    nameHindi = "चिरंजीवी / आयुष्मान भारत कार्ड",
                    nameEnglish = "Chiranjeevi / Ayushman Bharat Card",
                    categoryHindi = "चिकित्सा एवं स्वास्थ्य",
                    categoryEnglish = "Medical & Health Support",
                    directLink = "https://sso.rajasthan.gov.in/",
                    descriptionHindi = "₹25 लाख तक का सालाना कैशलेस इलाज सरकारी व निजी संबद्ध अस्पतालों में पाने का मुख्य स्वास्थ्य कार्ड।",
                    descriptionEnglish = "Unified cashless health scheme card offering premium healthcare coverage in empanelled hospitals.",
                    requiredDocumentsHindi = "1. जन आधार कार्ड\n2. जन आधार से लिंक चालू मोबाइल नंबर\n3. राशन खाद्य सुरक्षा सूची (NFSA) रसीद या लघु-सीमांत कृषक प्रमाण",
                    requiredDocumentsEnglish = "1. Jan Aadhaar Card\n2. Linked mobile number with OTP access\n3. NFSA food card details or small farmer certificate copy"
                )
            )
            for (service in defaultServices) {
                serviceDao.insertService(service)
            }
        }

        // Check and insert default demo users
        if (userProfileDao.getUserProfileById("customer_demo") == null) {
            userProfileDao.insertUserProfile(
                UserProfile(
                    id = "customer_demo",
                    role = "CUSTOMER",
                    name = "सुरेश कुमार बारूपाल",
                    mobile = "9876543210",
                    address = "वार्ड नंबर 4, उदरासर, श्री डूंगरगढ़, बीकानेर, राजस्थान (331801)",
                    username = "customer",
                    password = "1234",
                    email = "suresh@gmail.com",
                    gender = "Male",
                    dob = "15/08/1992",
                    aadharNo = "1234 5678 9012",
                    janAadharNo = "6543210987"
                )
            )
        }
        if (userProfileDao.getUserProfileById("operator_demo") == null) {
            userProfileDao.insertUserProfile(
                UserProfile(
                    id = "operator_demo",
                    role = "OPERATOR",
                    name = "पवन कुमार बारूपाल (ई-मित्र संचालक)",
                    mobile = "7231005148",
                    address = "वार्ड नंबर 1, उदरासर, श्री डूंगरगढ़, बीकानेर, राजस्थान (331801)",
                    username = "operator",
                    password = "1234"
                )
            )
        }
        if (userProfileDao.getUserProfileById("operator_bheem") == null) {
            userProfileDao.insertUserProfile(
                UserProfile(
                    id = "operator_bheem",
                    role = "OPERATOR",
                    name = "अधिकारी भीमराव",
                    mobile = "9351001719",
                    address = "जय भीम ई-मित्र डिजिटल केंद्र, उदरासर, श्री डूंगरगढ़, बीकानेर (331801)",
                    username = "BHEEM9351",
                    password = "Bhim@1719"
                )
            )
        }
        val existingAdmin = userProfileDao.getUserProfileById("admin_demo")
        if (existingAdmin == null || existingAdmin.username != "pdbarupal") {
            userProfileDao.insertUserProfile(
                UserProfile(
                    id = "admin_demo",
                    role = "ADMIN",
                    name = "प्रभु दयाल (मुख्य व्यवस्थापक / एडमिन)",
                    mobile = "9351001719",
                    address = "जय भीम ई-मित्र डिजिटल केंद्र, उदरासर, राजस्थान",
                    username = "pdbarupal",
                    password = "Bhim@9351"
                )
            )
        }
    }
}
