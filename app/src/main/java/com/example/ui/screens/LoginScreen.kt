package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.EMitraViewModel
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryOrange

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LoginScreen(viewModel: EMitraViewModel) {
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage.collectAsState()
    val isHindi = currentLang == "HINDI"

    var isRegisterMode by remember { mutableStateOf(false) }

    // Login inputs (Separated safely into distinct scopes as requested)
    var customerPhoneInput by remember { mutableStateOf("") }
    var customerPasswordInput by remember { mutableStateOf("") }
    
    var officialIdInput by remember { mutableStateOf("") }
    var officialPasswordInput by remember { mutableStateOf("") }

    var selectedRole by remember { mutableStateOf("CUSTOMER") } // "CUSTOMER", "OPERATOR", "ADMIN"
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Signup / Register inputs
    var regName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regAddress by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regAadhar by remember { mutableStateOf("") }
    var regJanAadhar by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regDob by remember { mutableStateOf("") }
    var regGender by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                // Large Ambedkar center Logo brand
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Jay Bheem Logo",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isHindi) "जय भीम ई-मित्र डिजिटल केंद्र" else "JAY BHEEM E-MITRA CENTRE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = PrimaryBlue,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isHindi) "सुरक्षित लॉगिन एवं डिजिटल पंजीकरण सेवा" else "Secure Access & Digital Enrollment Gateway",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryOrange,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
            }

            if (!isRegisterMode) {
                // LOGIN SCREEN SLOTS
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .testTag("login_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isHindi) "अपने खाते में अधिकृत प्रवेश करें" else "Secure Login",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Role segment Switcher
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = { selectedRole = "CUSTOMER" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedRole == "CUSTOMER") PrimaryBlue else Color.Transparent,
                                        contentColor = if (selectedRole == "CUSTOMER") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = if (isHindi) "ग्राहक (Customer)" else "Customer",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                Button(
                                    onClick = { selectedRole = "OPERATOR" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedRole == "OPERATOR") SecondaryOrange else if (selectedRole == "ADMIN") SecondaryOrange else Color.Transparent,
                                        contentColor = if (selectedRole == "OPERATOR" || selectedRole == "ADMIN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = if (isHindi) "अधिकारी (Official)" else "Official/Staff",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            if (selectedRole == "OPERATOR" || selectedRole == "ADMIN") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = selectedRole == "OPERATOR",
                                        onClick = { selectedRole = "OPERATOR" },
                                        label = { Text(if (isHindi) "ऑपरेटर ऑथ" else "Operator Auth", fontSize = 11.sp) }
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    FilterChip(
                                        selected = selectedRole == "ADMIN",
                                        onClick = { selectedRole = "ADMIN" },
                                        label = { Text(if (isHindi) "एडमिन ऑथ" else "Admin Auth", fontSize = 11.sp) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (selectedRole == "CUSTOMER") {
                                // CUSTOMER INPUTS
                                OutlinedTextField(
                                    value = customerPhoneInput,
                                    onValueChange = { customerPhoneInput = it },
                                    label = { Text(if (isHindi) "ग्राहक विवरण (Phone / Username)" else "Customer Phone / Username") },
                                    leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = "Customer ID", tint = PrimaryBlue) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_id_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = customerPasswordInput,
                                    onValueChange = { customerPasswordInput = it },
                                    label = { Text(if (isHindi) "ग्राहक पासवर्ड (Password)" else "Customer Password") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Customer Password", tint = PrimaryBlue) },
                                    trailingIcon = {
                                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle password visibility"
                                            )
                                        }
                                    },
                                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_password_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            } else {
                                // OFFICIAL/OPERATOR INPUTS
                                OutlinedTextField(
                                    value = officialIdInput,
                                    onValueChange = { officialIdInput = it },
                                    label = { Text(if (isHindi) "अधिकारी सर्विस आईडी (Staff ID)" else "Official Staff ID / Username") },
                                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = "Official ID", tint = SecondaryOrange) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_id_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = officialPasswordInput,
                                    onValueChange = { officialPasswordInput = it },
                                    label = { Text(if (isHindi) "अधिकारी सुरक्षा कोड (Passcode)" else "Official Safety Passcode") },
                                    leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Official Password", tint = SecondaryOrange) },
                                    trailingIcon = {
                                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                            Icon(
                                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Toggle password visibility"
                                            )
                                        }
                                    },
                                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_password_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Authorize Login button
                            Button(
                                onClick = {
                                    val (selectedId, selectedPassword) = if (selectedRole == "CUSTOMER") {
                                        customerPhoneInput to customerPasswordInput
                                    } else {
                                        officialIdInput to officialPasswordInput
                                    }

                                    if (selectedId.isBlank() || selectedPassword.isBlank()) {
                                        Toast.makeText(context, if (isHindi) "कृपया आईडी तथा पासवर्ड दोनों दर्ज करें!" else "Please supply both credentials ID & Password!", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    viewModel.secureLogin(selectedId, selectedPassword, selectedRole) { success, nameOrStatus ->
                                        if (success) {
                                            Toast.makeText(context, if (isHindi) "लॉगिन सफल! सुस्वागतम्, $nameOrStatus" else "Login Approved! Welcome back, $nameOrStatus", Toast.LENGTH_SHORT).show()
                                        } else {
                                            if (nameOrStatus == "PENDING_APPROVAL") {
                                                Toast.makeText(context, if (isHindi) "आपकी ऑपरेटर आईडी अभी लंबित है! एडमिन प्रभु दयाल द्वारा अप्रूव होने का इंतजार करें।" else "Your Operator ID is pending approval! Wait for Admin Prabhu Dayal's approval.", Toast.LENGTH_LONG).show()
                                            } else {
                                                Toast.makeText(context, if (isHindi) "गलत आईडी या पासवर्ड! कृपया दोबारा जांचें।" else "Wrong ID/Password. Verify configuration!", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("login_submit_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedRole == "CUSTOMER") PrimaryBlue else SecondaryOrange
                                )
                            ) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = "Lock", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "सुरक्षित लॉगिन करें" else "Secure Log In",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Customer Enrollment Signup Link
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isRegisterMode = true }
                            .testTag("sign_up_trigger_card"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SecondaryOrange.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, SecondaryOrange.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.HowToReg, contentDescription = "Register", tint = SecondaryOrange)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isHindi) "नया ग्राहक खाता बनाएं (पंजीकरण करें)" else "New Customer? Sign up & Save Profile Data",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = SecondaryOrange
                            )
                        }
                    }
                }

                // Demo Quick Shortcuts Section
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = if (isHindi) "त्वरित परीक्षण मार्गदर्शिका (Evaluator Shortcuts)" else "Developer Demo Shortcuts:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        textAlign = TextAlign.Start
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isHindi) "परीक्षण हेतु नीचे दिए गए विकल्पों पर क्लिक करके तुरंत लॉगिन करें:" else "Click below to auto-fill credentials for instantaneous login:",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        customerPhoneInput = "customer"
                                        customerPasswordInput = "1234"
                                        selectedRole = "CUSTOMER"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue.copy(alpha = 0.15f), contentColor = PrimaryBlue),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("ग्राहक/Guest", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        officialIdInput = "operator"
                                        officialPasswordInput = "1234"
                                        selectedRole = "OPERATOR"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryOrange.copy(alpha = 0.15f), contentColor = SecondaryOrange),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("ऑपरेटर/Staff", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        officialIdInput = "pdbarupal"
                                        officialPasswordInput = "Bhim@9351"
                                        selectedRole = "ADMIN"
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("एडमिन/Admin", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

            } else {
                // REGISTRATION MODE (ENROLLMENT FOR CUSTOMERS)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .testTag("signup_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isHindi) "नया ए-मित्र ग्राहक पंजीकरण" else "Create Customer Account & Save Profile",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = PrimaryBlue,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = if (isHindi) "यहाँ सेव डेटा सरकारी फॉर्म भरने में स्वतः उपयोग में लाया जायेगा" else "Saved profile will be autofilled into doorstep service forms",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                textAlign = TextAlign.Start
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Rich input fields
                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it },
                                label = { Text(if (isHindi) "पूरा नाम दर्ज करें (English/Hindi)" else "Full Name") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { regPhone = it },
                                label = { Text(if (isHindi) "मोबाइल नंबर" else "Mobile Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regAddress,
                                onValueChange = { regAddress = it },
                                label = { Text(if (isHindi) "स्थायी पूरा पता" else "Full Permanent Address") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = "Address") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = regGender,
                                    onValueChange = { regGender = it },
                                    label = { Text(if (isHindi) "लिंग" else "Gender") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = regDob,
                                    onValueChange = { regDob = it },
                                    label = { Text(if (isHindi) "जन्म तिथि" else "Date of Birth") },
                                    modifier = Modifier.weight(1.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regAadhar,
                                onValueChange = { regAadhar = it },
                                label = { Text(if (isHindi) "12-अंकीय आधार कार्ड संख्या" else "Aadhaar Card Number (12-digit)") },
                                leadingIcon = { Icon(Icons.Default.AssignmentInd, contentDescription = "Aadhaar") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regJanAadhar,
                                onValueChange = { regJanAadhar = it },
                                label = { Text(if (isHindi) "जन आधार कार्ड संख्या (Jan Aadhaar)" else "Jan Aadhaar Number") },
                                leadingIcon = { Icon(Icons.Default.Atm, contentDescription = "JanAadhar") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = { Text(if (isHindi) "इ-मेल आईडी" else "Email Address") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (isHindi) "लॉगिन विवरण सेट करें" else "Set Security Credentials",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SecondaryOrange,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regUsername,
                                onValueChange = { regUsername = it },
                                label = { Text(if (isHindi) "लॉगिन यूजरनेम सेट करें" else "Choose Login Username") },
                                leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = "Reg Username") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = { Text(if (isHindi) "सुरक्षित पासवर्ड (8-अक्षर)" else "Define Pass Code") },
                                leadingIcon = { Icon(Icons.Default.Password, contentDescription = "Reg Password") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { isRegisterMode = false },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(if (isHindi) "रद्द करें" else "Cancel")
                                }

                                Button(
                                    onClick = {
                                        if (regName.isBlank() || regPhone.isBlank() || regUsername.isBlank() || regPassword.isBlank()) {
                                            Toast.makeText(context, if (isHindi) "कृपया नाम, फोन, आईडी और पासवर्ड अवश्य भरें!" else "Please specify Name, Mobile, Username, and Password!", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        viewModel.registerCustomer(
                                            name = regName,
                                            phone = regPhone,
                                            address = regAddress,
                                            usernameInput = regUsername,
                                            passwordInput = regPassword,
                                            aadharCard = regAadhar,
                                            janAadhar = regJanAadhar,
                                            userEmail = regEmail,
                                            userDob = regDob,
                                            userGender = regGender
                                        ) { success ->
                                            if (success) {
                                                Toast.makeText(context, if (isHindi) "पंजीकरण सफल! खाता सेव हो गया।" else "Customer details saved & enrolled successfully!", Toast.LENGTH_LONG).show()
                                                isRegisterMode = false
                                            } else {
                                                Toast.makeText(context, if (isHindi) "यूजरनेम पहले से मौजूद है! दूसरा चुनें।" else "Username occupied, choose another unique handle!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                ) {
                                    Text(if (isHindi) "पंजीकरण सेव करें" else "Save & Register", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
