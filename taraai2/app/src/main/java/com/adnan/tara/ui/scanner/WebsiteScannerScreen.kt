package com.adnan.tara.ui.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.scanner.ExtractedCourse
import com.adnan.tara.scanner.ScanProgress
import com.adnan.tara.ui.components.BadgeTag
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun WebsiteScannerScreen(
    repository: MarketingRepository,
    onNavigateToCourses: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("https://vidyothiniedutech.com/student") }
    var scanProgress by remember { mutableStateOf<ScanProgress?>(null) }
    var isScanning by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Website Scanner", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Discover courses, prices & syllabus details live from public websites", color = TextSecondary, fontSize = 13.sp)
        }

        item {
            NeumorphicCard {
                Column {
                    Text(text = "Enter Website URL", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://example.com/courses", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Language, contentDescription = null, tint = ElectricBlue) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = SurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    GradientButton(
                        text = if (isScanning) "SCANNING WEBSITE..." else "FETCH COURSES",
                        isLoading = isScanning,
                        onClick = {
                            if (urlInput.isNotBlank()) {
                                isScanning = true
                                scope.launch {
                                    repository.scanWebsiteAndSave(urlInput).collect { progress ->
                                        scanProgress = progress
                                        if (progress.isFinished) {
                                            isScanning = false
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }

        // Live Scanning Progress Box
        scanProgress?.let { progress ->
            item {
                NeumorphicCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (progress.isFinished) {
                                Icon(
                                    imageVector = if (progress.isJsRequiredError || progress.errorMessage != null) Icons.Default.Error else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (progress.isJsRequiredError || progress.errorMessage != null) Color.Red else AccentEmerald,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                CircularProgressIndicator(color = ElectricBlue, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = progress.status,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Pages Discovered: ${progress.pagesDiscovered}", color = TextSecondary, fontSize = 12.sp)
                            Text(text = "Courses Extracted: ${progress.coursesExtracted}", color = ElectricBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Failed: ${progress.failedPages}", color = TextMuted, fontSize = 12.sp)
                        }

                        if (progress.isJsRequiredError) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Red.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = progress.errorMessage ?: "Website relies on JavaScript rendering. Content could not be statically parsed.",
                                    color = Color.Red,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            if (progress.courses.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Extracted Courses (${progress.courses.size})", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onNavigateToCourses) {
                            Text("View in Library ->", color = ElectricBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(progress.courses) { course ->
                    ExtractedCourseCard(course = course)
                }
            }
        }
    }
}

@Composable
fun ExtractedCourseCard(course: ExtractedCourse) {
    NeumorphicCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = course.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BadgeTag(text = course.category.displayName, backgroundColor = ElectricViolet.copy(alpha = 0.2f), textColor = ElectricViolet)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = course.description,
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (course.price.isNotBlank()) {
                    Text(text = "Price: ${course.price}", color = AccentEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (course.duration.isNotBlank()) {
                    Text(text = "Duration: ${course.duration}", color = ElectricBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
