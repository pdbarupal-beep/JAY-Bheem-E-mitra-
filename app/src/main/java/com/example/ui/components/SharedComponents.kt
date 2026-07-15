package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryOrange

object IntentUtils {
    fun openWhatsApp(context: Context, number: String = "+917231005148", msg: String = "Hello, I need assistance from Jay Bheem E-Mitra.") {
        try {
            val cleanNumber = number.replace("+", "").replace(" ", "")
            val url = "https://api.whatsapp.com/send?phone=$cleanNumber&text=${Uri.encode(msg)}"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "WhatsApp not installed. Direct call triggered.", Toast.LENGTH_SHORT).show()
            dialNumber(context, number)
        }
    }

    fun dialNumber(context: Context, number: String = "+917231005148") {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$number")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open dialer.", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, email: String = "Pdbarupal@gmail.com", subject: String = "E-Mitra Doorstep Service Inquiry") {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, subject)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No email client found.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openMap(context: Context, address: String = "Udrasar, Sri Dungargarh, Bikaner, Rajasthan 331801") {
        try {
            val gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(address))
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            context.startActivity(mapIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Opening browser maps.", Toast.LENGTH_SHORT).show()
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(address)))
            context.startActivity(webIntent)
        }
    }

    fun openExternalLink(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open portal link.", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun BusinessBrandingCard(isHindi: Boolean) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("branding_card")
            .padding(12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            // Emblem Badge & Title (Logo in front of name)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Handcrafted Jay Bheem E-Mitra Premium Royal Logo Asset in front of name
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Jay Bheem E-Mitra Logo",
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "जय भीम ई-मित्र उदरासर" else "JAY BHEEM E-MITRA UDRASAR",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                            fontSize = 20.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isHindi) "सभी सरकारी और डिजिटल सेवाएँ आपके द्वार" else "Your Doorstep Digital Services Partner",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Address Row
            ContactInfoRow(
                icon = Icons.Default.LocationOn,
                text = if (isHindi) "उदरासर, श्री डूंगरगढ़, बीकानेर, राजस्थान (331801)" else "Udrasar, Sri Dungargarh, Bikaner, Raj. (331801)",
                onClick = { IntentUtils.openMap(context) }
            )

            // Mobile Row
            ContactInfoRow(
                icon = Icons.Default.Call,
                text = "+91 7231005148",
                onClick = { IntentUtils.dialNumber(context) }
            )

            // Email Row
            ContactInfoRow(
                icon = Icons.Default.Email,
                text = "Pdbarupal@gmail.com",
                onClick = { IntentUtils.sendEmail(context) }
            )
        }
    }
}

@Composable
private fun ContactInfoRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            ),
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = "Open",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun WhatsAppFloatingButton(isHindi: Boolean) {
    val context = LocalContext.current
    val text = if (isHindi) "मदद चाहिए? व्हाट्सएप करें" else "Need Help? WhatsApp"
    
    FloatingActionButton(
        onClick = {
            IntentUtils.openWhatsApp(
                context = context,
                number = "+917231005148",
                msg = if (isHindi) "नमस्ते, मुझे जय भीम ई-मित्र की सेवाओं के बारे में सहायता चाहिए।" else "Hello, I need some help regarding Jay Bheem e-Mitra services."
            )
        },
        containerColor = Color(0xFF25D366), // Official WhatsApp Green
        contentColor = Color.White,
        modifier = Modifier
            .testTag("whatsapp_fab")
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.SupportAgent,
                contentDescription = "WhatsApp",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            )
        }
    }
}

@Composable
fun LanguageSwitcherCard(
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi = currentLanguage == "HINDI"
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("language_switcher_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Language Selector",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isHindi) "भाषा चयन" else "Language Preference",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "ऐप का अनुवाद बदलें" else "Choose app interface language",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Active Language Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SecondaryOrange.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isHindi) "हिन्दी सक्रिय" else "English Active",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryOrange
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Segmented interactive control container
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Hindi Option Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isHindi) PrimaryBlue else Color.Transparent)
                        .clickable { onLanguageChange("HINDI") }
                        .testTag("lang_select_hindi"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "अ",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (isHindi) Color.White else PrimaryBlue,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = "हिन्दी",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isHindi) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // English Option Box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isHindi) PrimaryBlue else Color.Transparent)
                        .clickable { onLanguageChange("ENGLISH") }
                        .testTag("lang_select_english"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "A",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (!isHindi) Color.White else PrimaryBlue,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = "English",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (!isHindi) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
