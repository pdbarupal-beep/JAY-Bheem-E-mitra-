package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EMitraService
import com.example.ui.EMitraViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: EMitraViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentLang by viewModel.currentLanguage.collectAsState()
    val isHindi = currentLang == "HINDI"
    
    val bookings by viewModel.allBookings.collectAsState()
    val servicesList by viewModel.services.collectAsState()
    val profilesList by viewModel.allProfiles.collectAsState()

    var showAddServiceForm by remember { mutableStateOf(false) }

    // Input fields for adding new service
    var newNameH by remember { mutableStateOf("") }
    var newNameE by remember { mutableStateOf("") }
    var newCatH by remember { mutableStateOf("") }
    var newCatE by remember { mutableStateOf("") }
    var newLink by remember { mutableStateOf("") }
    var newDescH by remember { mutableStateOf("") }
    var newDescE by remember { mutableStateOf("") }
    var newDocsH by remember { mutableStateOf("") }
    var newDocsE by remember { mutableStateOf("") }

    // Calculate Admin stats
    val totalBookings = bookings.size
    val pendingBookings = bookings.count { it.status == "PENDING" }
    val completedBookings = bookings.count { it.status == "COMPLETED" }
    val simulatedRevenue = completedBookings * 150 // Mocking ₹150 rupee rate per standard doorstep verification form

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_dashboard")
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // App title
        item {
            Text(
                text = if (isHindi) "व्यवस्थापक पैनल (Admin Panel)" else "Main Admin Controller",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryDarkBlue,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Stats Dashboard Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Bookings count and completed
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = if (isHindi) "कुल बुकिंग" else "Tot Bookings",
                        value = totalBookings.toString(),
                        color = PrimaryBlue,
                        icon = Icons.Default.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (isHindi) "पूर्ण आवेदन" else "Completed",
                        value = completedBookings.toString(),
                        color = SuccessGreen,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Pendings count and mock revenue earnings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = if (isHindi) "लंबित" else "Pendings",
                        value = pendingBookings.toString(),
                        color = SecondaryOrange,
                        icon = Icons.Default.Pending,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (isHindi) "कुल आमदनी (Mock)" else "Est Revenue",
                        value = "₹$simulatedRevenue",
                        color = AwardGold,
                        icon = Icons.Default.MonetizationOn,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Section: Catalog service directory controls
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "ई-मित्र सेवा डायरेक्टरी प्रबंधन" else "e-Mitra Directory Management",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryDarkBlue
                )
                Button(
                    onClick = { showAddServiceForm = !showAddServiceForm },
                    colors = ButtonDefaults.buttonColors(containerColor = if (showAddServiceForm) AlertRed else PrimaryBlue),
                    modifier = Modifier.testTag("admin_toggle_form_btn")
                ) {
                    Icon(if (showAddServiceForm) Icons.Default.Close else Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showAddServiceForm) (if (isHindi) "बंद करें" else "Close") else (if (isHindi) "नया जोड़ें" else "Add New"))
                }
            }
        }

        // Add Service Dynamic Form View
        item {
            AnimatedVisibility(visible = showAddServiceForm) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .testTag("admin_add_service_form"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PrimaryBlue),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isHindi) "नई ई-मित्र सेवा विवरण प्रविष्ट करें:" else "Enter New Scheme / Service details:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = PrimaryBlue,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = newNameH,
                            onValueChange = { newNameH = it },
                            label = { Text(if (isHindi) "सेवा का नाम (हिन्दी)" else "Service Name (Hindi)") },
                            modifier = Modifier.fillMaxWidth().testTag("add_name_h_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newNameE,
                            onValueChange = { newNameE = it },
                            label = { Text(if (isHindi) "सेवा का नाम (English)" else "Service Name (English)") },
                            modifier = Modifier.fillMaxWidth().testTag("add_name_e_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newCatH,
                                onValueChange = { newCatH = it },
                                label = { Text(if (isHindi) "श्रेणी (हिन्दी)" else "Category (Hindi)") },
                                modifier = Modifier.weight(1f).testTag("add_cat_h_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = newCatE,
                                onValueChange = { newCatE = it },
                                label = { Text(if (isHindi) "श्रेणी (English)" else "Category (English)") },
                                modifier = Modifier.weight(1f).testTag("add_cat_e_input"),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newLink,
                            onValueChange = { newLink = it },
                            label = { Text("Govt Portal/SSO URL Link") },
                            modifier = Modifier.fillMaxWidth().testTag("add_link_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newDescH,
                            onValueChange = { newDescH = it },
                            label = { Text(if (isHindi) "विवरण (हिन्दी)" else "Description (Hindi)") },
                            modifier = Modifier.fillMaxWidth().testTag("add_desc_h_input"),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newDescE,
                            onValueChange = { newDescE = it },
                            label = { Text(if (isHindi) "विवरण (English)" else "Description (English)") },
                            modifier = Modifier.fillMaxWidth().testTag("add_desc_e_input"),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newDocsH,
                            onValueChange = { newDocsH = it },
                            label = { Text(if (isHindi) "दस्तावेज़ सूची (अल्पविराम ',' द्वारा अलग करें)" else "Docs Checklist (separate with ',')") },
                            placeholder = { Text("e.g. आधार कार्ड, राशन कार्ड, फोटो") },
                            modifier = Modifier.fillMaxWidth().testTag("add_docs_h_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = newDocsE,
                            onValueChange = { newDocsE = it },
                            label = { Text("English Docs Checklist (comma separated)") },
                            placeholder = { Text("e.g. Aadhaar Card, Photo, Signature") },
                            modifier = Modifier.fillMaxWidth().testTag("add_docs_e_input")
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                if (newNameH.isBlank() || newNameE.isBlank() || newCatE.isBlank()) {
                                    Toast.makeText(context, "Please complete fields", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.createNewService(
                                    nameH = newNameH,
                                    nameE = newNameE,
                                    catH = if (newCatH.isEmpty()) "पब्लिक सर्विसेज" else newCatH,
                                    catE = newCatE,
                                    link = if (newLink.isEmpty()) "https://sso.rajasthan.gov.in" else newLink,
                                    descH = if (newDescH.isEmpty()) "विवरण उपलब्ध नहीं" else newDescH,
                                    descE = if (newDescE.isEmpty()) "No Description" else newDescE,
                                    docsH = if (newDocsH.isEmpty()) "1. पहचान प्रमाण" else newDocsH,
                                    docsE = if (newDocsE.isEmpty()) "1. ID Proof" else newDocsE,
                                    isGov = true
                                )
                                showAddServiceForm = false
                                Toast.makeText(context, "Service Added successfully!", Toast.LENGTH_SHORT).show()
                                
                                // clear
                                newNameH = ""
                                newNameE = ""
                                newCatH = ""
                                newCatE = ""
                                newLink = ""
                                newDescH = ""
                                newDescE = ""
                                newDocsH = ""
                                newDocsE = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_save_service_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isHindi) "डेटा सुरक्षित सहेजें" else "Save Service To Database", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Header list of directory items
        item {
            Text(
                text = if (isHindi) "सक्रिय सेवा सूचियाँ (Direct Catalog)" else "Active Catalog Services",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
            )
        }

        items(servicesList) { service ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) service.nameHindi else service.nameEnglish,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isHindi) service.categoryHindi else service.categoryEnglish,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { viewModel.deleteService(service.id) },
                        modifier = Modifier.testTag("admin_delete_service_${service.id}")
                    ) {
                        Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = AlertRed)
                    }
                }
            }
        }

        // Section: Active User Roles
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = if (isHindi) "रजिस्टर्ड ऑपरेटर और ग्राहक सूचियाँ" else "Registered Users & Staff Roster",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryDarkBlue,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(profilesList) { profile ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        val icon = when (profile.role) {
                            "ADMIN" -> Icons.Default.AdminPanelSettings
                            "OPERATOR" -> Icons.Default.SupportAgent
                            else -> Icons.Default.Person
                        }
                        val labelColor = when (profile.role) {
                            "ADMIN" -> AlertRed
                            "OPERATOR" -> PrimaryBlue
                            else -> SuccessGreen
                        }
                        Icon(imageVector = icon, contentDescription = profile.role, tint = labelColor)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = profile.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (profile.role == "OPERATOR" && profile.ipAddress == "PENDING") {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(AlertRed.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) "लंबित" else "PENDING",
                                            color = AlertRed,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Mob: ${profile.mobile} | ID: ${profile.username}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    if (profile.role == "OPERATOR" && profile.ipAddress == "PENDING") {
                        Button(
                            onClick = {
                                viewModel.approveOperator(profile.id)
                                Toast.makeText(context, if (isHindi) "ऑपरेटर आईडी अनुमोदित कर दी गई है!" else "Operator ID Approved Successfully!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(if (isHindi) "मंजूरी दें (Approve)" else "Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
