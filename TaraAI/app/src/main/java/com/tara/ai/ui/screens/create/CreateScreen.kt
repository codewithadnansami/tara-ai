package com.tara.ai.ui.screens.create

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tara.ai.ui.components.NeumorphicButton
import com.tara.ai.ui.components.NeumorphicCard
import com.tara.ai.ui.components.NeumorphicChip
import com.tara.ai.ui.components.NeumorphicTextField
import com.tara.ai.viewmodel.TaraViewModel

@Composable
fun CreateScreen(
    viewModel: TaraViewModel,
    onJobStarted: (String) -> Unit
) {
    val campaignUrl = viewModel.campaignUrl
    val isScanning = viewModel.isScanningWebsite
    val scanError = viewModel.scanError
    val discoveredCourses = viewModel.discoveredCourses
    val selectedPlatforms = viewModel.selectedPlatforms
    val selectedConcepts = viewModel.selectedConcepts
    val isGenerating = viewModel.isGenerating
    val generationError = viewModel.generationError

    val platformsList = listOf(
        "Instagram Feed",
        "Instagram Story",
        "WhatsApp Status",
        "LinkedIn",
        "YouTube Banner"
    )

    val conceptsList = listOf(
        "Problem-focused",
        "Benefits-focused",
        "Skills-focused",
        "Enrollment-focused"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Title Header
        item {
            Column {
                Text(
                    text = "Create New Campaign",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Scan website content and generate high-converting ads",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // Website Source Section
        item {
            NeumorphicCard {
                Text(
                    text = "Website Source",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                NeumorphicTextField(
                    value = campaignUrl,
                    onValueChange = { viewModel.updateCampaignUrl(it) },
                    placeholder = "Enter website or course page URL",
                    leadingIcon = {
                        Icon(Icons.Default.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    NeumorphicButton(
                        onClick = { viewModel.scanWebsite() },
                        enabled = !isScanning && campaignUrl.isNotBlank()
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scanning...")
                        } else {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Website")
                        }
                    }
                }
                if (scanError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = scanError, color = Color(0xFFD32F2F), fontSize = 12.sp)
                }
            }
        }

        // Discovered Courses Section (Loading, Success, Empty states)
        item {
            NeumorphicCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Discovered Courses (${discoveredCourses.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isScanning) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Scanning website for courses...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    } else if (discoveredCourses.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No courses discovered yet. Enter a website URL above and tap 'Scan Website'.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        if (discoveredCourses.isNotEmpty()) {
            items(discoveredCourses) { course ->
                NeumorphicCard(
                    onClick = { viewModel.toggleCourseSelection(course.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = course.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = course.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = course.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Checkbox(
                            checked = course.selected,
                            onCheckedChange = { viewModel.toggleCourseSelection(course.id) },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }

        // Platform Selection Section
        item {
            NeumorphicCard {
                Text(
                    text = "Target Platforms",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select one or more marketing formats",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Wrap chips in rows or flow
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    platformsList.chunked(2).forEach { rowPlatforms ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPlatforms.forEach { platform ->
                                val selected = selectedPlatforms.contains(platform)
                                NeumorphicChip(
                                    text = platform,
                                    selected = selected,
                                    onClick = { viewModel.togglePlatform(platform) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowPlatforms.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Creative Concepts Section
        item {
            NeumorphicCard {
                Text(
                    text = "Campaign Concepts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose psychological ad angles",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    conceptsList.chunked(2).forEach { rowConcepts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowConcepts.forEach { concept ->
                                val selected = selectedConcepts.contains(concept)
                                NeumorphicChip(
                                    text = concept,
                                    selected = selected,
                                    onClick = { viewModel.toggleConcept(concept) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowConcepts.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Generate Action Button
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (generationError != null) {
                    Text(text = generationError, color = Color(0xFFD32F2F), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                NeumorphicButton(
                    onClick = {
                        viewModel.startGeneration { jobId ->
                            onJobStarted(jobId)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isGenerating && selectedPlatforms.isNotEmpty() && selectedConcepts.isNotEmpty()
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Starting AI Generation...", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Advertisements", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
