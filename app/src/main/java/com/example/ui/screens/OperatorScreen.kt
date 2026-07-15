package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DoorstepBooking
import com.example.ui.EMitraViewModel
import com.example.ui.components.IntentUtils
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatorScreen(
    viewModel: EMitraViewModel,
    modifier: Modifier = Modifier
) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    val isHindi = currentLang == "HINDI"
    val bookings by viewModel.allBookings.collectAsState()
    val activeProfile by viewModel.currentProfile.collectAsState()
    val profilesList by viewModel.allProfiles.collectAsState()

    var filterSelected by remember { mutableStateOf("ALL") } // "ALL", "PENDING", "ACCEPTED"
    val processedBookings = bookings.filter { booking ->
        when (filterSelected) {
            "PENDING" -> booking.status == "PENDING"
            "ASSIGNED" -> booking.status == "ASSIGNED" || booking.status == "IN_PROGRESS"
            "COMPLETED" -> booking.status == "COMPLETED"
            else -> true
        }
    }

    var activeTabIndex by remember { mutableStateOf(0) } // 0: Task Board, 1: Secure Dashboard
    
    // Auth security dialog states
    var showAuthDialog by remember { mutableStateOf(false) }
    var selectedProfileToApprove by remember { mutableStateOf<com.example.data.UserProfile?>(null) }
    var authPasswordInput by remember { mutableStateOf("") }
    var authError by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Operator Header Info (fixed top)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(PrimaryBlue, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SupportAgent, contentDescription = "Operator", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = if (isHindi) "ऑपरेटर पोर्टल (Operator Panel)" else "e-Mitra Operator Workspace",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryDarkBlue)
                    )
                    Text(
                        text = if (isHindi) "सक्रिय ऑपरेटर: ${activeProfile?.name ?: "लागिन ऑपरेटर"}" else "Active: ${activeProfile?.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Tab selection Row
        TabRow(
            selectedTabIndex = activeTabIndex,
            containerColor = Color.Transparent,
            contentColor = PrimaryBlue,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Tab(
                selected = activeTabIndex == 0,
                onClick = { activeTabIndex = 0 },
                text = { Text(if (isHindi) "📋 कार्य प्रबंधन" else "📋 Task Board", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("operator_tab_tasks")
            )
            Tab(
                selected = activeTabIndex == 1,
                onClick = { activeTabIndex = 1 },
                text = { Text(if (isHindi) "🔐 सुरक्षित हब" else "🔐 Secure Hub", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                modifier = Modifier.testTag("operator_tab_secure")
            )
        }

        if (activeTabIndex == 0) {
            // Tab 0: Task Board content (LazyColumn wrapping tasks filter and list)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // Add Operator Profile Card management for active officials
                item {
                    var showAddOperatorInput by remember { mutableStateOf(false) }
                    var opName by remember { mutableStateOf("") }
                    var opPhone by remember { mutableStateOf("") }
                    var opAddress by remember { mutableStateOf("") }
                    var opUsername by remember { mutableStateOf("") }
                    var opPassword by remember { mutableStateOf("") }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAddOperatorInput = !showAddOperatorInput },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PersonAdd,
                                        contentDescription = "Add Operator icon",
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isHindi) "मेरी प्रोफ़ाइल: सहयोगी ऑपरेटर जोड़ें" else "My Profile: Add Associate Operator",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = PrimaryDarkBlue
                                    )
                                }
                                Icon(
                                    imageVector = if (showAddOperatorInput) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand/Collapse",
                                    tint = PrimaryBlue
                                )
                            }

                            if (showAddOperatorInput) {
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                OutlinedTextField(
                                    value = opName,
                                    onValueChange = { opName = it },
                                    label = { Text(if (isHindi) "ऑपरेटर का पूरा नाम" else "Operator Full Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = opPhone,
                                    onValueChange = { opPhone = it },
                                    label = { Text(if (isHindi) "ऑपरेटर का मोबाइल नंबर" else "Mobile Number") },
                                    leadingIcon = { Icon(Icons.Default.Call, contentDescription = "Phone") },
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = opAddress,
                                    onValueChange = { opAddress = it },
                                    label = { Text(if (isHindi) "स्थायी पता" else "Full Address") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Address") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = opUsername,
                                    onValueChange = { opUsername = it },
                                    label = { Text(if (isHindi) "लॉगिन यूजरनेम सेट करें" else "Set Operator Username") },
                                    leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = "Username") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = opPassword,
                                    onValueChange = { opPassword = it },
                                    label = { Text(if (isHindi) "लॉगिन पासवर्ड सेट करें" else "Set Password") },
                                    leadingIcon = { Icon(Icons.Default.Password, contentDescription = "Password") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (opName.isBlank() || opPhone.isBlank() || opUsername.isBlank() || opPassword.isBlank()) {
                                            Toast.makeText(context, if (isHindi) "कृपया सभी आवश्यक फील्ड भरें!" else "Please supply all fields!", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        viewModel.addOperatorByProfile(
                                            name = opName,
                                            phone = opPhone,
                                            address = opAddress.ifBlank { "जय भीम डिजिटल ई-मित्र उदरासर" },
                                            usernameInput = opUsername,
                                            passwordInput = opPassword
                                        ) { success ->
                                            if (success) {
                                                Toast.makeText(context, if (isHindi) "नवीनतम सहयोगी ऑपरेटर सफलता पूर्वक एड किया गया!" else "Associate operator registered successfully!", Toast.LENGTH_LONG).show()
                                                opName = ""
                                                opPhone = ""
                                                opAddress = ""
                                                opUsername = ""
                                                opPassword = ""
                                                showAddOperatorInput = false
                                            } else {
                                                Toast.makeText(context, if (isHindi) "यूजरनेम पहले से मौजूद है! नया चुनें।" else "Username occupied, pick another handle!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                ) {
                                    Text(if (isHindi) "सहयोगी ऑपरेटर सहेजें" else "Save Operator Profile", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Search Category / Filters Filter Tab
                item {
                    Text(
                        text = if (isHindi) "कार्य फ़िल्टर करें:" else "Filter Doorstep Tasks:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Pair("ALL", if (isHindi) "सभी" else "All"),
                            Pair("PENDING", if (isHindi) "लंबित" else "New Orders"),
                            Pair("ASSIGNED", if (isHindi) "स्वीकृत" else "My Active"),
                            Pair("COMPLETED", if (isHindi) "पूर्ण" else "Completed")
                        ).forEach { (filterId, label) ->
                            val isSelected = filterSelected == filterId
                            Button(
                                onClick = { filterSelected = filterId },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("operator_filter_$filterId"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                item {
                    Text(
                        text = if (isHindi) "कार्य सूचियां (${processedBookings.size})" else "Active Workspace Bookings (${processedBookings.size})",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryDarkBlue,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (processedBookings.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.FactCheck,
                                    contentDescription = "Cleared",
                                    tint = SuccessGreen.copy(alpha = 0.5f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isHindi) "इस श्रेणी में कोई कार्य उपलब्ध नहीं है!" else "Perfect! No jobs in this category.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(processedBookings) { booking ->
                        OperatorBookingTaskCard(booking, isHindi, viewModel)
                    }
                }
            }
        } else {
            // Tab 1: Secure Admin & Operator Hub content
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // Section 1: Pending ID registrations
                item {
                    Text(
                        text = if (isHindi) "🔑 लंबित आईडी पंजीकरण (Operator Approvals)" else "🔑 Pending Operator ID Registrations",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryDarkBlue,
                        modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                    )
                }

                val pendingOperators = profilesList.filter { it.role == "OPERATOR" && it.ipAddress == "PENDING" }
                if (pendingOperators.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, contentDescription = "None", tint = SuccessGreen)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isHindi) "कोई भी लंबित ऑपरेटर आईडी पंजीकरण नहीं है!" else "No pending operator registrations currently.",
                                        fontSize = 13.sp,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(pendingOperators) { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = profile.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryDarkBlue)
                                    Text(text = "📞 ${profile.mobile}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = "👤 Username: ${profile.username}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                
                                Button(
                                    onClick = {
                                        if (activeProfile?.role == "ADMIN") {
                                            viewModel.approveOperator(profile.id)
                                            Toast.makeText(context, if (isHindi) "सफलतापूर्वक अनुमोदित किया गया!" else "Approved successfully!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            selectedProfileToApprove = profile
                                            authPasswordInput = ""
                                            authError = false
                                            showAuthDialog = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("hub_approve_${profile.id}")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Approve", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isHindi) "मंजूरी दें" else "Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Section 2: Payment Status of Doorstep Services
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isHindi) "💳 सेवाओं की भुगतान स्थिति (Service Payment Hub)" else "💳 Doorstep Service Payments Status",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryDarkBlue,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                if (bookings.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                                Text(if (isHindi) "कोई भी सेवा बुकिंग अभी तक उपलब्ध नहीं है।" else "No bookings found to show payment statuses.")
                            }
                        }
                    }
                } else {
                    items(bookings) { booking ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isHindi) booking.serviceNameHindi else booking.serviceNameEnglish,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = PrimaryDarkBlue
                                        )
                                        Text(
                                            text = "${if (isHindi) "ग्राहक" else "Client"}: ${booking.customerName} (${booking.customerPhone})",
                                            fontSize = 12.sp
                                        )
                                    }

                                    // Payment Badge
                                    val isPaid = booking.paymentStatus == "PAID"
                                    val badgeBgColor = if (isPaid) SuccessGreen.copy(alpha = 0.12f) else SecondaryOrange.copy(alpha = 0.12f)
                                    val badgeTextColor = if (isPaid) SuccessGreen else SecondaryOrange
                                    val badgeLabel = if (isPaid) {
                                        if (isHindi) "भुगतान प्राप्त" else "PAID"
                                    } else {
                                        if (isHindi) "लंबित" else "PENDING"
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(badgeBgColor, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = badgeLabel, color = badgeTextColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "💰 Fee: ₹699",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    // Mark Paid / Mark Pending button
                                    TextButton(
                                        onClick = {
                                            val nextStatus = if (booking.paymentStatus == "PAID") "PENDING" else "PAID"
                                            viewModel.updatePaymentStatus(booking.id, nextStatus)
                                            Toast.makeText(context, if (isHindi) "भुगतान स्थिति अपडेट की गई!" else "Payment status updated!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.textButtonColors(contentColor = PrimaryBlue),
                                        modifier = Modifier.testTag("toggle_payment_${booking.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (booking.paymentStatus == "PAID") Icons.Default.History else Icons.Default.Verified,
                                            contentDescription = "Toggle",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (booking.paymentStatus == "PAID") {
                                                if (isHindi) "लंबित चिह्नित करें" else "Mark PENDING"
                                            } else {
                                                if (isHindi) "प्राप्त चिह्नित करें" else "Mark PAID"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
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

    // Secure Admin Approval Password Dialog
    if (showAuthDialog && selectedProfileToApprove != null) {
        AlertDialog(
            onDismissRequest = { 
                showAuthDialog = false
                selectedProfileToApprove = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = "Security", tint = AlertRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHindi) "सुरक्षा सत्यापन" else "Admin Authorization")
                }
            },
            text = {
                Column {
                    Text(
                        text = if (isHindi) 
                            "ऑपरेटर ${selectedProfileToApprove?.name} को मंजूरी देने के लिए मुख्य प्रशासक 'pdbarupal' का पासवर्ड दर्ज करें:" 
                        else 
                            "Enter Prabhu Dayal's Admin Password to approve operator account '${selectedProfileToApprove?.name}':"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    OutlinedTextField(
                        value = authPasswordInput,
                        onValueChange = { 
                            authPasswordInput = it
                            authError = false
                        },
                        label = { Text(if (isHindi) "पासवर्ड दर्ज करें" else "Admin Password") },
                        isError = authError,
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    if (authError) {
                        Text(
                            text = if (isHindi) "अमान्य एडमिन पासवर्ड!" else "Invalid Admin Password!",
                            color = AlertRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (authPasswordInput == "Bhim@9351") {
                            selectedProfileToApprove?.let {
                                viewModel.approveOperator(it.id)
                                Toast.makeText(context, if (isHindi) "ऑपरेटर आईडी सफलतापूर्वक अनुमोदित की गई!" else "Operator ID approved successfully!", Toast.LENGTH_LONG).show()
                            }
                            showAuthDialog = false
                            selectedProfileToApprove = null
                        } else {
                            authError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.testTag("auth_submit_btn")
                ) {
                    Text(if (isHindi) "सत्यापित करें" else "Verify & Approve")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showAuthDialog = false
                        selectedProfileToApprove = null
                    }
                ) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun OperatorBookingTaskCard(
    booking: DoorstepBooking,
    isHindi: Boolean,
    viewModel: EMitraViewModel
) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }
    var operatorRemarkInput by remember { mutableStateOf("") }

    val statusColor = when (booking.status) {
        "PENDING" -> SecondaryOrange
        "ASSIGNED" -> PrimaryBlue
        "IN_PROGRESS" -> AccentAmber
        "COMPLETED" -> SuccessGreen
        "REJECTED" -> AlertRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("operator_task_card_${booking.id}")
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) booking.serviceNameHindi else booking.serviceNameEnglish,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryDarkBlue)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${if (isHindi) "ग्राहक" else "Client"}: ${booking.customerName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = booking.status,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Body Info
            Text(text = "📞 Phone: ${booking.customerPhone}", fontSize = 13.sp)
            Text(text = "📍 Address: ${booking.address}", fontSize = 13.sp)
            Text(text = "🕒 Schedule Time: ${booking.bookingDate} at ${booking.bookingTime}", fontSize = 13.sp)
            Text(text = "📁 Documents: ${booking.documentPath}", fontSize = 13.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(10.dp))

            // Contact Actions: Click-to-Call, SMS, WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Dial customer
                IconButton(
                    onClick = { IntentUtils.dialNumber(context, booking.customerPhone) },
                    modifier = Modifier
                        .background(PrimaryBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .weight(1f)
                        .testTag("task_dial_btn_${booking.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "कॉल करें" else "Call", color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // WhatsApp dispatch alert
                IconButton(
                    onClick = {
                        val alertMsg = if (isHindi) {
                            "नमस्ते *${booking.customerName}*, मैं जय भीम ई-मित्र उदरासर बीकानेर से ऑपरेटर बात कर रहा हूँ। आपकी doorstep बुकिंग (*${booking.serviceNameHindi}*) प्राप्त हुई है, हम जल्द आ रहे हैं।"
                        } else {
                            "Hello *${booking.customerName}*, e-Mitra representative dialing from Jay Bheem E-Mitra Bikaner regarding doorstep visit application for *${booking.serviceNameEnglish}*."
                        }
                        IntentUtils.openWhatsApp(context, booking.customerPhone, alertMsg)
                    },
                    modifier = Modifier
                        .background(Color(0xFF25D366).copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .weight(1.2f)
                        .testTag("task_whatsapp_btn_${booking.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = Color(0xFF25D366), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "व्हाट्सएप चैट" else "WhatsApp", color = Color(0xFF25D366), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Expand / Update
                Button(
                    onClick = { isExpanded = !isExpanded },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("task_expand_btn_${booking.id}"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isHindi) "अपडेट" else "Update", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown, contentDescription = "Up/Down")
                    }
                }
            }

            // Expanded Update Details Section
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "कार्य प्रगति अपडेट करें (Update status):" else "Update Status & Action Note:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = operatorRemarkInput,
                        onValueChange = { operatorRemarkInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("operator_remark_input_${booking.id}"),
                        placeholder = { Text(if (isHindi) "टिप्पणी लिखें (जैसे: फॉर्म भर दिया, फीस जमा)" else "Operator note e.g. biometric verified") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Accept Assignment (for Pending items) eller In Progress
                        if (booking.status == "PENDING" || booking.status == "REJECTED") {
                            Button(
                                onClick = {
                                    val notes = if (operatorRemarkInput.isEmpty()) "स्वीकृत: ऑपरेटर पवन कुमार रास्ते पर हैं।" else operatorRemarkInput
                                    viewModel.updateBookingStatus(
                                        bookingId = booking.id,
                                        status = "ASSIGNED",
                                        notes = notes,
                                        operatorId = "operator_demo",
                                        operatorName = "पवन कुमार बारूपाल"
                                    )
                                    isExpanded = false
                                    Toast.makeText(context, "Task Accepted successfully!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_accept_task_${booking.id}"),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(if (isHindi) "स्वीकार करें" else "Accept", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Set In Progress
                        if (booking.status == "ASSIGNED") {
                            Button(
                                onClick = {
                                    val notes = if (operatorRemarkInput.isEmpty()) "दस्तावेज जांच जारी है तथा बायोमेट्रिक पूरा हो गया है।" else operatorRemarkInput
                                    viewModel.updateBookingStatus(bookingId = booking.id, status = "IN_PROGRESS", notes = notes)
                                    isExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentAmber),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_inprogress_task_${booking.id}"),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(if (isHindi) "प्रक्रियाधीन" else "Processing", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Complete Task
                        if (booking.status == "ASSIGNED" || booking.status == "IN_PROGRESS") {
                            Button(
                                onClick = {
                                    val notes = if (operatorRemarkInput.isEmpty()) "सफलतापूर्वक आवेदन सरकारी पोर्टल पर सबमिट कर दिया गया है। रसीद नंबर जनरेट हो गया है।" else operatorRemarkInput
                                    viewModel.updateBookingStatus(bookingId = booking.id, status = "COMPLETED", notes = notes)
                                    isExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_complete_task_${booking.id}"),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(if (isHindi) "पूर्ण करें" else "Complete", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Reject Task with correction
                        Button(
                            onClick = {
                                val notes = if (operatorRemarkInput.isEmpty()) "कागजात अधुरे हैं। पुनः सही फोटो अपलोड करें।" else operatorRemarkInput
                                viewModel.updateBookingStatus(bookingId = booking.id, status = "REJECTED", notes = notes)
                                isExpanded = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_reject_task_${booking.id}"),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(if (isHindi) "त्रुटि रिपोर्ट" else "Reject", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
