package com.tara.ai.ui.screens.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tara.ai.data.model.JobStatus
import com.tara.ai.data.model.StageStatus
import com.tara.ai.ui.components.NeumorphicButton
import com.tara.ai.ui.components.NeumorphicCard
import com.tara.ai.ui.components.NeumorphicIconButton
import com.tara.ai.ui.components.NeumorphicProgressIndicator
import com.tara.ai.viewmodel.TaraViewModel
import kotlinx.coroutines.delay

@Composable
fun ProgressScreen(
    viewModel: TaraViewModel,
    jobId: String,
    onViewResults: (String) -> Unit,
    onBack: () -> Unit
) {
    val activeJob = viewModel.activeJob

    // Periodically poll job status if running
    LaunchedEffect(jobId) {
        viewModel.loadJobStatus(jobId)
        while (activeJob?.status == JobStatus.RUNNING) {
            delay(2000)
            viewModel.loadJobStatus(jobId)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicIconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Generation Progress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeJob?.courseTitle ?: "AI Marketing Campaign",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Progress Overview Card
        item {
            NeumorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Campaign Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (activeJob?.status) {
                            JobStatus.COMPLETED -> Color(0xFF2E7D32).copy(alpha = 0.15f)
                            JobStatus.RUNNING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            JobStatus.FAILED -> Color(0xFFD32F2F).copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        }
                    ) {
                        Text(
                            text = activeJob?.status?.name ?: "RUNNING",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (activeJob?.status) {
                                JobStatus.COMPLETED -> Color(0xFF2E7D32)
                                JobStatus.RUNNING -> MaterialTheme.colorScheme.primary
                                JobStatus.FAILED -> Color(0xFFD32F2F)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                NeumorphicProgressIndicator(progress = activeJob?.progress ?: 0.3f)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Real-time AI Pipeline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "${((activeJob?.progress ?: 0.3f) * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Stages Header
        item {
            Text(
                text = "Pipeline Stages",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // Stages List
        val stages = activeJob?.stages ?: emptyList()
        items(stages) { stage ->
            NeumorphicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Status Icon Box
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when (stage.status) {
                                    StageStatus.COMPLETED -> Color(0xFF2E7D32).copy(alpha = 0.15f)
                                    StageStatus.RUNNING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    StageStatus.FAILED -> Color(0xFFD32F2F).copy(alpha = 0.15f)
                                    StageStatus.PENDING -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when (stage.status) {
                            StageStatus.COMPLETED -> Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                            StageStatus.RUNNING -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                            StageStatus.FAILED -> Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                            StageStatus.PENDING -> Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${stage.id}. ${stage.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stage.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // Action Button at Bottom
        if (activeJob?.status == JobStatus.COMPLETED) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                NeumorphicButton(
                    onClick = { onViewResults(jobId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View Finished Creatives", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        } else if (activeJob?.status == JobStatus.FAILED) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                NeumorphicButton(
                    onClick = { viewModel.loadJobStatus(jobId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retry Generation", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
