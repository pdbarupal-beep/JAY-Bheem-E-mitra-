package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EMitraService
import com.example.data.DoorstepBooking
import com.example.data.UserProfile
import com.example.ui.EMitraViewModel
import com.example.ui.Screen
import com.example.ui.components.BusinessBrandingCard
import com.example.ui.components.LanguageSwitcherCard
import com.example.ui.components.IntentUtils
import com.example.ui.theme.*
import java.util.*
import coil.compose.AsyncImage
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun CustomerScreen(
    viewModel: EMitraViewModel,
    modifier: Modifier = Modifier
) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    val isHindi = currentLang == "HINDI"
    val screenState by viewModel.currentScreen.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screenState,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            }
        ) { targetScreen ->
            when (targetScreen) {
                is Screen.Home -> ServicesDirectoryList(viewModel, isHindi)
                is Screen.ServiceDetail -> ServiceDetailView(viewModel, targetScreen.service, isHindi)
                is Screen.BookingForm -> DoorstepBookingFormView(viewModel, targetScreen.service, isHindi)
                is Screen.MyBookings -> MyBookingsListView(viewModel, isHindi)
                is Screen.SupportHelp -> HelpScreen(viewModel, isHindi)
                is Screen.WebPortal -> WebPortalScreen(isHindi = isHindi)
                is Screen.PaymentQr -> PaymentQrScreen(isHindi = isHindi)
                else -> ServicesDirectoryList(viewModel, isHindi)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServicesDirectoryList(viewModel: EMitraViewModel, isHindi: Boolean) {
    val servicesList by viewModel.services.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }

    val filteredServices = servicesList.filter { service ->
        val name = if (isHindi) service.nameHindi else service.nameEnglish
        val desc = if (isHindi) service.descriptionHindi else service.descriptionEnglish
        val category = if (isHindi) service.categoryHindi else service.categoryEnglish
        
        val matchesSearch = name.contains(searchQuery, ignoreCase = true) || 
                            desc.contains(searchQuery, ignoreCase = true)
        
        val matchesCategory = selectedCategory == "ALL" || 
                              service.categoryEnglish == selectedCategory
        
        matchesSearch && matchesCategory
    }

    val categories = listOf("ALL") + servicesList.map { it.categoryEnglish }.distinct()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("services_directory_list")
            .padding(horizontal = 8.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Business branding card at top of customer dashboard
        item {
            BusinessBrandingCard(isHindi)
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Premium Interactive Language Switcher Card
        item {
            val currentLang by viewModel.currentLanguage.collectAsState()
            LanguageSwitcherCard(
                currentLanguage = currentLang,
                onLanguageChange = { newLang -> viewModel.setLanguage(newLang) },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Customer Profile card (interactive and editable persistence option)
        item {
            val currentProfile by viewModel.currentProfile.collectAsState()
            currentProfile?.let { profile ->
                CustomerDataProfileCard(viewModel = viewModel, profile = profile, isHindi = isHindi)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Live Refer and Earn Tracker + Earnings balance dashboard card
        item {
            val currentProfile by viewModel.currentProfile.collectAsState()
            currentProfile?.let { profile ->
                val context = LocalContext.current
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(SuccessGreen.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = "Earnings Icon",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isHindi) "रेफरल एवं कमाई डैशबोर्ड (Earning)" else "Refer & Earn Panel (Earning)",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isHindi) "प्रति सफल रेफरल ₹20 अर्जित करें" else "Earn ₹20 per successful sign-up",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Dynamic Earnings Tracker
                            Box(
                                modifier = Modifier
                                    .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "₹${profile.earnings}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = SuccessGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isHindi) "आपका विशिष्ट रेफरल कोड:" else "Your Unique Referral Code:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = profile.mobile,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = PrimaryBlue
                            )
                            Text(
                                text = if (isHindi) "सक्रिय" else "Active",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Sharing button
                        Button(
                            onClick = {
                                val promoMessage = if (isHindi) {
                                    "नमस्ते! जय भीम ई-मित्र डिजिटल केंद्र ऐप डाउनलोड करें और सभी सरकारी व डिजिटल सेवाओं का घर बैठे लाभ उठाएं। पंजीकरण करते समय मेरे रेफरल कोड (${profile.mobile}) का उपयोग करें और ₹20 का पेमेंट प्राप्त करें! डाउनलोड लिंक: https://play.google.com/store"
                                } else {
                                    "Hello! Download Jay Bheem e-Mitra digital service App. Add my referral code (${profile.mobile}) during sign-up to make booking. Play Store: https://play.google.com/store"
                                }
                                val shareIntent = android.content.Intent().apply {
                                    action = android.content.Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, promoMessage)
                                }
                                context.startActivity(android.content.Intent.createChooser(shareIntent, "Refer App Via"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share Tracker", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "ऐप को व्हाट्सएप/सोशल पर रेफर करें (₹20)" else "Refer App (Earn ₹20)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // Live Upgrade to Official Agent-Operator ID Card for ₹500
        item {
            val currentProfile by viewModel.currentProfile.collectAsState()
            currentProfile?.let { profile ->
                val context = LocalContext.current
                var showUpgradeDialog by remember { mutableStateOf(false) }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SecondaryOrange.copy(alpha = 0.4f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SecondaryOrange.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = "Official Badge",
                                    tint = SecondaryOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isHindi) "अधिकारी आईडी (Operator ID) प्राप्त करें" else "Become an Official Operator/Staff",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isHindi) "सक्रियता शुल्क - केवल ₹699 वन-टाइम" else "Activation fee: Just ₹699 one-time",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isHindi) 
                                "अब आप भी केवल ₹699 का पेमेंट करके घर बैठे अपनी स्वंय की ऑपरेटर आईडी तैयार कर सकते हैं और डिजिटल फॉर्म प्रबंधन का कार्य संभाल सकते हैं!" 
                            else 
                                "Instantly activate an official Operator workspace profile handle for ₹699 and start managing doorstep applications!",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { showUpgradeDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryOrange)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = "Active account", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "ऑपरेटर आईडी एक्टिवेट करें (₹699)" else "Purchase Operator ID (₹699)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                // Upgrade Dialogue Sheet
                if (showUpgradeDialog) {
                    var inputOfName by remember { mutableStateOf(profile.name) }
                    var inputOfPhone by remember { mutableStateOf(profile.mobile) }
                    var inputOfUser by remember { mutableStateOf(profile.mobile + "_OPR") }
                    var inputOfPass by remember { mutableStateOf("1234") }
                    var paymentState by remember { mutableStateOf(0) } // 0: Form inputs, 1: simulated payment page, 2: success screen

                    AlertDialog(
                        onDismissRequest = { 
                            if (paymentState != 1) showUpgradeDialog = false 
                        },
                        title = {
                            Text(
                                text = if (paymentState == 2) {
                                    if (isHindi) "भुगतान एवं एक्टिवेशन सफल!" else "Payment Gateway Approved!"
                                } else {
                                    if (isHindi) "प्रीमियम ऑपरेटर आईडी सक्रिय करें" else "e-Mitra Operator ID Setup"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = if (paymentState == 2) SuccessGreen else PrimaryBlue
                            )
                        },
                        text = {
                            Column {
                                if (paymentState == 0) {
                                    Text(
                                        text = if (isHindi) "अपनी अधिकारी आईडी क्रेडेंशियल्स दर्ज करें:" else "Specify credentials for your official role profile:",
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    )
                                    OutlinedTextField(
                                        value = inputOfName,
                                        onValueChange = { inputOfName = it },
                                        label = { Text(if (isHindi) "पूरा नाम" else "Full Name") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = inputOfPhone,
                                        onValueChange = { inputOfPhone = it },
                                        label = { Text(if (isHindi) "मोबाइल नंबर" else "Mobile Number") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = inputOfUser,
                                        onValueChange = { inputOfUser = it },
                                        label = { Text(if (isHindi) "लॉगिन यूजरनेम" else "Login Username") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = inputOfPass,
                                        onValueChange = { inputOfPass = it },
                                        label = { Text(if (isHindi) "लॉगिन पासवर्ड" else "Login Passcode") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else if (paymentState == 1) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(40.dp), color = SecondaryOrange)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (isHindi) "सुरक्षित डिजिटल पेमेंट गेटवे लोड हो रहा है... कृपया प्रतीक्षा करें (₹699.00)" else "Initializing safe portal gateway connection... (₹699.00)",
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    LaunchedEffect(Unit) {
                                        kotlinx.coroutines.delay(2000)
                                        viewModel.payAndGenerateOperatorId(inputOfName, inputOfPhone, inputOfUser, inputOfPass) { ok, msg ->
                                            paymentState = 2
                                        }
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle, 
                                        contentDescription = "Success",
                                        tint = SuccessGreen,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .align(Alignment.CenterHorizontally)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = if (isHindi) 
                                            "सफलतापूर्वक आपका ₹699 का डिजिटल गेटवे भुगतान संपन्न हुआ!\n\nआपकी अधिकारी आईडी पंजीकृत हो गई है और एडमिन प्रभु दयाल की मंजूरी के लिए लंबित है। मंजूरी मिलने के बाद ही आप लॉगिन कर सकेंगे। कृपया क्रेडेंशियल्स लिखकर रख लें:\n\nयूजरनेम: $inputOfUser\nपासवर्ड: $inputOfPass" 
                                        else 
                                            "Successful digital payment processed!\n\nYour official operator ID is registered and pending Admin Prabhu Dayal's approval. You will be able to log in once approved. Credentials details:\n\nUsername: $inputOfUser\nPassword: $inputOfPass",
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            if (paymentState == 0) {
                                Button(
                                    onClick = { paymentState = 1 },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryOrange)
                                ) {
                                    Text(if (isHindi) "₹699 का भुगतान करें" else "Pay ₹699 Securely")
                                }
                            } else if (paymentState == 2) {
                                Button(
                                    onClick = { 
                                        showUpgradeDialog = false
                                        viewModel.logout() // Force logout to log back in
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Text(if (isHindi) "लॉगआउट करें तथा अधिकारी लॉगिन करें" else "Logout & Login as Operator")
                                }
                            }
                        },
                        dismissButton = {
                            if (paymentState == 0) {
                                TextButton(onClick = { showUpgradeDialog = false }) {
                                    Text(if (isHindi) "रद्द करें" else "Cancel")
                                }
                            }
                        }
                    )
                }
            }
        }

        // Official e-Mitra Rate Chart (Tariff Board)
        item {
            OfficialRateTariffCard(viewModel = viewModel, isHindi = isHindi)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Quick Action Top Services Horizontal Row
        item {
            Text(
                text = if (isHindi) "प्रमुख ई-मित्र सेवाएँ (Top Services)" else "Top e-Mitra Services",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 4.dp)
            )
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth().testTag("top_services_row"),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val topServicesNames = listOf(
                    if(isHindi) "आधार कार्ड" else "Aadhaar Card",
                    if(isHindi) "पैन कार्ड" else "PAN Card",
                    if(isHindi) "जन आधार" else "Jan Aadhaar",
                    if(isHindi) "जाति प्रमाण पत्र" else "Caste Certificate"
                )
                val topServicesIcons = listOf(
                    Icons.Default.CreditCard,
                    Icons.Default.Badge,
                    Icons.Default.FamilyRestroom,
                    Icons.Default.Assignment
                )
                
                items(topServicesNames.size) { index ->
                    Card(
                        modifier = Modifier
                            .width(110.dp)
                            .clickable { searchQuery = topServicesNames[index] },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.15f))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(12.dp).fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(topServicesIcons[index], contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = topServicesNames[index],
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = PrimaryDarkBlue,
                                minLines = 2,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Search panel
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("search_services_input"),
                placeholder = {
                    Text(
                        text = if (isHindi) "सरकारी योजनाएं या प्रमाणपत्र ढूंढें..." else "Search Government schemes, certificates...",
                        fontSize = 14.sp
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Horizontal Category Pills Flow
        item {
            Text(
                text = if (isHindi) "श्रेणियां (Categories)" else "Service Categories",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // To keep simplicity, display 3 primary pills
                listOf(
                    Pair("ALL", if (isHindi) "सभी सेवाएँ" else "All Services"),
                    Pair("Revenue & Certificates", if (isHindi) "प्रमाण पत्र" else "Certificates"),
                    Pair("Food & Civil Supplies", if (isHindi) "राशन कार्ड" else "Food & Ration")
                ).forEach { (catId, label) ->
                    val isSelected = selectedCategory == catId
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = catId },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.testTag("filter_chip_$catId"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // List heading
        item {
            Text(
                text = if (isHindi) "ई-मित्र सेवा सूचियाँ (${filteredServices.size})" else "Available Doorstep Services (${filteredServices.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryDarkBlue,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        if (filteredServices.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "Not Found",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isHindi) "कोई सेवा नहीं मिली।" else "No matching services found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredServices) { service ->
                val serviceTitle = if (isHindi) service.nameHindi else service.nameEnglish
                val serviceDesc = if (isHindi) service.descriptionHindi else service.descriptionEnglish
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("service_card_${service.id}")
                        .clickable { viewModel.navigateTo(Screen.ServiceDetail(service)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icon Circle
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (service.isGovernment) Icons.Default.Gavel else Icons.Default.Work,
                                contentDescription = "Service Icon",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = serviceTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SecondaryOrange.copy(alpha = 0.12f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (service.isGovernment) "Gov" else "Pvt",
                                        color = SecondaryOrange,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = serviceDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceDetailView(viewModel: EMitraViewModel, service: EMitraService, isHindi: Boolean) {
    val context = LocalContext.current
    val title = if (isHindi) service.nameHindi else service.nameEnglish
    val category = if (isHindi) service.categoryHindi else service.categoryEnglish
    val desc = if (isHindi) service.descriptionHindi else service.descriptionEnglish
    val checklist = if (isHindi) service.requiredDocumentsHindi else service.requiredDocumentsEnglish

    val documentItems = remember(checklist) {
        checklist.split("\n", ",").map { it.trim() }.filter { it.isNotBlank() }
    }
    val checkedStates = remember { mutableStateMapOf<String, Boolean>() }
    
    // Initialize checked states
    LaunchedEffect(documentItems) {
        checkedStates.clear()
        documentItems.forEach { checkedStates[it] = false }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("service_detail_view")
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Back Button & Navigation
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(Screen.Home) },
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "सेवा विवरण" else "Service Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Header Card detailing Service
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Document Checklist Box (Interactive)
        item {
            val checkedCount = checkedStates.values.count { it }
            val totalCount = documentItems.size
            val progress = if (totalCount > 0) checkedCount.toFloat() / totalCount else 1f

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = "Document Checklist",
                                tint = SuccessGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "दस्तावेज़ सूची (Checklist)" else "Interactive Checklist",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDarkBlue
                            )
                        }
                        Text(
                            text = "$checkedCount / $totalCount",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isHindi) "कृपया पुष्टि करें कि आपके पास कौन से दस्तावेज तैयार हैं:" 
                               else "Please confirm which of these documents you have ready:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress bar
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SuccessGreen,
                        trackColor = Color.LightGray.copy(alpha = 0.4f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Document rows
                    documentItems.forEach { checklistItem ->
                        val isChecked = checkedStates[checklistItem] ?: false
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { checkedStates[checklistItem] = !isChecked }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checkedStates[checklistItem] = it },
                                modifier = Modifier.testTag("checkbox_${checklistItem.replace(" ", "_")}"),
                                colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = checklistItem,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isChecked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }

                    if (checkedCount == totalCount && totalCount > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Success",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isHindi) "शानदार! आपके पास सभी दस्तावेज तैयार हैं।" 
                                           else "Awesome! You have all documents ready.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Direct self-service login SSO link
        item {
            OutlinedButton(
                onClick = { IntentUtils.openExternalLink(context, service.directLink) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portal_link_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, PrimaryBlue),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Language, contentDescription = "SSO")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "स्वयं आवेदन करें (सरकारी पोर्टल)" else "Apply Yourself (SSO Link)",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Apply via doorstep operator booking
        item {
            Button(
                onClick = { viewModel.navigateTo(Screen.BookingForm(service)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_doorstep_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.HomeWork, contentDescription = "Doorstep booking")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "घर बैठे ऑपरेटर बुलाएं (बुकिंग)" else "Order Doorstep Operator Visit",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DoorstepBookingFormView(viewModel: EMitraViewModel, service: EMitraService, isHindi: Boolean) {
    val context = LocalContext.current
    val currentProfile by viewModel.currentProfile.collectAsState()
    val uploadDocName by viewModel.selectedUploadDocName.collectAsState()

    var customerName by remember { mutableStateOf(currentProfile?.name ?: "") }
    var customerPhone by remember { mutableStateOf(currentProfile?.mobile ?: "") }
    var addressInput by remember { mutableStateOf(currentProfile?.address ?: "") }
    var remarkInput by remember { mutableStateOf("") }
    
    // Default Date and Time setters
    val calendar = Calendar.getInstance()
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            selectedDate = "$dayOfMonth/${month + 1}/$year"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            selectedTime = String.format("%02d:%02d", hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    var showPaymentScreen by remember { mutableStateOf(false) }

    if (showPaymentScreen) {
        val baseFee = getServiceFee(service.nameEnglish)
        val totalFee = baseFee + 100
        val upiLink = "upi://pay?pa=prabhu-dayal01@ptyes&pn=Jay%20Bheem%20EMitra&am=$totalFee&cu=INR&tn=EMitra%20Fee"
        val qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=400x400&data=${android.net.Uri.encode(upiLink)}"

        PaymentGatewayScreen(
            serviceName = if (isHindi) service.nameHindi else service.nameEnglish,
            baseFee = baseFee,
            totalFee = totalFee,
            qrUrl = qrUrl,
            upiId = "prabhu-dayal01@ptyes",
            isHindi = isHindi,
            onPaid = {
                val visitDate = if (selectedDate.isEmpty()) "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}" else selectedDate
                val visitTime = if (selectedTime.isEmpty()) "12:00" else selectedTime
                viewModel.bookDoorstepService(
                    service = service,
                    name = customerName,
                    phone = customerPhone,
                    address = addressInput,
                    date = visitDate,
                    time = visitTime,
                    uploadedDoc = uploadDocName ?: "Verified on doorstep visit",
                    remark = if (remarkInput.isEmpty()) "Paid ₹$totalFee to prabhu-dayal01@ptyes" else "$remarkInput (Paid ₹$totalFee to prabhu-dayal01@ptyes)"
                )
                android.widget.Toast.makeText(context, if (isHindi) "भुगतान की जानकारी दर्ज हुई। बुकिंग सफल!" else "Payment details logged. Booking Successful!", android.widget.Toast.LENGTH_LONG).show()
                showPaymentScreen = false
            },
            onCancel = {
                showPaymentScreen = false
            }
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("booking_form_view")
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
        // Form Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(Screen.ServiceDetail(service)) },
                    modifier = Modifier.testTag("form_back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "घर पर सेवा बुकिंग फॉर्म" else "Book Doorstep Operator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Instructions banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SecondaryOrange.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Info", tint = SecondaryOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "बुकिंग के बाद ई-मित्र ऑपरेटर आपके पते पर आकर सभी ज़रूरी दस्तावेज़ों का भौतिक सत्यापन और बायोमेट्रिक प्रक्रिया पूरी करेंगे।" 
                               else "Post-order, our verified operator will visit your address to compile forms, scan credentials and carry out verification.",
                        fontSize = 11.sp,
                        color = SecondaryOrange,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Input Fields Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "चुनी गई सेवा: ${service.nameHindi}" else "Selected: ${service.nameEnglish}",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Client Name
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input"),
                        label = { Text(if (isHindi) "ग्राहक का पूरा नाम" else "Full Name") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Client Mobile
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input"),
                        label = { Text(if (isHindi) "मोबाइल नंबर" else "Mobile Number") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Client Address
                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_address_input"),
                        label = { Text(if (isHindi) "घर का पता (उदरासर व श्री डूंगरगढ़ क्षेत्र)" else "House Address (Udrasar & Dungargarh)") },
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Visit Schedule Date & Time Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Date picker trigger button
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isHindi) "तारिख चुनें" else "Set Date") },
                            trailingIcon = {
                                IconButton(onClick = { datePickerDialog.show() }) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Pick Date")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clickable { datePickerDialog.show() }
                                .testTag("booking_date_trigger")
                        )

                        // Time picker trigger button
                        OutlinedTextField(
                            value = selectedTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isHindi) "समय चुनें" else "Set Time") },
                            trailingIcon = {
                                IconButton(onClick = { timePickerDialog.show() }) {
                                    Icon(Icons.Default.AccessTime, contentDescription = "Pick Time")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clickable { timePickerDialog.show() }
                                .testTag("booking_time_trigger")
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Customer Remark notes
                    OutlinedTextField(
                        value = remarkInput,
                        onValueChange = { remarkInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_remark_input"),
                        label = { Text(if (isHindi) "कैफियत / अतिरिक्त टिप्पणी (वैकल्पिक)" else "Special instructs or query (Optional)") },
                        placeholder = { Text(if (isHindi) "जैसे: राशन कार्ड खो गया है, या केवल हस्ताक्षर करवाने हैं।" else "e.g. need fast submittal, or card lost.") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Secure Document Upload Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "सुरक्षित दस्तावेज़ अपलोड (वैकल्पिक)" else "Secure Document Upload (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHindi) "फॉर्म आवेदन प्रक्रिया तेज़ करने के लिए आप पहचान पत्र / राशन कार्ड की फोटो सीधे यहीं से सुरक्षित अपलोड कर सकते हैं।" 
                               else "To expedite processing, upload scans or snapshots of required credentials directly & securely.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 14.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (uploadDocName == null) {
                        // Display Upload triggers
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isHindi) "शीघ्र अपलोड की सुविधा (Simulated):" else "Demo Sandbox Uploads (For testing):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryOrange
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.selectSimulatedDoc("Adhar_Card_Demo.png") },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                    modifier = Modifier.weight(1f).testTag("upload_adhar_btn"),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.ContactPage, contentDescription = "Adhar", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isHindi) "आधार कार्ड" else "Aadhaar", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { viewModel.selectSimulatedDoc("Ration_Card_Demo.png") },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                    modifier = Modifier.weight(1f).testTag("upload_ration_btn"),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.CardMembership, contentDescription = "Ration", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isHindi) "राशन कार्ड" else "Ration", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { viewModel.selectSimulatedDoc("Education_Marksheet.pdf") },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                    modifier = Modifier.weight(1f).testTag("upload_marksheet_btn"),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.School, contentDescription = "Marksheet", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isHindi) "अंकतालिका" else "Marksheet", fontSize = 11.sp)
                                }
                            }
                        }
                    } else {
                        // Uploaded file indicator
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(SuccessGreen.copy(alpha = 0.1f))
                                .border(1.dp, SuccessGreen, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Uploaded", tint = SuccessGreen)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) "दस्तावेज़ सुरक्षित अपलोड हो चुका है" else "Securely Uploaded Ready",
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = uploadDocName ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { viewModel.clearSimulatedDoc() }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Submit Booking Button (sets payment intent state)
        item {
            Button(
                onClick = {
                    if (customerName.isBlank() || customerPhone.isBlank() || addressInput.isBlank()) {
                        android.widget.Toast.makeText(context, if (isHindi) "कृपया सभी आवश्यक विवरण सही से भरें!" else "Please fill all required fields!", android.widget.Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    showPaymentScreen = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_booking_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(
                    text = if (isHindi) "भुगतान करें और बुकिंग पूरी करें" else "Proceed to Pay & Confirm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
} // closed else
}

@Composable
private fun PaymentGatewayScreen(
    serviceName: String,
    baseFee: Int,
    totalFee: Int,
    qrUrl: String,
    upiId: String,
    isHindi: Boolean,
    onPaid: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val annotatedString = androidx.compose.ui.text.AnnotatedString(upiId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isHindi) "जय भीम ई-मित्र गेटवे" else "Jay Bheem E-Mitra Pay",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                fontSize = 22.sp
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isHindi) "सुरक्षित डिजिटल भुगतान प्रणाली" else "Secure Digital Payment Gateway",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Invoice/Receipt Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isHindi) "आवेदन रसीद विवरण" else "Invoice Summary",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = if (isHindi) "चुने गया फॉर्म:" else "Selected Form:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = serviceName, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.widthIn(max = 160.dp), textAlign = TextAlign.End)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = if (isHindi) "सरकारी/पोर्टल आवेदन शुल्क:" else "Government/Portal Fee:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "₹$baseFee", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = if (isHindi) "ऑपरेटर डोरस्टेप सेवा शुल्क:" else "Doorstep Visit Surcharge:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "+₹100", fontWeight = FontWeight.Medium, color = SecondaryOrange, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = if (isHindi) "कुल देय राशि:" else "Total Payable:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
                    Text(text = "₹$totalFee", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = PrimaryBlue)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // QR Code Box
        Card(
            modifier = Modifier
                .width(260.dp)
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, PrimaryBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isHindi) "भुगतान QR कोड" else "SCAN TO PAY",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .background(Color.White)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = qrUrl,
                        contentDescription = "UPI QR Code",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "पवन कुमार बारूपाल (Verified Merchant)" else "Pawan Kumar Barupal (Verified Merchant)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // UPI ID Row
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .clickable {
                    clipboardManager.setText(annotatedString)
                    android.widget.Toast.makeText(context, "UPI ID copied!", android.widget.Toast.LENGTH_SHORT).show()
                }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = PrimaryBlue, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "UPI ID: $upiId",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (isHindi) "कृपया PhonePe, Google Pay, Paytm या BHIM UPI ऐप से इस QR कोड को स्कैन करके भुगतान पूरा करें।" 
                   else "Please open PhonePe, GPay, Paytm, or BHIM app and scan the QR code to finish your checkout.",
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AlertRed)
            ) {
                Text(
                    text = if (isHindi) "रद्द करें / वापस जाएँ" else "Cancel / Go Back",
                    fontWeight = FontWeight.Bold,
                    color = AlertRed,
                    fontSize = 13.sp
                )
            }

            Button(
                onClick = onPaid,
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Paid", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "मैने भुगतान कर दिया" else "I Have Paid",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

private fun getServiceFee(serviceName: String?): Int {
    if (serviceName == null) return 50
    val name = serviceName.lowercase()
    return when {
        name.contains("aadhar") || name.contains("aadhaar") -> 50
        name.contains("voter") -> 50
        name.contains("pan") -> 107
        name.contains("ration") -> 50
        name.contains("jan adhar") || name.contains("jan aadhaar") -> 50
        name.contains("sso") -> 50
        name.contains("suchna") -> 30
        name.contains("status") -> 20
        name.contains("caste") -> 50
        name.contains("bonafide") || name.contains("domicile") -> 50
        name.contains("recruitment") || name.contains("job") -> 60
        name.contains("chiranjeevi") || name.contains("ayushman") -> 40
        else -> 50
    }
}

@Composable
private fun MyBookingsListView(viewModel: EMitraViewModel, isHindi: Boolean) {
    val myBookings by viewModel.customerBookings.collectAsState()
    val allBookings by viewModel.allBookings.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Booking List, 1: Live Tracking Dashboard
    var trackingInputId by remember { mutableStateOf("") }
    var searchAttempted by remember { mutableStateOf(false) }

    // Resolve tracked booking in real-time
    val resolvedTrackedBooking = remember(allBookings, trackingInputId) {
        val cleanId = trackingInputId.filter { it.isDigit() }.toIntOrNull()
        if (cleanId != null) allBookings.find { it.id == cleanId } else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_bookings_list_view")
            .padding(16.dp)
    ) {
        // Upper Title Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "बुकिंग एवं लाइव ट्रैकिंग" else "My Requests & Tracking",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryDarkBlue
            )
            Button(
                onClick = { viewModel.navigateTo(Screen.Home) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.testTag("bookings_home_back_btn")
            ) {
                Text(if (isHindi) "होम" else "Home", color = PrimaryDarkBlue)
            }
        }

        // Beautiful Capsule Switcher Segments for tracking
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val tabTitles = listOf(
                if (isHindi) "मेरी बुकिंग सूची" else "My Call Requests",
                if (isHindi) "लाइव ट्रैकर डैशबोर्ड" else "Live Tracker"
            )
            tabTitles.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) PrimaryBlue else Color.Transparent)
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp)
                        .testTag("tracking_tab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (index == 0) Icons.Default.List else Icons.Default.TrackChanges,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tab Content Display
        if (selectedTab == 0) {
            // Lazy Bookings List Tab
            if (myBookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.EventNote,
                            contentDescription = "No Bookings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isHindi) "आपने अभी तक कोई ऑपरेटर बुकिंग नहीं की है।" else "You have no active doorstep requests.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(myBookings) { booking ->
                        BookingTrackingCard(
                            booking = booking,
                            isHindi = isHindi,
                            viewModel = viewModel,
                            onTrackClick = { id ->
                                trackingInputId = id.toString()
                                searchAttempted = true
                                selectedTab = 1
                            }
                        )
                    }
                }
            }
        } else {
            // Live Tracking Dashboard Tab
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // Tracking Inputs Section Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth().testTag("tracking_search_panel_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isHindi) "आवेदन स्थिति लाइव ट्रैकिंग" else "Live Application Tracking Status",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDarkBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isHindi) "दस्तावेज़ ऑपरेटर जांच स्थिति को सत्यापित करने के लिए चार-अंकीय बुकिंग / आवेदन आईडी दर्ज करें।" 
                                       else "Enter the doorstep Booking ID to lookup real-time operator progress and comments.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Action Input Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = trackingInputId,
                                    onValueChange = { 
                                        trackingInputId = it
                                        searchAttempted = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("tracking_id_input_field"),
                                    placeholder = { Text(if (isHindi) "आवेदन आईडी (उदा. 1, 2)" else "Enter Application ID (e.g. 1)") },
                                    leadingIcon = { Icon(Icons.Default.TrackChanges, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp)) },
                                    trailingIcon = {
                                        if (trackingInputId.isNotEmpty()) {
                                            IconButton(onClick = { 
                                                trackingInputId = "" 
                                                searchAttempted = false
                                            }) {
                                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { searchAttempted = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("tracker_search_now_btn")
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isHindi) "चेक" else "Track", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            // Customer Bookings quick fill options
                            if (myBookings.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isHindi) "त्वरित ट्रैकिंग हेतु चयन करें:" else "Your Active Applications:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                androidx.compose.foundation.lazy.LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(myBookings.size) { index ->
                                        val b = myBookings[index]
                                        val isCurrentSelected = trackingInputId.filter { it.isDigit() } == b.id.toString()
                                        AssistChip(
                                            onClick = { 
                                                trackingInputId = b.id.toString() 
                                                searchAttempted = true
                                            },
                                            label = { 
                                                Text(
                                                    text = "#${b.id} - ${if (isHindi) b.serviceNameHindi else b.serviceNameEnglish}",
                                                    fontSize = 11.sp
                                                ) 
                                            },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = if (isCurrentSelected) PrimaryBlue.copy(alpha = 0.15f) else Color.Transparent,
                                                labelColor = if (isCurrentSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = if (isCurrentSelected) PrimaryBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier.testTag("quick_track_chip_${b.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }

                // Track result display
                if (trackingInputId.isNotBlank() && searchAttempted) {
                    val booking = resolvedTrackedBooking
                    if (booking != null) {
                        item {
                            LiveTrackerStatusView(booking = booking, isHindi = isHindi, viewModel = viewModel)
                        }
                    } else {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.12f)),
                                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("tracker_not_found_card").padding(vertical = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.Error, contentDescription = "Not Found", tint = AlertRed, modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isHindi) "आवेदन नहीं मिला!" else "Application ID Error",
                                        fontWeight = FontWeight.Bold,
                                        color = AlertRed,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isHindi) "आईडी '#$trackingInputId' डेटाबेस में पंजीकृत नहीं है। कृपया जाँच कर पुनः प्रयास करें।" 
                                               else "No registered e-Mitra application matches target ID #$trackingInputId. Confirm the ID is accurate.",
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        // Onboarding state
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrackChanges,
                                    contentDescription = "Radar Tracking",
                                    tint = PrimaryBlue.copy(alpha = 0.5f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isHindi) "लाइव ट्रेकिंग मोड सक्रिय" else "Real-time Tracker Engine Ready",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryDarkBlue,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isHindi) "चार-अंकीय पहचानकर्ता (Application Registration ID) दर्ज करें। आपका सत्यापन प्रतिनिधि स्थिति को लगातार सिंक करेगा।" 
                                           else "Track the live validation, biometric agent assignment, and approval progress of your submitted certificates.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveTrackerStatusView(booking: DoorstepBooking, isHindi: Boolean, viewModel: EMitraViewModel) {
    val statusColor = when (booking.status) {
        "PENDING" -> SecondaryOrange
        "ASSIGNED" -> PrimaryBlue
        "IN_PROGRESS" -> AccentAmber
        "COMPLETED" -> SuccessGreen
        "REJECTED" -> AlertRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusLabel = when (booking.status) {
        "PENDING" -> if (isHindi) "लंबित" else "Pending Review"
        "ASSIGNED" -> if (isHindi) "ऑपरेटर स्वीकृत" else "Operator Assigned"
        "IN_PROGRESS" -> if (isHindi) "सत्यापन प्रक्रियाधीन" else "Processing Status"
        "COMPLETED" -> if (isHindi) "स्वीकृत एवं पूर्ण" else "Approved & Certified"
        "REJECTED" -> if (isHindi) "त्रुटि / अस्वीकृत" else "Correction Required"
        else -> booking.status
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_tracker_status_view_card_${booking.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "APP-ID #${booking.id}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryOrange
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isHindi) booking.serviceNameHindi else booking.serviceNameEnglish,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkBlue
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))

            // Step calculations
            val currentStepIndex = when (booking.status) {
                "PENDING" -> 0
                "ASSIGNED" -> 1
                "IN_PROGRESS" -> 2
                "COMPLETED", "REJECTED" -> 3
                else -> 0
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isHindi) "सत्यापन प्रगति पथ" else "PROGRESS TIMELINE TRACKING",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Step 1: Submission
                TrackingTimelineStep(
                    stepNumber = 1,
                    title = if (isHindi) "आवेदन सफलतापूर्वक जमा हुआ" else "Application Submitted",
                    description = if (isHindi) "दस्तावेज़ और बुकिंग विवरण डिजिटल रूप से पंजीकृत किए गए हैं।" 
                                  else "The requested certificate doorstep booking has been verified in client register.",
                    statusDate = booking.bookingDate,
                    isCompleted = currentStepIndex >= 0,
                    isActive = currentStepIndex == 0,
                    isLast = false,
                    accentColor = SuccessGreen
                )

                // Step 2: Operator Assignment
                val showOperatorName = booking.operatorId.isNotEmpty()
                val helperStringEn = if (showOperatorName) "Agent '${booking.operatorName}' assigned to verify biometric documents." else "Assigning the nearest service provider coordinator."
                val helperStringHi = if (showOperatorName) "अधिकारी '${booking.operatorName}' को प्रपत्र सत्यापन हेतु नियुक्त किया गया है।" else "नजदीकी ई-मित्र सहायक का समन्वय किया जा रहा है।"
                TrackingTimelineStep(
                    stepNumber = 2,
                    title = if (isHindi) "समन्वयक प्रतिनिधि की नियुक्ति" else "Doorstep Agent Allocation",
                    description = if (isHindi) helperStringHi else helperStringEn,
                    statusDate = if (booking.status != "PENDING") "Assigned" else "",
                    isCompleted = currentStepIndex >= 1,
                    isActive = currentStepIndex == 1,
                    isLast = false,
                    accentColor = PrimaryBlue
                )

                // Step 3: Processing
                TrackingTimelineStep(
                    stepNumber = 3,
                    title = if (isHindi) "दस्तावेज़ सत्यापन एवं जांच" else "Field Document Processing",
                    description = if (isHindi) "ऑपरेटर आपके विवरण को ई-मित्र डिजिटल सुरक्षा पोर्टल पर संसाधित कर रहा है।" 
                                  else "Representative is running digital security portal clearance and validation.",
                    statusDate = if (booking.status == "IN_PROGRESS") "Processing" else "",
                    isCompleted = currentStepIndex >= 2,
                    isActive = currentStepIndex == 2,
                    isLast = false,
                    accentColor = AccentAmber
                )

                // Step 4: Outcome
                val finalStepTitle = if (booking.status == "REJECTED") {
                    if (isHindi) "अपूर्ण: सुधार की आवश्यकता!" else "Correction Requested!"
                } else if (booking.status == "COMPLETED") {
                    if (isHindi) "सफलतापूर्वक अनुमोदित एवं पूर्ण" else "Approved & Completed!"
                } else {
                    if (isHindi) "अंतिम अनुमोदन" else "Final Approval"
                }

                val finalStepDesc = if (booking.status == "REJECTED") {
                    if (isHindi) "सत्यापन अस्वीकृत: ${booking.remark}" else "Rejected by operator: ${booking.remark}"
                } else if (booking.status == "COMPLETED") {
                    if (isHindi) "प्रमाणपत्र जारी। टिप्पणी: ${booking.remark}" else "Certificate successfully resolved. Status: ${booking.remark}"
                } else {
                    if (isHindi) "सत्यापन एवं बायोमेट्रिक मिलान के बाद अंतिम परिणाम यहाँ आएगा।" else "Final outcome after document certification and verification."
                }

                val finalColor = if (booking.status == "REJECTED") AlertRed else SuccessGreen

                TrackingTimelineStep(
                    stepNumber = 4,
                    title = finalStepTitle,
                    description = finalStepDesc,
                    statusDate = if (booking.status == "COMPLETED" || booking.status == "REJECTED") "Outcome" else "",
                    isCompleted = currentStepIndex >= 3,
                    isActive = currentStepIndex == 3,
                    isLast = true,
                    accentColor = finalColor
                )
            }

            // Beautiful Callout Card based on status outcomes
            if (booking.status == "REJECTED") {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Error, contentDescription = "Error detail", tint = AlertRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isHindi) "ऑपरेटर सुधारात्मक टिप्पणी:" else "Correction Guidelines:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = AlertRed
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = booking.remark,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else if (booking.status == "COMPLETED") {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Approved icon", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isHindi) "अंतिम संदेश:" else "Completion Note:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = SuccessGreen
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (booking.remark.isNotEmpty()) booking.remark else (if (isHindi) "सेवा पूर्ण कर दी गई है।" else "The door-to-door coordination concluded successfully."),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Quick Actions/Support contacts
            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "मदद की आवश्यकता है?" else "Need Assistance?",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = { viewModel.navigateTo(Screen.SupportHelp) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.testTag("tracker_support_redirect_btn")
                ) {
                    Icon(Icons.Default.SupportAgent, contentDescription = "Contact representative", modifier = Modifier.size(14.dp), tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "सपोर्ट सेंटर" else "Contact Support", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }
        }
    }
}

@Composable
fun TrackingTimelineStep(
    stepNumber: Int,
    title: String,
    description: String,
    statusDate: String,
    isCompleted: Boolean,
    isActive: Boolean,
    isLast: Boolean,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) accentColor 
                        else if (isActive) accentColor.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isActive || isCompleted) accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                } else {
                    Text(
                        text = stepNumber.toString(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(38.dp)
                        .background(
                            if (isCompleted) accentColor 
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    color = if (isActive || isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (statusDate.isNotEmpty()) {
                    Text(
                        text = statusDate,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        modifier = Modifier
                            .background(accentColor.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 10.sp,
                color = if (isActive || isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun BookingTrackingCard(
    booking: DoorstepBooking, 
    isHindi: Boolean, 
    viewModel: EMitraViewModel? = null,
    onTrackClick: ((Int) -> Unit)? = null
) {
    val statusColor = when (booking.status) {
        "PENDING" -> SecondaryOrange
        "ASSIGNED" -> PrimaryBlue
        "IN_PROGRESS" -> AccentAmber
        "COMPLETED" -> SuccessGreen
        "REJECTED" -> AlertRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusLabel = when (booking.status) {
        "PENDING" -> if (isHindi) "लंबित (जांच जारी)" else "Pending Review"
        "ASSIGNED" -> if (isHindi) "ऑपरेटर नियुक्त" else "Operator Assigned"
        "IN_PROGRESS" -> if (isHindi) "प्रक्रियाधीन" else "Processing"
        "COMPLETED" -> if (isHindi) "स्वीकृत व पूर्ण" else "Completed Successful"
        "REJECTED" -> if (isHindi) "अस्वीकृत / त्रुटि सुधार" else "Rejected/Correction req"
        else -> booking.status
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_track_card_${booking.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Service Name & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) booking.serviceNameHindi else booking.serviceNameEnglish,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkBlue
                    ),
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Details: Schedule and Details
            DetailRow(label = if (isHindi) "अनुमानित समय (Schedule)" else "Visit Time", value = "${booking.bookingDate} (${booking.bookingTime})")
            DetailRow(label = if (isHindi) "दस्तावेज़ फ़ाइल (Uploaded)" else "Document File", value = booking.documentPath)
            DetailRow(label = if (isHindi) "पता (Address)" else "Visit Address", value = booking.address)
            
            if (booking.operatorId.isNotEmpty()) {
                DetailRow(label = if (isHindi) "नियुक्त ऑपरेटर (Operator)" else "Assigned Agent", value = "${booking.operatorName} (+91 7231005148)")
            }

            if (booking.remark.isNotEmpty()) {
                DetailRow(label = if (isHindi) "ऑपरेटर रिपोर्ट टिप्पणी" else "Operator Status Note", value = booking.remark)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live status tracking timeline visualizer!
            Text(
                text = if (isHindi) "लाइव ट्रैकिंग प्रोग्रेस (Tracking Step):" else "Live Process Timeline:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Timeline steps
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val currentStepIndex = when (booking.status) {
                    "PENDING" -> 0
                    "ASSIGNED" -> 1
                    "IN_PROGRESS" -> 2
                    "COMPLETED" -> 3
                    else -> 0
                }

                listOf(
                    if (isHindi) "बुकिंग" else "Booked",
                    if (isHindi) "ऑपरेटर" else "Assigned",
                    if (isHindi) "सत्यापन" else "Process",
                    if (isHindi) "पूर्ण" else "Done"
                ).forEachIndexed { index, stepLabel ->
                    val isDone = index <= currentStepIndex
                    val stepColor = if (isDone) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(stepColor),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(11.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = stepLabel, fontSize = 10.sp, fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal, color = stepColor)
                    }
                }
            }

            // Quick Cancel & Track Action Options
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (booking.status == "PENDING" && viewModel != null) {
                    OutlinedButton(
                        onClick = { viewModel.deleteBooking(booking.id) },
                        modifier = Modifier.height(30.dp).testTag("cancel_booking_${booking.id}"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                        border = BorderStroke(1.dp, AlertRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(if (isHindi) "बुकिंग रद्द करें" else "Cancel Booking", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                
                if (onTrackClick != null) {
                    Button(
                        onClick = { onTrackClick(booking.id) },
                        modifier = Modifier.height(30.dp).testTag("track_status_btn_${booking.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.TrackChanges, contentDescription = "Track", modifier = Modifier.size(12.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "स्टेटस इतिहास" else "Live Track", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.2f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(2f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CustomerDataProfileCard(viewModel: EMitraViewModel, profile: UserProfile, isHindi: Boolean) {
    var isExpanded by remember { mutableStateOf(false) }

    // local editing states
    var editName by remember(profile) { mutableStateOf(profile.name) }
    var editPhone by remember(profile) { mutableStateOf(profile.mobile) }
    var editAddress by remember(profile) { mutableStateOf(profile.address) }
    var editEmail by remember(profile) { mutableStateOf(profile.email) }
    var editGender by remember(profile) { mutableStateOf(profile.gender) }
    var editDob by remember(profile) { mutableStateOf(profile.dob) }
    var editAadhar by remember(profile) { mutableStateOf(profile.aadharNo) }
    var editJanAadhar by remember(profile) { mutableStateOf(profile.janAadharNo) }

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("customer_profile_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isHindi) "मेरा सुरक्षित डिजिटल प्रोफाइल" else "My Saved Digital Profile",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "दर्ज डेटा - स्वतः फॉर्म भरें" else "Stored data autofills form fields",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle Expand",
                    tint = PrimaryBlue
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))
                Divider()
                Spacer(modifier = Modifier.height(14.dp))

                // Name field
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text(if (isHindi) "पूरा नाम" else "Full Name") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                // Phone field
                OutlinedTextField(
                    value = editPhone,
                    onValueChange = { editPhone = it },
                    label = { Text(if (isHindi) "मोबाइल नंबर" else "Mobile Number") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )

                // Address field
                OutlinedTextField(
                    value = editAddress,
                    onValueChange = { editAddress = it },
                    label = { Text(if (isHindi) "स्थायी पता" else "Permanent Address") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editGender,
                        onValueChange = { editGender = it },
                        label = { Text(if (isHindi) "लिंग (Gender)" else "Gender") },
                        modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editDob,
                        onValueChange = { editDob = it },
                        label = { Text(if (isHindi) "जन्म तिथि" else "DOB") },
                        placeholder = { Text("DD/MM/YYYY") },
                        modifier = Modifier.weight(1.2f).padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                }

                // Aadhaar Number fields
                OutlinedTextField(
                    value = editAadhar,
                    onValueChange = { editAadhar = it },
                    label = { Text(if (isHindi) "आधार कार्ड संख्या" else "Aadhaar Card Number") },
                    leadingIcon = { Icon(Icons.Default.Fingerprint, contentDescription = "Aadhar") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                // Jan Aadhaar Number fields
                OutlinedTextField(
                    value = editJanAadhar,
                    onValueChange = { editJanAadhar = it },
                    label = { Text(if (isHindi) "जन आधार संख्या" else "Jan Aadhaar Number") },
                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = "JanAadhar") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                // Email field
                OutlinedTextField(
                    value = editEmail,
                    onValueChange = { editEmail = it },
                    label = { Text(if (isHindi) "इ-मेल एड्रेस" else "Email Address") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (editName.isBlank() || editPhone.isBlank()) {
                            android.widget.Toast.makeText(context, if (isHindi) "नाम और मोबाइल आवश्यक हैं!" else "Name and Mobile are mandatory!", android.widget.Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.updateFullCustomerProfile(
                            name = editName,
                            mobile = editPhone,
                            address = editAddress,
                            email = editEmail,
                            gender = editGender,
                            dob = editDob,
                            aadharNo = editAadhar,
                            janAadharNo = editJanAadhar
                        ) {
                            android.widget.Toast.makeText(context, if (isHindi) "प्रोफ़ाइल सफलतापूर्वक अपडेट और सेव हो गई!" else "Profile securely saved & synced on device!", android.widget.Toast.LENGTH_SHORT).show()
                            isExpanded = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save and Sync", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "विवरण सुरक्षित सेव करें" else "Save & Secure Sync",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OfficialRateTariffCard(viewModel: EMitraViewModel, isHindi: Boolean) {
    var isExpanded by remember { mutableStateOf(false) }
    var tariffSearchQuery by remember { mutableStateOf("") }
    val selectedTariffs = remember { mutableStateListOf<TariffItem>() }
    val activeRole by viewModel.activeRole.collectAsState()
    val isActiveCustomer = activeRole == "CUSTOMER"
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("official_rate_tariff_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isHindi) "सरकारी व सेवा शुल्क सूची" else "Official Rate Chart & Fees",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDarkBlue
                        )
                        Text(
                            text = if (isHindi) "जाति, राशन कार्ड, जन आधार, प्रिंट शुल्क आदि" else "Certificates, Ration, Aadhaar, Prints, Photo charges",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand Tariff Rate",
                        tint = PrimaryBlue
                    )
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Optional Search Bar for the Rate Chart lists
                OutlinedTextField(
                    value = tariffSearchQuery,
                    onValueChange = { tariffSearchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("tariff_search_input"),
                    placeholder = { Text(if (isHindi) "शुल्क सूची में खोजें..." else "Search rates & services...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    trailingIcon = {
                        if (tariffSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { tariffSearchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Tariff Data Structuring
                val baseTariffItems = listOf(
                    // 1. Certificates
                    TariffItem(
                        categoryH = "1. प्रमाण पत्र (Certificates)",
                        categoryE = "1. Personal Certificates",
                        nameH = "जाति / मूल निवास / EWS प्रमाण पत्र",
                        nameE = "Caste / Domicile / EWS Certificate",
                        priceH = "₹300",
                        priceE = "₹300",
                        basePrice = 300
                    ),
                    // 2. Ration Card
                    TariffItem(
                        categoryH = "2. राशन कार्ड (Ration Card)",
                        categoryE = "2. Ration Card Operations",
                        nameH = "नया राशन कार्ड (New Card)",
                        nameE = "New Ration Card Application",
                        priceH = "₹400",
                        priceE = "₹400",
                        basePrice = 400
                    ),
                    TariffItem(
                        categoryH = "2. राशन कार्ड (Ration Card)",
                        categoryE = "2. Ration Card Operations",
                        nameH = "नाम जोड़ने / हटाने (Add / Remove Member)",
                        nameE = "Add / Delete Name inside Ration Card",
                        priceH = "₹250",
                        priceE = "₹250",
                        basePrice = 250
                    ),
                    TariffItem(
                        categoryH = "2. राशन कार्ड (Ration Card)",
                        categoryE = "2. Ration Card Operations",
                        nameH = "राशन कार्ड में संशोधन (Correction)",
                        nameE = "Ration Card Data Correction",
                        priceH = "₹250",
                        priceE = "₹250",
                        basePrice = 250
                    ),
                    // 3. Jan Aadhaar
                    TariffItem(
                        categoryH = "3. जन आधार (Jan Aadhaar)",
                        categoryE = "3. Jan Aadhaar Card Services",
                        nameH = "नया जन आधार पंजीकरण (New Registration)",
                        nameE = "New Jan Aadhaar Enrollment",
                        priceH = "₹150",
                        priceE = "₹150",
                        basePrice = 150
                    ),
                    TariffItem(
                        categoryH = "3. जन आधार (Jan Aadhaar)",
                        categoryE = "3. Jan Aadhaar Card Services",
                        nameH = "जन आधार में संशोधन (Correction)",
                        nameE = "Jan Aadhaar Profile Correction",
                        priceH = "₹100",
                        priceE = "₹100",
                        basePrice = 100
                    ),
                    TariffItem(
                        categoryH = "3. जन आधार (Jan Aadhaar)",
                        categoryE = "3. Jan Aadhaar Card Services",
                        nameH = "नाम जोड़ने (Add Member Name)",
                        nameE = "Add Member Name on Jan Aadhaar",
                        priceH = "₹100",
                        priceE = "₹100",
                        basePrice = 100
                    ),
                    TariffItem(
                        categoryH = "3. जन आधार (Jan Aadhaar)",
                        categoryE = "3. Jan Aadhaar Card Services",
                        nameH = "2 सदस्यों से अधिक नाम जोड़ने पर",
                        nameE = "Add More Than 2 Member Names",
                        priceH = "₹200 से ₹250",
                        priceE = "₹200 to ₹250",
                        basePrice = 200
                    ),
                    // 4. Voter ID
                    TariffItem(
                        categoryH = "4. वोटर आईडी (Voter ID)",
                        categoryE = "4. Voter ID Operations",
                        nameH = "वोटर आईडी सेवा (नया/संशोधन)",
                        nameE = "Voter ID Service (New/Update)",
                        priceH = "₹100",
                        priceE = "₹100",
                        basePrice = 100
                    ),
                    // 5. Aadhaar Card
                    TariffItem(
                        categoryH = "5. आधार कार्ड (Aadhaar)",
                        categoryE = "5. Aadhaar Services",
                        nameH = "आधार कार्ड सेवा (अपडेट/डाउनलोड)",
                        nameE = "Aadhaar Card Updates / Services",
                        priceH = "₹150",
                        priceE = "₹150",
                        basePrice = 150
                    ),
                    // 6. Forms
                    TariffItem(
                        categoryH = "6. फॉर्म (Forms)",
                        categoryE = "6. Government Exam Forms",
                        nameH = "विभिन्न फॉर्म भरने की फीस",
                        nameE = "Online Application Forms Entry",
                        priceH = "वास्तविक शुल्क से ₹100 ज्यादा",
                        priceE = "Actual govt portal fee + ₹100",
                        basePrice = 100
                    ),
                    // 7. प्रिंट आउट शुल्क (Print Charges)
                    TariffItem(
                        categoryH = "7. प्रिंट आउट शुल्क (Print Charges)",
                        categoryE = "7. Document Print Charges",
                        nameH = "आधार कार्ड प्रिंट (Aadhaar Print)",
                        nameE = "Aadhaar Portal Print",
                        priceH = "₹50",
                        priceE = "₹50",
                        basePrice = 50
                    ),
                    TariffItem(
                        categoryH = "7. प्रिंट आउट शुल्क (Print Charges)",
                        categoryE = "7. Document Print Charges",
                        nameH = "वोटर आईडी प्रिंट (Voter ID Print)",
                        nameE = "Voter ID Colour Print",
                        priceH = "₹50",
                        priceE = "₹50",
                        basePrice = 50
                    ),
                    TariffItem(
                        categoryH = "7. प्रिंट आउट शुल्क (Print Charges)",
                        categoryE = "7. Document Print Charges",
                        nameH = "राशन कार्ड प्रिंट (Ration Card Print)",
                        nameE = "Ration Card Print-out",
                        priceH = "₹100",
                        priceE = "₹100",
                        basePrice = 100
                    ),
                    TariffItem(
                        categoryH = "7. प्रिंट आउट शुल्क (Print Charges)",
                        categoryE = "7. Document Print Charges",
                        nameH = "जन आधार प्रिंट (Jan Aadhaar Print)",
                        nameE = "Jan Aadhaar Card PVC Print",
                        priceH = "₹50",
                        priceE = "₹50",
                        basePrice = 50
                    ),
                    TariffItem(
                        categoryH = "7. प्रिंट आउट शुल्क (Print Charges)",
                        categoryE = "7. Document Print Charges",
                        nameH = "एडमिट कार्ड प्रिंट (Admit Card Print)",
                        nameE = "Exam Admit Card Print",
                        priceH = "₹20",
                        priceE = "₹20",
                        basePrice = 20
                    ),
                    TariffItem(
                        categoryH = "7. प्रिंट आउट शुल्क (Print Charges)",
                        categoryE = "7. Document Print Charges",
                        nameH = "जमाबंदी प्रिंट (Land Record/Jamabandi)",
                        nameE = "Apna Khata Land Record",
                        priceH = "₹20",
                        priceE = "₹20",
                        basePrice = 20
                    ),
                    // 8. Photo Printing
                    TariffItem(
                        categoryH = "8. फोटो निकालने का शुल्क (Photo Printing)",
                        categoryE = "8. Passport Photo Printing",
                        nameH = "12 पासपोर्ट साइज फोटो",
                        nameE = "12 Passport Size Photos",
                        priceH = "₹50",
                        priceE = "₹50",
                        basePrice = 50
                    ),
                    TariffItem(
                        categoryH = "8. फोटो निकालने का शुल्क (Photo Printing)",
                        categoryE = "8. Passport Photo Printing",
                        nameH = "30 पासपोर्ट साइज फोटो",
                        nameE = "30 Passport Size Photos",
                        priceH = "₹100",
                        priceE = "₹100",
                        basePrice = 100
                    )
                )

                val rawTariffItems = baseTariffItems.map { item ->
                    if (isActiveCustomer) {
                        val newPriceH = if (item.basePrice == 100 && item.priceH.contains("वास्तविक")) "वास्तविक सरकारी शुल्क + ₹200"
                                        else "₹${item.basePrice + 100}"
                        val newPriceE = if (item.basePrice == 100 && item.priceE.contains("Actual")) "Actual govt portal fee + ₹200"
                                        else "₹${item.basePrice + 100}"
                        item.copy(
                            priceH = newPriceH,
                            priceE = newPriceE,
                            basePrice = item.basePrice + 100
                        )
                    } else {
                        item
                    }
                }

                // Match with filter query
                val filteredTariffItems = if (tariffSearchQuery.isBlank()) {
                    rawTariffItems
                } else {
                    rawTariffItems.filter {
                        it.nameH.contains(tariffSearchQuery, ignoreCase = true) ||
                        it.nameE.contains(tariffSearchQuery, ignoreCase = true) ||
                        it.categoryH.contains(tariffSearchQuery, ignoreCase = true) ||
                        it.categoryE.contains(tariffSearchQuery, ignoreCase = true)
                    }
                }

                // Group by Category to display as collapsible sections / nice cards
                val groupedTariff = filteredTariffItems.groupBy { if (isHindi) it.categoryH else it.categoryE }

                if (groupedTariff.isEmpty()) {
                    Text(
                        text = if (isHindi) "कोई परिणाम नहीं मिला।" else "No matching tariff item found.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        groupedTariff.forEach { (categoryName, items) ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = categoryName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                items.forEach { item ->
                                    val isSelected = selectedTariffs.contains(item)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (isSelected) {
                                                    selectedTariffs.remove(item)
                                                } else {
                                                    selectedTariffs.add(item)
                                                }
                                            }
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            androidx.compose.material3.Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    if (checked) selectedTariffs.add(item)
                                                    else selectedTariffs.remove(item)
                                                },
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isHindi) item.nameH else item.nameE,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface 
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = if (isHindi) item.priceH else item.priceE,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SecondaryOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedTariffs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    val selectedSum = selectedTariffs.sumOf { it.basePrice }
                    val convenienceFee = 50
                    val totalAmount = selectedSum + convenienceFee
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .border(1.dp, SuccessGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (isHindi) "कुल सेवा शुल्क की गणना" else "Service Fee Calculation Calculator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryDarkBlue,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isHindi) "चयनित सेवाएँ (${selectedTariffs.size})" else "Selected Services (${selectedTariffs.size})", fontSize = 12.sp)
                            Text(text = "₹$selectedSum", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isHindi) "सुविधा एवं ई-मित्र पोर्टल शुल्क" else "Convenience & Portal Fee", fontSize = 12.sp)
                            Text(text = "₹$convenienceFee", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = SuccessGreen.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = if (isHindi) "कुल भुगतान योग्य राशि" else "Total Payable Amount", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            Text(text = "₹$totalAmount", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = SuccessGreen)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                // Note banner below tariff items
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SuccessGreen.copy(alpha = 0.08f))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Fair Price Guard",
                            tint = SuccessGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "नोट: यह जय भीम ई-मित्र की आधिकारिक दरें हैं। कोई अतिरिक्त छुपा शुल्क नहीं।"
                                   else "Note: Official rates enforced by Jay Bheem E-Mitra. Zero hidden charges.",
                            fontSize = 10.sp,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

data class TariffItem(
    val categoryH: String,
    val categoryE: String,
    val nameH: String,
    val nameE: String,
    val priceH: String,
    val priceE: String,
    val basePrice: Int = 0
)
