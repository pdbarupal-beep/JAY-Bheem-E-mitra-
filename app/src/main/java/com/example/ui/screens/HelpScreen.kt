package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ChatMessage
import com.example.ui.EMitraViewModel
import com.example.ui.Screen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryOrange
import com.example.ui.theme.PrimaryDarkBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.LightCardBg
import com.example.ui.theme.AccentAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(viewModel: EMitraViewModel, isHindi: Boolean) {
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    var inputText by remember { mutableStateOf("") }
    
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    var activeTab by remember { mutableStateOf(0) }

    // Automatically scroll to bottom of chat when messages grow
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isHindi) "सहायता एवं एआई गाइड" else "Help & AI Guide",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHindi) "जय भीम ई-मित्र सहायता केंद्र" else "Jay Bheem e-Mitra Support",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.Home) },
                        modifier = Modifier.testTag("help_back_btn")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Material 3 Custom Tabs
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PrimaryBlue,
                modifier = Modifier.fillMaxWidth().testTag("help_tabs")
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = {
                        Text(
                            text = if (isHindi) "एआई सहायक" else "AI Chatbot",
                            fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("ai_chatbot_tab")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = {
                        Text(
                            text = if (isHindi) "सामान्य प्रश्न (FAQs)" else "FAQs & Guides",
                            fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Help,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("faq_help_tab")
                )
            }

            if (activeTab == 0) {
                // AI Chatbot Tab Content
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header instruction card inside list
                        item {
                            AssistSummaryBanner(isHindi) { prompt ->
                                viewModel.sendChatToAI(prompt)
                            }
                        }

                        items(messages) { message ->
                            ChatBubble(message = message)
                        }

                        if (isLoading) {
                            item {
                                AILoadingIndicator()
                            }
                        }
                    }

                    // Input Bar
                    InputSection(
                        value = inputText,
                        onValueChange = { inputText = it },
                        onSend = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendChatToAI(inputText.trim())
                                inputText = ""
                                keyboardController?.hide()
                            }
                        },
                        isHindi = isHindi
                    )
                }
            } else {
                // FAQs and Support Tab Content
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    FaqSection(isHindi = isHindi)
                }
            }
        }
    }
}

@Composable
fun FaqSection(isHindi: Boolean) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    
    val faqList = remember {
        listOf(
            // Booking
            FaqItem(
                id = "b1",
                category = "booking",
                questionEn = "How do I apply/book an e-Mitra service in the app?",
                questionHi = "मैं ऐप में ई-मित्र सेवा के लिए आवेदन/बुकिंग कैसे करूँ?",
                answerEn = "You can easily apply for any e-Mitra service directly in the application:",
                answerHi = "आप सीधे एप्लिकेशन्स में किसी भी ई-मित्र सेवा के लिए आसानी से आवेदन कर सकते हैं:",
                pointsEn = listOf(
                    "Go to 'Services' from the Home screen.",
                    "Select your required service (e.g., Aadhaar update, PAN, or Caste Certificate).",
                    "Fill in the applicant details carefully.",
                    "Upload the required documents using your camera or gallery.",
                    "Complete the secure fee payment to submit the application."
                ),
                pointsHi = listOf(
                    "होम स्क्रीन से 'सेवाएं' (Services) पर जाएं।",
                    "अपनी आवश्यक सेवा चुनें (जैसे, आधार अपडेट, पैन, या जाति प्रमाण पत्र)।",
                    "आवेदक का विवरण ध्यानपूर्वक भरें।",
                    "कैमरा या गैलरी का उपयोग करके आवश्यक दस्तावेज अपलोड करें।",
                    "आवेदन जमा करने के लिए सुरक्षित शुल्क भुगतान पूरा करें।"
                )
            ),
            FaqItem(
                id = "b2",
                category = "booking",
                questionEn = "Can I track my application status online?",
                questionHi = "क्या मैं अपने आवेदन की स्थिति ऑनलाइन ट्रैक कर सकता हूँ?",
                answerEn = "Yes! Every submitted application gets a unique Application Reference Number. Go to the Home Screen and check the 'Status' section. Enter your mobile number or reference ID to view the live progress of your certificate/service.",
                answerHi = "हाँ! प्रत्येक जमा किए गए आवेदन को एक विशिष्ट आवेदन संदर्भ संख्या मिलती है। होम स्क्रीन पर जाएं और 'स्थिति' (Status) अनुभाग की जांच करें। अपने प्रमाण पत्र/सेवा की लाइव प्रगति देखने के लिए अपना मोबाइल नंबर या संदर्भ आईडी दर्ज करें।"
            ),
            FaqItem(
                id = "b3",
                category = "booking",
                questionEn = "What is the processing time for certificates?",
                questionHi = "प्रमाण पत्र बनने में कितना समय लगता है?",
                answerEn = "Most government certificates (Caste, Domicile, EWS) take 7 to 15 working days to be approved by the respective Tehsildar/authority. You will receive an SMS notification once approved and ready to print.",
                answerHi = "अधिकांश सरकारी प्रमाण पत्र (जाति, मूल निवास, ईडब्ल्यूएस) संबंधित तहसीलदार/प्राधिकारी द्वारा अनुमोदित होने में 7 से 15 कार्य दिवस लेते हैं। स्वीकृत होने और प्रिंट के लिए तैयार होने पर आपको एसएमएस अधिसूचना प्राप्त होगी।"
            ),
            // Documents
            FaqItem(
                id = "d1",
                category = "documents",
                questionEn = "What documents are required for Aadhaar updates?",
                questionHi = "आधार कार्ड अपडेट के लिए कौन से दस्तावेज आवश्यक हैं?",
                answerEn = "For demographic updates (Name, Address, DOB, Gender), you need:",
                answerHi = "जनसांख्यिकीय अपडेट (नाम, पता, जन्मतिथि, लिंग) के लिए, आपको आवश्यकता होगी:",
                pointsEn = listOf(
                    "Proof of Identity (PoI): PAN Card, Passport, Voter ID, Driving License.",
                    "Proof of Address (PoA): Electricity/Water Bill (not older than 3 months), Bank Statement, Ration Card.",
                    "Proof of DOB: Birth Certificate, Secondary School Marksheet, Passport."
                ),
                pointsHi = listOf(
                    "पहचान का प्रमाण (PoI): पैन कार्ड, पासपोर्ट, वोटर आईडी, ड्राइविंग लाइसेंस।",
                    "पते का प्रमाण (PoA): बिजली/पानी का बिल (3 महीने से पुराना नहीं), बैंक स्टेटमेंट, राशन कार्ड।",
                    "जन्मतिथि का प्रमाण: जन्म प्रमाण पत्र, माध्यमिक विद्यालय की अंकतालिका, पासपोर्ट।"
                )
            ),
            FaqItem(
                id = "d2",
                category = "documents",
                questionEn = "What is needed for Caste and Domicile Certificates?",
                questionHi = "जाति और मूल निवास प्रमाण पत्र के लिए क्या आवश्यक है?",
                answerEn = "To apply for Caste (ST/SC/OBC) or Resident Domicile certificates, please prepare:",
                answerHi = "जाति (ST/SC/OBC) या मूल निवास प्रमाण पत्र के लिए आवेदन करने हेतु कृपया निम्नलिखित तैयार रखें:",
                pointsEn = listOf(
                    "Ration Card or Jan-Aadhaar Card copy.",
                    "Address Proof: Water/Electricity bill, voter list copy, or land Jamabandi.",
                    "Education Proof: School leaving certificate or marksheets.",
                    "Self-Declaration form signed by two government gazetted officials."
                ),
                pointsHi = listOf(
                    "राशन कार्ड या जन-आधार कार्ड की प्रति।",
                    "पते का प्रमाण: पानी/बिजली का बिल, मतदाता सूची की प्रति, या भूमि जमाबंदी।",
                    "शिक्षा का प्रमाण: स्कूल छोड़ने का प्रमाण पत्र या अंकतालिकाएं।",
                    "दो सरकारी राजपत्रित अधिकारियों द्वारा हस्ताक्षरित स्व-घोषणा पत्र।"
                )
            ),
            FaqItem(
                id = "d3",
                category = "documents",
                questionEn = "How do I register or update a Jan-Aadhaar Card?",
                questionHi = "जन-आधार कार्ड का पंजीकरण या अपडेट कैसे करें?",
                answerEn = "Jan-Aadhaar is the primary identity card for Rajasthan government schemes. Requirements include:",
                answerHi = "जन-आधार राजस्थान सरकारी योजनाओं के लिए प्राथमिक पहचान पत्र है। आवश्यकताओं में शामिल हैं:",
                pointsEn = listOf(
                    "Aadhaar cards of all family members.",
                    "Active mobile number linked with the family head's Aadhaar.",
                    "Bank account passbook of the female head of the family.",
                    "Income certificate of the primary earners."
                ),
                pointsHi = listOf(
                    "परिवार के सभी सदस्यों के आधार कार्ड।",
                    "परिवार के मुखिया के आधार से जुड़ा सक्रिय मोबाइल नंबर।",
                    "परिवार की महिला मुखिया की बैंक खाता पासबुक।",
                    "मुख्य कमाने वालों का आय प्रमाण पत्र।"
                )
            ),
            FaqItem(
                id = "d4",
                category = "documents",
                questionEn = "What documents are required for a New PAN Card?",
                questionHi = "नया पैन कार्ड (PAN Card) बनाने के लिए क्या आवश्यक है?",
                answerEn = "For a new PAN card or correction, keep these ready:",
                answerHi = "नए पैन कार्ड या सुधार के लिए, इन्हें तैयार रखें:",
                pointsEn = listOf(
                    "Proof of Identity & Address (Aadhaar Card is highly recommended as it speeds up processing).",
                    "Proof of Date of Birth (Aadhaar or School Marksheet).",
                    "Two recent passport-sized photographs with a light background."
                ),
                pointsHi = listOf(
                    "पहचान और पते का प्रमाण (आधार कार्ड की अत्यधिक अनुशंसा की जाती है क्योंकि यह प्रसंस्करण को तेज करता है)।",
                    "जन्मतिथि का प्रमाण (आधार या स्कूल अंकतालिका)।",
                    "हल्के बैकग्राउंड वाली दो हालिया पासपोर्ट आकार की तस्वीरें।"
                )
            ),
            // Payments
            FaqItem(
                id = "p1",
                category = "payments",
                questionEn = "What payment methods do you support?",
                questionHi = "आप कौन सी भुगतान विधियों का समर्थन करते हैं?",
                answerEn = "We support completely secure and encrypted digital payments:",
                answerHi = "हम पूरी तरह से सुरक्षित और एन्क्रिप्टेड डिजिटल भुगतान का समर्थन करते हैं:",
                pointsEn = listOf(
                    "UPI (PhonePe, Google Pay, Paytm, BHIM).",
                    "All Credit and Debit Cards (Visa, MasterCard, RuPay).",
                    "Net Banking of all major Indian banks.",
                    "e-Mitra Official Wallet (for registered kiosks/operators)."
                ),
                pointsHi = listOf(
                    "यूपीआई (PhonePe, Google Pay, Paytm, BHIM)।",
                    "सभी क्रेडिट और डेबिट कार्ड (Visa, MasterCard, RuPay)।",
                    "सभी प्रमुख भारतीय बैंकों की नेट बैंकिंग।",
                    "ई-मित्र आधिकारिक वॉलेट (पंजीकृत कियोस्क/ऑपरेटरों के लिए)।"
                )
            ),
            FaqItem(
                id = "p2",
                category = "payments",
                questionEn = "My money was debited but the application shows 'Failed'.",
                questionHi = "मेरे पैसे कट गए लेकिन आवेदन 'विफल' दिखा रहा है।",
                answerEn = "Do not worry! In case of network drops or payment gateway issues, any debited amount is fully safe. If the transaction was not registered, the payment gateway will automatically reverse the amount to your original bank account within 3 to 5 working days. You can also contact our support team immediately with your Transaction ID.",
                answerHi = "चिंता न करें! नेटवर्क की समस्या या भुगतान गेटवे की समस्याओं के मामले में, कोई भी कटी हुई राशि पूरी तरह से सुरक्षित है। यदि लेन-देन दर्ज नहीं हुआ था, तो भुगतान गेटवे 3 से 5 कार्य दिवसों के भीतर स्वचालित रूप से आपके मूल बैंक खाते में राशि वापस कर देगा। आप अपनी ट्रांजैक्शन आईडी के साथ तुरंत हमारी सहायता टीम से भी संपर्क कर सकते हैं।"
            ),
            FaqItem(
                id = "p3",
                category = "payments",
                questionEn = "Is there an additional convenience fee charged?",
                questionHi = "क्या कोई अतिरिक्त सुविधा शुल्क लिया जाता है?",
                answerEn = "Yes, a nominal portal convenience fee of ₹50 is added to cover secure online submission, processing, and direct tracking benefits. This ensures you do not have to physically visit government offices or wait in long queues.",
                answerHi = "हाँ, सुरक्षित ऑनलाइन सबमिशन, प्रोसेसिंग और प्रत्यक्ष ट्रैकिंग लाभों को कवर करने के लिए ₹50 का एक मामूली पोर्टल सुविधा शुल्क जोड़ा जाता है। यह सुनिश्चित करता है कि आपको सरकारी कार्यालयों में शारीरिक रूप से जाने या लंबी कतारों में प्रतीक्षा करने की आवश्यकता न पड़े।"
            ),
            // Troubleshooting
            FaqItem(
                id = "t1",
                category = "troubleshooting",
                questionEn = "I am not receiving the OTP on my mobile phone.",
                questionHi = "मुझे अपने मोबाइल फोन पर ओटीपी (OTP) प्राप्त नहीं हो रहा है।",
                answerEn = "If you are having trouble receiving OTP verification SMS:",
                answerHi = "यदि आपको ओटीपी सत्यापन एसएमएस प्राप्त करने में परेशानी हो रही है:",
                pointsEn = listOf(
                    "Double check that the 10-digit number entered is correct.",
                    "Verify you have stable cellular network strength.",
                    "Check if your DND (Do Not Disturb) settings are blocking transaction SMS.",
                    "Wait for the 60-second timer to finish and click 'Resend OTP'."
                ),
                pointsHi = listOf(
                    "दोबारा जांचें कि दर्ज किया गया 10-अंकीय नंबर सही है।",
                    "सत्यापित करें कि आपके पास स्थिर सेलुलर नेटवर्क सिग्नल हैं।",
                    "जांचें कि क्या आपकी डीएनडी (Do Not Disturb) सेटिंग्स लेनदेन एसएमएस को ब्लॉक कर रही हैं।",
                    "60-सेकंड का टाइमर पूरा होने की प्रतीक्षा करें और 'ओटीपी पुनः भेजें' पर क्लिक करें।"
                )
            ),
            FaqItem(
                id = "t2",
                category = "troubleshooting",
                questionEn = "The application freezes or fails when uploading documents.",
                questionHi = "दस्तावेज अपलोड करते समय एप्लिकेशन फ्रीज या विफल हो जाती है।",
                answerEn = "This usually happens due to heavy image file sizes or poor internet connection. Please follow these tips:",
                answerHi = "यह आमतौर पर भारी छवि फ़ाइल आकार या खराब इंटरनेट कनेक्शन के कारण होता है। कृपया इन सुझावों का पालन करें:",
                pointsEn = listOf(
                    "Ensure the document size is under 2MB.",
                    "The supported formats are JPEG, PNG, and PDF.",
                    "Try switching from Mobile Data to Wi-Fi if the upload fails.",
                    "Clear App Cache from your device settings and restart the app."
                ),
                pointsHi = listOf(
                    "सुनिश्चित करें कि दस्तावेज़ का आकार 2MB से कम हो।",
                    "समर्थित प्रारूप जेपीईजी, पीएनजी और पीडीएफ हैं।",
                    "यदि अपलोड विफल हो जाता है, तो मोबाइल डेटा से वाई-फाई पर स्विच करने का प्रयास करें।",
                    "अपने डिवाइस सेटिंग्स से ऐप कैशे साफ़ करें और ऐप को पुनरारंभ करें।"
                )
            )
        )
    }

    val filteredList = faqList.filter { item ->
        val matchesCategory = (selectedCategory == "all" || item.category == selectedCategory)
        val textEn = (item.questionEn + " " + item.answerEn + " " + item.pointsEn.joinToString(" ")).lowercase()
        val textHi = (item.questionHi + " " + item.answerHi + " " + item.pointsHi.joinToString(" ")).lowercase()
        val matchesSearch = searchQuery.isBlank() || textEn.contains(searchQuery.lowercase()) || textHi.contains(searchQuery.lowercase())
        matchesCategory && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = if (isHindi) "सहायता या प्रश्न खोजें..." else "Search FAQ & Help...",
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("faq_search_bar"),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Categories Scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val categories = listOf(
                Pair("all", if (isHindi) "सभी" else "All"),
                Pair("booking", if (isHindi) "सेवा बुकिंग" else "Booking"),
                Pair("documents", if (isHindi) "दस्तावेज़" else "Documents"),
                Pair("payments", if (isHindi) "भुगतान" else "Payments"),
                Pair("troubleshooting", if (isHindi) "समस्या निवारण" else "Troubleshooting")
            )

            categories.forEach { (catId, label) ->
                val isSelected = selectedCategory == catId
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = catId },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue.copy(alpha = 0.12f),
                        selectedLabelColor = PrimaryBlue,
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.testTag("faq_chip_$catId")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Faq List view
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isHindi) "कोई परिणाम नहीं मिला" else "No matching questions found",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isHindi) "कृपया कोई अन्य शब्द खोजें" else "Try searching with different keywords",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            } else {
                items(filteredList) { faq ->
                    var isExpanded by remember { mutableStateOf(false) }
                    val categoryIcon = when (faq.category) {
                        "booking" -> Icons.Default.TouchApp
                        "documents" -> Icons.Default.Description
                        "payments" -> Icons.Default.Payment
                        else -> Icons.Default.Build
                    }
                    val categoryColor = when (faq.category) {
                        "booking" -> PrimaryBlue
                        "documents" -> SecondaryOrange
                        "payments" -> SuccessGreen
                        else -> Color(0xFF7C4DFF)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isExpanded = !isExpanded }
                            .animateContentSize()
                            .testTag("faq_item_${faq.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isExpanded) categoryColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(categoryColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon,
                                        contentDescription = null,
                                        tint = categoryColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isHindi) faq.questionHi else faq.questionEn,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isExpanded) categoryColor else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            
                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isHindi) faq.answerHi else faq.answerEn,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                )
                                
                                val points = if (isHindi) faq.pointsHi else faq.pointsEn
                                if (points.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        points.forEach { pt ->
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                modifier = Modifier.padding(start = 6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 6.dp)
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(categoryColor)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = pt,
                                                    fontSize = 11.sp,
                                                    lineHeight = 16.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Contact Support Card
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("faq_contact_support_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SupportAgent,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isHindi) "अतिरिक्त सहायता चाहिए?" else "Still Need Support?",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = PrimaryDarkBlue
                                )
                                Text(
                                    text = if (isHindi) "जय भीम ई-मित्र कियोस्क, उदरासर" else "Jay Bheem e-Mitra Kiosk, Udrasar",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = PrimaryBlue.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Address
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Address", tint = SecondaryOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "उदरासर चौराहा, बीकानेर, राजस्थान - 334001" else "Udrasar Bypass Circle, Bikaner, RJ - 334001",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Phone
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(Icons.Default.Phone, contentDescription = "Phone", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+91 94145-XXXXX / +91 97843-XXXXX",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Email
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(Icons.Default.Email, contentDescription = "Email", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "pdbarupal@gmail.com",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Timing
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = "Timing", tint = AccentAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "समय: प्रतिदिन सुबह 09:00 बजे से रात 08:00 बजे तक" else "Timing: 09:00 AM - 08:00 PM Daily",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

data class FaqItem(
    val id: String,
    val category: String,
    val questionEn: String,
    val questionHi: String,
    val answerEn: String,
    val answerHi: String,
    val pointsEn: List<String> = emptyList(),
    val pointsHi: List<String> = emptyList()
)

@Composable
private fun AssistSummaryBanner(isHindi: Boolean, onPromptClick: (String) -> Unit) {
    val prompts = if (isHindi) listOf(
        "आधार कार्ड अपडेट के लिए दस्तावेज़",
        "नया राशन कार्ड कैसे बनवाएं?",
        "जन आधार में नाम जोड़ना",
        "एसएसओ आईडी (SSO ID) क्या है?"
    ) else listOf(
        "Aadhaar Update Documents",
        "New Ration Card Application",
        "Jan Aadhaar Name Add",
        "What is SSO ID?"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (isHindi) "पूछने के कुछ तरीके (Quick Prompts):" else "Recommended Prompts:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Flex flow row of suggestion chip items
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                prompts.forEach { prompt ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onPromptClick(prompt) }
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryOrange)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = prompt,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bgColors = if (message.isUser) {
        PrimaryBlue
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (message.isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = if (message.isUser) {
        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(shape)
                .background(bgColors)
                .padding(12.dp)
        ) {
            Text(
                text = message.text,
                color = contentColor,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun AILoadingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp, 14.dp, 14.dp, 0.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "विचार कर रहा हूँ...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InputSection(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    isHindi: Boolean
) {
    Surface(
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = if (isHindi) "सवाल यहाँ लिखें..." else "Type query here...",
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                shape = RoundedCornerShape(20.dp),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() })
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onSend,
                enabled = value.isNotBlank(),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (value.isNotBlank()) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("ai_send_msg_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = if (value.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

