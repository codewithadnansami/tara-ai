package com.adnan.tara.ui.autopilot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.automation.AutomationScheduler
import com.adnan.tara.data.entities.AutomationLogEntity
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.domain.models.AutoPilotMode
import com.adnan.tara.ui.components.BadgeTag
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AutoPilotScreen(
    repository: MarketingRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val logs by repository.allLogs.collectAsState(initial = emptyList())

    val prefs = remember { context.getSharedPreferences("tara_autopilot_prefs", android.content.Context.MODE_PRIVATE) }
    var isEnabled by remember { mutableStateOf(prefs.getBoolean("is_enabled", false)) }
    var targetWebsiteUrl by remember { mutableStateOf(prefs.getString("website_url", "https://vidyothiniedutech.com/student") ?: "") }
    var selectedMode by remember { mutableStateOf(prefs.getString("mode", "NEW_COURSE_MODE") ?: "NEW_COURSE_MODE") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Daily Auto-Pilot Automation", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Automatic background web monitoring & scheduled poster generation", color = TextSecondary, fontSize = 13.sp)
        }

        // Configuration Card
        item {
            NeumorphicCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Enable Auto-Pilot", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Run persistent background jobs via WorkManager", color = TextSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { checked ->
                                isEnabled = checked
                                if (checked) {
                                    AutomationScheduler.scheduleDailyAutomation(context, targetWebsiteUrl, selectedMode)
                                } else {
                                    AutomationScheduler.cancelAutomation(context)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricBlue)
                        )
                    }

                    HorizontalDivider(color = SurfaceBorder)

                    Text(text = "Target Website URL", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = targetWebsiteUrl,
                        onValueChange = { targetWebsiteUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                    )

                    Text(text = "Auto-Pilot Mode", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    AutoPilotMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedMode == mode.name,
                                onClick = { selectedMode = mode.name },
                                colors = RadioButtonDefaults.colors(selectedColor = ElectricBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = mode.displayName, color = TextPrimary, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    GradientButton(
                        text = "SAVE CONFIGURATION",
                        onClick = {
                            if (isEnabled) {
                                AutomationScheduler.scheduleDailyAutomation(context, targetWebsiteUrl, selectedMode)
                            } else {
                                AutomationScheduler.cancelAutomation(context)
                            }
                        }
                    )
                }
            }
        }

        // WorkManager Notice
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElectricBlue.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "WorkManager background execution is persistent and respects battery optimization. Exact timing is approximate.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Execution History Logs
        item {
            Text(text = "Automation History Logs (${logs.size})", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        if (logs.isEmpty()) {
            item {
                NeumorphicCard {
                    Text(text = "No automation logs recorded yet.", color = TextMuted, fontSize = 13.sp)
                }
            }
        } else {
            items(logs) { log ->
                LogItemCard(log = log)
            }
        }
    }
}

@Composable
fun LogItemCard(log: AutomationLogEntity) {
    val dateStr = remember(log.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    NeumorphicCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = dateStr, color = TextSecondary, fontSize = 12.sp)
                BadgeTag(
                    text = log.status,
                    backgroundColor = if (log.status == "SUCCESS") AccentEmerald.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f),
                    textColor = if (log.status == "SUCCESS") AccentEmerald else Color.Red
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = log.message, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Found: ${log.coursesFound} | New: ${log.newCoursesFound} | Posters: ${log.postersGenerated}", color = TextMuted, fontSize = 11.sp)
        }
    }
}
