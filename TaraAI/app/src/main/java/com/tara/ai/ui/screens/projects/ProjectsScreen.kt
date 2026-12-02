package com.tara.ai.ui.screens.projects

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tara.ai.data.model.JobStatus
import com.tara.ai.ui.components.NeumorphicCard
import com.tara.ai.ui.components.NeumorphicChip
import com.tara.ai.ui.components.NeumorphicTextField
import com.tara.ai.viewmodel.TaraViewModel

@Composable
fun ProjectsScreen(
    viewModel: TaraViewModel,
    onProjectClick: (String) -> Unit
) {
    val projects = viewModel.projects
    val searchQuery = viewModel.projectSearchQuery
    val filterStatus = viewModel.projectFilterStatus

    val filterOptions = listOf("All", "Running", "Completed", "Failed")

    val filteredProjects = projects.filter { job ->
        val matchesSearch = job.courseTitle.contains(searchQuery, ignoreCase = true) || job.url.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (filterStatus) {
            "Running" -> job.status == JobStatus.RUNNING
            "Completed" -> job.status == JobStatus.COMPLETED
            "Failed" -> job.status == JobStatus.FAILED
            else -> true
        }
        matchesSearch && matchesFilter
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        item {
            Column {
                Text(
                    text = "Campaign Projects",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Manage and track all generated marketing jobs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // Search Bar
        item {
            NeumorphicTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateProjectSearch(it) },
                placeholder = "Search projects or website URL",
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            )
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { filter ->
                    NeumorphicChip(
                        text = filter,
                        selected = filterStatus == filter,
                        onClick = { viewModel.updateProjectFilter(filter) }
                    )
                }
            }
        }

        // Projects List
        if (filteredProjects.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching projects found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            items(filteredProjects) { job ->
                NeumorphicCard(
                    onClick = { onProjectClick(job.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = job.courseTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = job.url,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Platforms: ${job.platforms.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "Date: ${job.createdAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when (job.status) {
                                JobStatus.COMPLETED -> Color(0xFF2E7D32).copy(alpha = 0.15f)
                                JobStatus.RUNNING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                JobStatus.FAILED -> Color(0xFFD32F2F).copy(alpha = 0.15f)
                            }
                        ) {
                            Text(
                                text = job.status.name,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (job.status) {
                                    JobStatus.COMPLETED -> Color(0xFF2E7D32)
                                    JobStatus.RUNNING -> MaterialTheme.colorScheme.primary
                                    JobStatus.FAILED -> Color(0xFFD32F2F)
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
