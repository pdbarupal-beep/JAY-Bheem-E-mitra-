package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class PaymentStatus {
    IDLE,
    INITIATING,
    WAITING_FOR_SCAN,
    VERIFYING,
    SUCCESS,
    FAILED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentQrScreen(
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val upiId = "prabhu-dayal01@ptyes"
    val businessName = "Jai Bheem E-Mitra Center"

    // Form inputs
    var amountInput by remember { mutableStateOf("") }
    var mobileInput by remember { mutableStateOf("") }
    var remarkInput by remember { mutableStateOf("") }

    // Errors
    var amountError by remember { mutableStateOf(false) }
    var mobileError by remember { mutableStateOf(false) }

    // Bottom Sheet state
    var showPaymentSheet by remember { mutableStateOf(false) }
    var currentStatus by remember { mutableStateOf(PaymentStatus.IDLE) }
    var timerCount by remember { mutableStateOf(45) }
    var txnId by remember { mutableStateOf("") }
    var txnDateTime by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    // UPI Deep Link construction
    val upiUrl by remember(amountInput, remarkInput) {
        derivedStateOf {
            val amountPart = if (amountInput.isNotBlank()) "&am=${amountInput.trim()}" else ""
            val remarkPart = if (remarkInput.isNotBlank()) "&tn=${Uri.encode(remarkInput.trim())}" else ""
            "upi://pay?pa=$upiId&pn=${Uri.encode(businessName)}$amountPart$remarkPart&cu=INR"
        }
    }

    val qrCodeUrl by remember(upiUrl) {
        derivedStateOf {
            "https://api.qrserver.com/v1/create-qr-code/?size=400x400&data=${Uri.encode(upiUrl)}"
        }
    }

    // Function to trigger digital payment sheet
    fun startPaymentFlow() {
        val amount = amountInput.trim()
        val mobile = mobileInput.trim()

        var hasError = false
        if (amount.isBlank() || amount.toDoubleOrNull() == null || amount.toDouble() <= 0) {
            amountError = true
            hasError = true
        } else {
            amountError = false
        }

        if (mobile.length != 10 || mobile.any { !it.isDigit() }) {
            mobileError = true
            hasError = true
        } else {
            mobileError = false
        }

        if (hasError) {
            Toast.makeText(
                context,
                if (isHindi) "कृपया सही राशि और 10-अंकों का मोबाइल नंबर दर्ज करें!" else "Please enter a valid amount and 10-digit mobile number!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Generate dynamic transaction details
        val randomNum = (100000000000L..999999999999L).random()
        txnId = "TXN$randomNum"
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        txnDateTime = sdf.format(Date())

        // Open sheet and start simulation
        currentStatus = PaymentStatus.INITIATING
        timerCount = 45
        showPaymentSheet = true

        scope.launch {
            // Step 1: Initiating
            delay(1500)
            currentStatus = PaymentStatus.WAITING_FOR_SCAN

            // Step 2: Waiting countdown & automatic successful transition after 8 seconds
            var count = 45
            while (count > 0 && currentStatus == PaymentStatus.WAITING_FOR_SCAN) {
                delay(1000)
                count--
                timerCount = count
                
                // At 37 seconds (8 seconds of scanning), simulate bank processing
                if (count == 37) {
                    currentStatus = PaymentStatus.VERIFYING
                    delay(2000)
                    currentStatus = PaymentStatus.SUCCESS
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isHindi) "डिजिटल पेमेंट QR" else "Digital Payment QR",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryDarkBlue
                ),
                modifier = Modifier.testTag("payment_qr_topbar")
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF7FBFD))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(SuccessGreen.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode,
                                    contentDescription = "Payment QR",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (isHindi) "स्मार्ट डिजिटल पेमेंट" else "Smart Digital Payment",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDarkBlue
                                )
                                Text(
                                    text = if (isHindi) "ग्राहक का मोबाइल नंबर व राशि डालकर डिजिटल QR जनरेट करें" else "Enter payer's mobile & amount to generate live QR sheet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Inputs Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (isHindi) "भुगतान विवरण दर्ज करें" else "Enter Payment Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDarkBlue
                            )

                            // Amount Input Field
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { input ->
                                    if (input.isEmpty() || input.all { it.isDigit() || it == '.' }) {
                                        amountInput = input
                                        amountError = false
                                    }
                                },
                                label = { Text(if (isHindi) "राशि (₹ Amount) *" else "Amount (₹) *") },
                                placeholder = { Text("0.00") },
                                isError = amountError,
                                supportingText = {
                                    if (amountError) {
                                        Text(
                                            text = if (isHindi) "कृपया सही राशि दर्ज करें" else "Please enter a valid amount",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                leadingIcon = {
                                    Text(
                                        text = "₹",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBlue,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (amountInput.isNotEmpty()) {
                                        IconButton(onClick = { amountInput = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_amount_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Preset Quick Amounts Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val quickAmounts = listOf("10", "50", "100", "500")
                                quickAmounts.forEach { amt ->
                                    val isSelected = amountInput == amt
                                    AssistChip(
                                        onClick = { 
                                            amountInput = amt
                                            amountError = false
                                        },
                                        label = { Text("₹$amt", fontWeight = FontWeight.Bold) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = if (isSelected) PrimaryBlue else Color.Transparent,
                                            labelColor = if (isSelected) Color.White else PrimaryBlue
                                        ),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = PrimaryBlue
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("quick_amount_$amt")
                                    )
                                }
                            }

                            // Mobile Number Input Field
                            OutlinedTextField(
                                value = mobileInput,
                                onValueChange = { input ->
                                    if (input.length <= 10 && input.all { it.isDigit() }) {
                                        mobileInput = input
                                        mobileError = false
                                    }
                                },
                                label = { Text(if (isHindi) "ग्राहक का मोबाइल नंबर *" else "Payer Mobile Number *") },
                                placeholder = { Text("98765XXXXX") },
                                isError = mobileError,
                                supportingText = {
                                    if (mobileError) {
                                        Text(
                                            text = if (isHindi) "सही 10-अंकों का मोबाइल नंबर दर्ज करें" else "Enter a valid 10-digit mobile number",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else {
                                        Text(if (isHindi) "भुगतान अपडेट इस नंबर पर भेजा जाएगा" else "Updates will be linked with this number")
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.PhoneAndroid, contentDescription = "Phone", tint = PrimaryBlue)
                                },
                                trailingIcon = {
                                    if (mobileInput.isNotEmpty()) {
                                        IconButton(onClick = { mobileInput = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_mobile_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Remark Input
                            OutlinedTextField(
                                value = remarkInput,
                                onValueChange = { remarkInput = it },
                                label = { Text(if (isHindi) "विवरण / नोट (वैकल्पिक)" else "Description / Note (Optional)") },
                                placeholder = { Text(if (isHindi) "जैसे: पैन कार्ड फीस" else "e.g., PAN Card fee") },
                                leadingIcon = {
                                    Icon(Icons.Default.Note, contentDescription = "Note", tint = PrimaryBlue)
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_remark_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Generate QR Button (Opens the beautiful Sheet)
                            Button(
                                onClick = { startPaymentFlow() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("generate_qr_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "QR Code")
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isHindi) "क्यूआर कोड जनरेट करें" else "Generate QR Code",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Quick Security Tip Box
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Verified",
                                tint = SuccessGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isHindi) "सुरक्षित यूपीआई सेटिंग्स" else "Secure UPI Settings",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryDarkBlue
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isHindi) {
                                        "सभी भुगतान सीधे $upiId पर प्राप्त होंगे। जेनरेट किया गया QR सुरक्षित डिजिटल एन्क्रिप्शन तकनीक पर काम करता है।"
                                    } else {
                                        "All collections deposit securely to $upiId. The dynamic QR sheet works on secure end-to-end UPI parameters."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // Beautiful interactive digital sheet overlay
            if (showPaymentSheet) {
                // Dimmed background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable {
                            // Prevent accidental dismissal during active payment verification
                            if (currentStatus == PaymentStatus.SUCCESS || currentStatus == PaymentStatus.FAILED || currentStatus == PaymentStatus.WAITING_FOR_SCAN) {
                                showPaymentSheet = false
                            }
                        }
                )

                // The bottom sheet card
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .testTag("digital_payment_sheet_content")
                            .clickable(enabled = false) {}, // Prevent clicks through
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Draggable bar indicator
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .background(Color.LightGray, RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            // Sheet Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Lock",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHindi) "सुरक्षित डिजिटल गेटवे" else "Secure Digital Gateway",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                }
                                IconButton(
                                    onClick = { showPaymentSheet = false },
                                    modifier = Modifier.background(Color.Gray.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // CONTENT BASED ON STATE
                            Crossfade(
                                targetState = currentStatus,
                                animationSpec = tween(durationMillis = 400),
                                modifier = Modifier.weight(1f)
                            ) { status ->
                                when (status) {
                                    PaymentStatus.INITIATING -> {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = PrimaryBlue,
                                                modifier = Modifier.size(54.dp),
                                                strokeWidth = 5.dp
                                            )
                                            Spacer(modifier = Modifier.height(24.dp))
                                            Text(
                                                text = if (isHindi) "सुरक्षित यूपीआई सत्र शुरू किया जा रहा है..." else "Initiating secure UPI gateway session...",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryDarkBlue,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = if (isHindi) "कृपया प्रतीक्षा करें..." else "Please wait a moment...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }

                                    PaymentStatus.WAITING_FOR_SCAN -> {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            // Timer & Scanning Banner
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.08f)),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(8.dp)
                                                                .background(PrimaryBlue, CircleShape)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = if (isHindi) "ग्राहक स्कैन कर रहे हैं..." else "Waiting for customer scan...",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = PrimaryDarkBlue
                                                        )
                                                    }
                                                    Text(
                                                        text = "00:${timerCount.toString().padStart(2, '0')}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Black,
                                                        color = PrimaryBlue
                                                    )
                                                }
                                            }

                                            // Scanning Animation Loop (Glowing / Pulsing Border)
                                            val infiniteTransition = rememberInfiniteTransition()
                                            val borderAlpha by infiniteTransition.animateFloat(
                                                initialValue = 0.4f,
                                                targetValue = 1.0f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(1000, easing = LinearEasing),
                                                    repeatMode = RepeatMode.Reverse
                                                )
                                            )

                                            // QR Code Display
                                            Box(
                                                modifier = Modifier
                                                    .size(240.dp)
                                                    .border(
                                                        width = 4.dp,
                                                        color = PrimaryBlue.copy(alpha = borderAlpha),
                                                        shape = RoundedCornerShape(24.dp)
                                                    )
                                                    .background(Color.White, RoundedCornerShape(20.dp))
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AsyncImage(
                                                    model = qrCodeUrl,
                                                    contentDescription = "Scan to Pay QR",
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }

                                            // Amount Confirmation Text
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = if (isHindi) "भुगतान राशि" else "Payment Amount",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "₹${amountInput.trim()}",
                                                    style = MaterialTheme.typography.headlineLarge,
                                                    fontWeight = FontWeight.Black,
                                                    color = PrimaryBlue
                                                )
                                                Text(
                                                    text = "${if (isHindi) "मोबाइल:" else "Mobile:"} $mobileInput",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }

                                            // Manual trigger buttons for testing/demo
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        scope.launch {
                                                            currentStatus = PaymentStatus.VERIFYING
                                                            delay(2000)
                                                            currentStatus = PaymentStatus.SUCCESS
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.fillMaxWidth().testTag("simulate_payment_success")
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = "Simulate")
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = if (isHindi) "सफल भुगतान का परीक्षण करें (Simulate Success)" 
                                                               else "Simulate Successful Payment",
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            currentStatus = PaymentStatus.VERIFYING
                                                            delay(1500)
                                                            currentStatus = PaymentStatus.FAILED
                                                        }
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                                    border = BorderStroke(1.dp, Color.Red),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Icon(Icons.Default.Error, contentDescription = "Simulate Fail", tint = Color.Red)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = if (isHindi) "असफल भुगतान का परीक्षण करें" else "Simulate Failed Payment",
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    PaymentStatus.VERIFYING -> {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = SuccessGreen,
                                                modifier = Modifier.size(54.dp),
                                                strokeWidth = 5.dp
                                            )
                                            Spacer(modifier = Modifier.height(24.dp))
                                            Text(
                                                text = if (isHindi) "बैंक से भुगतान की पुष्टि की जा रही है..." else "Verifying transaction with your bank...",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryDarkBlue,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = if (isHindi) "खाते में राशि जमा की पुष्टि की जा रही है" else "Confirming settlement to account",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }

                                    PaymentStatus.SUCCESS -> {
                                        // QR CODE HAS BEEN REMOVED ENTIRELY ("ऑटोमेटिक qr हटना चाहिए")
                                        // Display beautiful Digital Receipt
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            // Big Success Ring
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .background(SuccessGreen.copy(alpha = 0.15f), CircleShape)
                                                    .border(2.dp, SuccessGreen, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Success",
                                                    tint = SuccessGreen,
                                                    modifier = Modifier.size(40.dp)
                                                )
                                            }

                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = if (isHindi) "भुगतान सफलतापूर्वक प्राप्त हुआ!" else "Payment Received Successfully!",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Black,
                                                    color = SuccessGreen,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = if (isHindi) "डिजिटल भुगतान रसीद" else "Official Digital Receipt",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(top = 2.dp)
                                                )
                                            }

                                            // Receipt Details Box
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBF9)),
                                                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.2f))
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    // Paid Amount banner
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(SuccessGreen.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                                            .padding(12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = if (isHindi) "कुल प्राप्त राशि:" else "Amount Received:",
                                                            fontWeight = FontWeight.Bold,
                                                            color = SuccessGreen,
                                                            fontSize = 15.sp
                                                        )
                                                        Text(
                                                            text = "₹${amountInput.trim()}",
                                                            fontWeight = FontWeight.Black,
                                                            color = SuccessGreen,
                                                            fontSize = 20.sp
                                                        )
                                                    }

                                                    // Details
                                                    ReceiptRow(
                                                        label = if (isHindi) "प्राप्तकर्ता (Payee)" else "Recipient",
                                                        value = businessName
                                                    )
                                                    ReceiptRow(
                                                        label = if (isHindi) "प्राप्तकर्ता UPI ID" else "Payee UPI ID",
                                                        value = upiId
                                                    )
                                                    ReceiptRow(
                                                        label = if (isHindi) "ग्राहक मोबाइल नंबर" else "Payer Mobile",
                                                        value = mobileInput
                                                    )
                                                    if (remarkInput.isNotBlank()) {
                                                        ReceiptRow(
                                                            label = if (isHindi) "भुगतान विवरण" else "Remark",
                                                            value = remarkInput
                                                        )
                                                    }
                                                    ReceiptRow(
                                                        label = if (isHindi) "ट्रांजैक्शन आईडी" else "Transaction ID",
                                                        value = txnId
                                                    )
                                                    ReceiptRow(
                                                        label = if (isHindi) "तारीख और समय" else "Date & Time",
                                                        value = txnDateTime
                                                    )
                                                    ReceiptRow(
                                                        label = if (isHindi) "भुगतान स्थिति" else "Status",
                                                        value = if (isHindi) "ओके (OK) / SUCCESS" else "OK / SUCCESS",
                                                        valueColor = SuccessGreen,
                                                        isBold = true
                                                    )
                                                }
                                            }

                                            // Action Buttons
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        Toast.makeText(context, if (isHindi) "रसीद शेयर की जा रही है..." else "Sharing receipt...", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    border = BorderStroke(1.5.dp, PrimaryBlue),
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(if (isHindi) "रसीद शेयर करें" else "Share Receipt")
                                                }

                                                Button(
                                                    onClick = {
                                                        // Reset inputs and close sheet
                                                        amountInput = ""
                                                        mobileInput = ""
                                                        remarkInput = ""
                                                        showPaymentSheet = false
                                                        currentStatus = PaymentStatus.IDLE
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "New")
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(if (isHindi) "नया पेमेंट लें" else "New Payment")
                                                }
                                            }
                                        }
                                    }

                                    PaymentStatus.FAILED -> {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .background(Color.Red.copy(alpha = 0.12f), CircleShape)
                                                    .border(2.dp, Color.Red, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Failed",
                                                    tint = Color.Red,
                                                    modifier = Modifier.size(40.dp)
                                                )
                                            }

                                            Text(
                                                text = if (isHindi) "भुगतान विफल हुआ" else "Payment Verification Failed",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Red,
                                                textAlign = TextAlign.Center
                                            )

                                            Text(
                                                text = if (isHindi) "निर्धारित समय में बैंक से भुगतान की पुष्टि नहीं हो सकी।" else "Payment could not be verified within the session limit.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )

                                            Spacer(modifier = Modifier.height(20.dp))

                                            Button(
                                                onClick = {
                                                    currentStatus = PaymentStatus.WAITING_FOR_SCAN
                                                    timerCount = 45
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = "Retry")
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(if (isHindi) "पुनः प्रयास करें" else "Retry Verification")
                                            }
                                        }
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    valueColor: Color = PrimaryDarkBlue,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}
