package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.ui.EMitraViewModel
import com.example.ui.Screen
import com.example.ui.components.WhatsAppFloatingButton
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CustomerScreen
import com.example.ui.screens.OperatorScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.*
import androidx.compose.ui.platform.LocalContext
import com.example.data.UserNotification

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                // Initialize modern Viewmodel reactively inside compose content tree
                val viewModel: EMitraViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                
                val currentScreen by viewModel.currentScreen.collectAsState()
                val currentLang by viewModel.currentLanguage.collectAsState()
                val activeRole by viewModel.activeRole.collectAsState()
                
                val isHindi = currentLang == "HINDI"
                var showNotificationDialog by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("main_scaffold"),
                    topBar = {
                        Column {
                            val currentProfile by viewModel.currentProfile.collectAsState()
                            // Top branding & utility bar
                            CenterAlignedTopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.app_logo),
                                            contentDescription = "Logo",
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "जय भीम ई-मित्र" else "JAY BHEEM E-MITRA",
                                            fontWeight = FontWeight.Black,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontSize = 17.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                actions = {
                                    // Quick Language Toggle
                                    TextButton(
                                        onClick = { viewModel.toggleLanguage() },
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .testTag("lang_toggle_btn")
                                            .border(1.dp, PrimaryBlue, RoundedCornerShape(20.dp))
                                            .height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Translate,
                                            contentDescription = "Language",
                                            modifier = Modifier.size(16.dp),
                                            tint = PrimaryBlue
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isHindi) "English" else "हिन्दी",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryBlue
                                        )
                                    }

                                    if (currentProfile != null && activeRole == "CUSTOMER" && currentScreen !is Screen.Login) {
                                        val notifications by viewModel.userNotifications.collectAsState()
                                        val unreadCount = notifications.count { !it.isRead }
                                        
                                        IconButton(
                                            onClick = { showNotificationDialog = true },
                                            modifier = Modifier.testTag("bell_notifications_btn")
                                        ) {
                                            Box(contentAlignment = Alignment.TopEnd) {
                                                Icon(
                                                    imageVector = if (unreadCount > 0) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                                    contentDescription = "Notifications",
                                                    tint = if (unreadCount > 0) AccentAmber else PrimaryBlue
                                                )
                                                if (unreadCount > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Red)
                                                            .align(Alignment.TopEnd)
                                                            .offset(x = 6.dp, y = (-6).dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = unreadCount.toString(),
                                                            color = Color.White,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (currentProfile != null) {
                                        IconButton(
                                            onClick = { viewModel.logout() },
                                            modifier = Modifier.testTag("logout_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Logout,
                                                contentDescription = "Logout",
                                                tint = Color.Red
                                            )
                                        }
                                    }
                                }
                            )

                            // Quick Demo User Role Profile Selector Row (Accessible & highly interactive for testing)
                            if (currentProfile != null && currentScreen !is Screen.Login) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(vertical = 4.dp, horizontal = 12.dp)
                                        .testTag("role_switcher_panel"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isHindi) "पैनल बदलें:" else "Role Panel:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf(
                                            Triple("CUSTOMER", if (isHindi) "ग्राहक" else "User", "role_btn_customer"),
                                            Triple("OPERATOR", if (isHindi) "ऑपरेटर" else "Staff", "role_btn_operator"),
                                            Triple("ADMIN", if (isHindi) "एडमिन" else "Admin", "role_btn_admin")
                                        ).forEach { (roleCode, roleLabel, testTag) ->
                                            val isSelected = activeRole == roleCode
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) PrimaryBlue else Color.Transparent)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { viewModel.switchRoleDirectly(roleCode) }
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                                    .testTag(testTag),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = roleLabel,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    bottomBar = {
                        val currentProfile by viewModel.currentProfile.collectAsState()
                        // Display bottom navigation only if logged in
                        if (currentProfile != null && currentScreen !is Screen.Login) {
                            if (activeRole == "CUSTOMER") {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 8.dp,
                                    modifier = Modifier.testTag("customer_bottom_nav")
                                ) {
                                    NavigationBarItem(
                                        selected = currentScreen is Screen.Home || currentScreen is Screen.ServiceDetail || currentScreen is Screen.BookingForm,
                                        onClick = { viewModel.navigateTo(Screen.Home) },
                                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Services") },
                                        label = { Text(if (isHindi) "सेवा सूचियां" else "Services", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_item_directory")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen is Screen.MyBookings,
                                        onClick = { viewModel.navigateTo(Screen.MyBookings) },
                                        icon = { Icon(Icons.Default.TrackChanges, contentDescription = "Track") },
                                        label = { Text(if (isHindi) "मेरी बुकिंग" else "Track Orders", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_item_bookings")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen is Screen.SupportHelp,
                                        onClick = { viewModel.navigateTo(Screen.SupportHelp) },
                                        icon = { Icon(Icons.Default.SupportAgent, contentDescription = "Help") },
                                        label = { Text(if (isHindi) "एआई मदद (AI)" else "AI Help", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_item_help")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen is Screen.WebPortal,
                                        onClick = { viewModel.navigateTo(Screen.WebPortal) },
                                        icon = { Icon(Icons.Default.Language, contentDescription = "Web Portal") },
                                        label = { Text(if (isHindi) "वेब पोर्टल" else "Web Portal", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_item_web_portal")
                                    )
                                }
                            } else {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 8.dp,
                                    modifier = Modifier.testTag("staff_bottom_nav")
                                ) {
                                    NavigationBarItem(
                                        selected = currentScreen is Screen.OperatorDashboard || currentScreen is Screen.AdminDashboard,
                                        onClick = {
                                            if (activeRole == "OPERATOR") {
                                                viewModel.navigateTo(Screen.OperatorDashboard)
                                            } else {
                                                viewModel.navigateTo(Screen.AdminDashboard)
                                            }
                                        },
                                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                        label = { Text(if (isHindi) "डैशबोर्ड" else "Dashboard", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_item_staff_dashboard")
                                    )
                                    NavigationBarItem(
                                        selected = currentScreen is Screen.PaymentQr,
                                        onClick = { viewModel.navigateTo(Screen.PaymentQr) },
                                        icon = { Icon(Icons.Default.QrCode, contentDescription = "Payment QR") },
                                        label = { Text(if (isHindi) "पेमेंट QR" else "Payment QR", fontSize = 11.sp) },
                                        modifier = Modifier.testTag("nav_item_payment_qr")
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        val currentProfile by viewModel.currentProfile.collectAsState()
                        // Display WhatsApp button only on relevant customer screens when logged in
                        if (activeRole == "CUSTOMER" && currentProfile != null && currentScreen !is Screen.Login) {
                            WhatsAppFloatingButton(isHindi = isHindi)
                        }
                    },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        val currentProfile by viewModel.currentProfile.collectAsState()
                        if (currentProfile == null || currentScreen is Screen.Login) {
                            LoginScreen(viewModel = viewModel)
                        } else {
                            if (currentScreen is Screen.PaymentQr) {
                                com.example.ui.screens.PaymentQrScreen(isHindi = isHindi)
                            } else {
                                when (activeRole) {
                                    "CUSTOMER" -> {
                                        CustomerScreen(viewModel = viewModel)
                                    }
                                    "OPERATOR" -> {
                                        OperatorScreen(viewModel = viewModel)
                                    }
                                    "ADMIN" -> {
                                        AdminScreen(viewModel = viewModel)
                                    }
                                    else -> {
                                        CustomerScreen(viewModel = viewModel)
                                    }
                                }
                            }
                        }
                    }

                    // Dialog overlays for Active Real-time notifications and feed
                    if (showNotificationDialog) {
                         CustomerNotificationsDialog(
                             viewModel = viewModel,
                             isHindi = isHindi,
                             onDismiss = { showNotificationDialog = false }
                         )
                    }

                    val activeRealtimeAlert by viewModel.activeRealtimeAlert.collectAsState()
                    activeRealtimeAlert?.let { alert ->
                         AlertDialog(
                             onDismissRequest = { viewModel.dismissRealtimeAlert() },
                             icon = {
                                 Icon(
                                     imageVector = when (alert.newStatus) {
                                         "COMPLETED" -> Icons.Default.CheckCircle
                                         "REJECTED" -> Icons.Default.Error
                                         "IN_PROGRESS" -> Icons.Default.PlayArrow
                                         else -> Icons.Default.Info
                                     },
                                     contentDescription = "Status Update Alert",
                                     tint = when (alert.newStatus) {
                                         "COMPLETED" -> SuccessGreen
                                         "REJECTED" -> AlertRed
                                         "IN_PROGRESS" -> AccentAmber
                                         else -> PrimaryBlue
                                     },
                                     modifier = Modifier.size(40.dp)
                                 )
                             },
                             title = {
                                 Text(
                                     text = if (isHindi) "दस्तावेज़ स्थिति अपडेट!" else "Document Status Updated!",
                                     fontWeight = FontWeight.Bold,
                                     style = MaterialTheme.typography.titleMedium,
                                     textAlign = TextAlign.Center
                                 )
                             },
                             text = {
                                 Column(
                                     modifier = Modifier.fillMaxWidth(),
                                     horizontalAlignment = Alignment.CenterHorizontally
                                 ) {
                                     Text(
                                         text = if (isHindi) alert.serviceNameHindi else alert.serviceNameEnglish,
                                         fontWeight = FontWeight.Bold,
                                         fontSize = 15.sp,
                                         textAlign = TextAlign.Center,
                                         color = PrimaryBlue
                                     )
                                     Spacer(modifier = Modifier.height(10.dp))
                                     Row(
                                         verticalAlignment = Alignment.CenterVertically,
                                         horizontalArrangement = Arrangement.Center,
                                         modifier = Modifier.fillMaxWidth()
                                     ) {
                                         Text(
                                             text = getStatusLabel(alert.oldStatus, isHindi),
                                             fontSize = 12.sp,
                                             fontWeight = FontWeight.Medium,
                                             color = MaterialTheme.colorScheme.onSurfaceVariant
                                         )
                                         Icon(
                                             imageVector = Icons.Default.ArrowForward,
                                             contentDescription = "to",
                                             tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                             modifier = Modifier.padding(horizontal = 6.dp).size(14.dp)
                                         )
                                         Text(
                                             text = getStatusLabel(alert.newStatus, isHindi),
                                             fontSize = 13.sp,
                                             fontWeight = FontWeight.Bold,
                                             color = when (alert.newStatus) {
                                                 "COMPLETED" -> SuccessGreen
                                                 "REJECTED" -> AlertRed
                                                 "IN_PROGRESS" -> AccentAmber
                                                 else -> PrimaryBlue
                                             }
                                         )
                                     }
                                     if (alert.remark.isNotEmpty()) {
                                         Spacer(modifier = Modifier.height(12.dp))
                                         Card(
                                             colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                             shape = RoundedCornerShape(8.dp),
                                             modifier = Modifier.fillMaxWidth()
                                         ) {
                                             Column(modifier = Modifier.padding(10.dp)) {
                                                 Text(
                                                     text = if (isHindi) "ऑपरेटर टिप्पणी:" else "Operator Remark:",
                                                     fontWeight = FontWeight.Bold,
                                                     fontSize = 10.sp,
                                                     color = MaterialTheme.colorScheme.onSurfaceVariant
                                                 )
                                                 Spacer(modifier = Modifier.height(2.dp))
                                                 Text(
                                                     text = alert.remark,
                                                     fontSize = 12.sp,
                                                     color = MaterialTheme.colorScheme.onSurface
                                                 )
                                             }
                                         }
                                     }
                                 }
                             },
                             confirmButton = {
                                 Button(
                                     onClick = {
                                         viewModel.markNotificationAsRead(alert.id)
                                         viewModel.dismissRealtimeAlert()
                                     },
                                     colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                 ) {
                                     Text(if (isHindi) "ठीक है" else "Understood", fontWeight = FontWeight.Bold)
                                 }
                             },
                             shape = RoundedCornerShape(16.dp),
                             modifier = Modifier.testTag("realtime_alert_dialog")
                         )
                     }
                 }
             }
         }
     }
}

@Composable
fun CustomerNotificationsDialog(
    viewModel: EMitraViewModel,
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    val notifications by viewModel.userNotifications.collectAsState()
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Notifications",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHindi) "अपडेट सूचनाएं" else "Status Updates",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                if (notifications.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            viewModel.clearAllNotifications()
                            android.widget.Toast.makeText(context, if (isHindi) "सभी सूचनाएं हटा दी गईं!" else "Cleared all notifications!", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(
                            text = if (isHindi) "साफ़ करें" else "Clear All",
                            color = AlertRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
            ) {
                if (notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = "No notifications",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isHindi) "कोई नई सूचना नहीं" else "No updates yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isHindi) "ऑपरेटर द्वारा दस्तावेज़ अपडेट करने पर यहाँ सूचना दिखेगी।" else "When operators update your requests, alerts will appear here.",
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${notifications.count { !it.isRead }} " + (if (isHindi) "अपठित" else "Unread"),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(
                            onClick = {
                                viewModel.markAllNotificationsAsRead()
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = if (isHindi) "सभी को पढ़ा चिह्नित करें" else "Mark all read",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                        }
                    }
                    Divider()
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    androidx.compose.foundation.lazy.LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(notifications.size) { index ->
                            val notification = notifications[index]
                            NotificationRowItem(
                                item = notification,
                                isHindi = isHindi,
                                onClick = {
                                    viewModel.markNotificationAsRead(notification.id)
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(if (isHindi) "बंद करें" else "Close", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.testTag("notifications_dialog")
    )
}

@Composable
fun NotificationRowItem(
    item: UserNotification,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    val containerBg = if (item.isRead) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
    } else {
        PrimaryBlue.copy(alpha = 0.08f)
    }
    
    val statusColor = when (item.newStatus) {
        "COMPLETED" -> SuccessGreen
        "REJECTED" -> AlertRed
        "IN_PROGRESS" -> AccentAmber
        else -> PrimaryBlue
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (item.isRead) 1.dp else 1.5.dp,
                color = if (item.isRead) Color.Transparent else PrimaryBlue.copy(alpha = 0.3f),
                shape = RoundedCornerShape(10.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = when (item.newStatus) {
                    "COMPLETED" -> Icons.Default.CheckCircle
                    "REJECTED" -> Icons.Default.Error
                    "IN_PROGRESS" -> Icons.Default.PlayArrow
                    else -> Icons.Default.Info
                },
                contentDescription = "Status Icon",
                tint = statusColor,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) item.serviceNameHindi else item.serviceNameEnglish,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = getStatusLabel(item.oldStatus, isHindi),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "to",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp).size(10.dp)
                    )
                    Text(
                        text = getStatusLabel(item.newStatus, isHindi),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
                
                if (item.remark.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${if (isHindi) "टिप्पणी: " else "Notes: "}${item.remark}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatNotificationTime(item.timestamp, isHindi),
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

fun formatNotificationTime(timestamp: Long, isHindi: Boolean): String {
    val diff = System.currentTimeMillis() - timestamp
    return if (diff < 60000) {
        if (isHindi) "अभी-अभी" else "Just now"
    } else if (diff < 3600000) {
        val minutes = diff / 60000
        if (isHindi) "$minutes मिनट पहले" else "$minutes min ago"
    } else {
        val hours = diff / 3600000
        if (isHindi) "$hours घंटे पहले" else "$hours hrs ago"
    }
}

fun getStatusLabel(status: String, isHindi: Boolean): String {
    return when (status) {
        "PENDING" -> if (isHindi) "लंबित" else "Pending"
        "ASSIGNED" -> if (isHindi) "ऑपरेटर स्वीकृत" else "Operator Assigned"
        "IN_PROGRESS" -> if (isHindi) "प्रक्रियाधीन" else "In Progress"
        "COMPLETED" -> if (isHindi) "पूर्ण" else "Completed"
        "REJECTED" -> if (isHindi) "खामी/अस्वीकृत" else "Correction Needed"
        else -> status
    }
}
