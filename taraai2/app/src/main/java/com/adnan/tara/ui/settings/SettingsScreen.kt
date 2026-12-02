package com.adnan.tara.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*

@Composable
fun SettingsScreen(
    repository: MarketingRepository
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("tara_settings_prefs", android.content.Context.MODE_PRIVATE) }

    var academyName by remember { mutableStateOf(prefs.getString("academy_name", "TARA MARKETING STUDIO") ?: "TARA MARKETING STUDIO") }
    var websiteUrl by remember { mutableStateOf(prefs.getString("website_url", "https://vidyothiniedutech.com/student") ?: "") }
    var phoneContact by remember { mutableStateOf(prefs.getString("phone_contact", "+91 98765 43210") ?: "") }
    var showSavedMessage by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Studio Settings", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Manage institute branding, default poster details & studio preferences", color = TextSecondary, fontSize = 13.sp)
        }

        // Branding Profile
        item {
            NeumorphicCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Academy & Institute Profile", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = academyName,
                        onValueChange = { academyName = it },
                        label = { Text("Academy / Business Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )

                    OutlinedTextField(
                        value = websiteUrl,
                        onValueChange = { websiteUrl = it },
                        label = { Text("Default Website URL") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )

                    OutlinedTextField(
                        value = phoneContact,
                        onValueChange = { phoneContact = it },
                        label = { Text("Contact Phone / WhatsApp") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    GradientButton(
                        text = "SAVE PROFILE SETTINGS",
                        onClick = {
                            prefs.edit()
                                .putString("academy_name", academyName)
                                .putString("website_url", websiteUrl)
                                .putString("phone_contact", phoneContact)
                                .apply()
                            showSavedMessage = true
                        }
                    )

                    if (showSavedMessage) {
                        Text(text = "Settings saved successfully!", color = AccentEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Engine Information
        item {
            NeumorphicCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Engine & Build Specifications", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Application Name: Tara – AI Marketing Studio", color = TextSecondary, fontSize = 13.sp)
                    Text(text = "Package: com.adnan.tara", color = TextSecondary, fontSize = 13.sp)
                    Text(text = "Poster Engine Resolution: 1080 × 1350 (4:5 High-Res Canvas)", color = TextSecondary, fontSize = 13.sp)
                    Text(text = "Scraper Engine: Jsoup Multi-Strategy Extractor", color = TextSecondary, fontSize = 13.sp)
                    Text(text = "Automation: Persistent Android WorkManager", color = TextSecondary, fontSize = 13.sp)
                    Text(text = "Architecture: Clean MVVM + Room Local Storage", color = TextSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}
