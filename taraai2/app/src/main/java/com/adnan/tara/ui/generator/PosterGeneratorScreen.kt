package com.adnan.tara.ui.generator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.adnan.tara.data.entities.CourseEntity
import com.adnan.tara.data.entities.PosterEntity
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.domain.models.PlatformType
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosterGeneratorScreen(
    repository: MarketingRepository,
    preselectedCourseId: Long? = null,
    onEditPoster: (Long) -> Unit
) {
    val courses by repository.allCourses.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var selectedPlatforms by remember {
        mutableStateOf(setOf(PlatformType.INSTAGRAM_FEED, PlatformType.WHATSAPP_STATUS))
    }
    var isGenerating by remember { mutableStateOf(false) }
    var generatedPosters by remember { mutableStateOf<List<PosterEntity>>(emptyList()) }

    LaunchedEffect(courses, preselectedCourseId) {
        if (courses.isNotEmpty()) {
            if (preselectedCourseId != null) {
                selectedCourse = courses.firstOrNull { it.id == preselectedCourseId } ?: courses.first()
            } else if (selectedCourse == null) {
                selectedCourse = courses.first()
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Poster Generator Engine", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Generate 4 distinct high-resolution ad posters locally", color = TextSecondary, fontSize = 13.sp)
        }

        // Step 1: Select Course
        item {
            NeumorphicCard {
                Column {
                    Text(text = "1. Select Target Course", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (courses.isEmpty()) {
                        Text(text = "No courses available. Scan a website first in Scanner tab.", color = TextMuted, fontSize = 13.sp)
                    } else {
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCourse?.title ?: "Select Course...",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedContainerColor = SurfaceDark,
                                    unfocusedContainerColor = SurfaceDark
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                courses.forEach { course ->
                                    DropdownMenuItem(
                                        text = { Text(course.title) },
                                        onClick = {
                                            selectedCourse = course
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Select Social Platforms & Aspect Ratios
        item {
            NeumorphicCard {
                Column {
                    Text(text = "2. Target Platforms & Aspect Ratios", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    val platforms = listOf(
                        PlatformType.INSTAGRAM_FEED,
                        PlatformType.INSTAGRAM_SQUARE,
                        PlatformType.INSTAGRAM_STORY,
                        PlatformType.WHATSAPP_STATUS,
                        PlatformType.LINKEDIN_FEED,
                        PlatformType.YOUTUBE_THUMBNAIL
                    )

                    platforms.forEach { platform ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedPlatforms.contains(platform),
                                onCheckedChange = { checked ->
                                    selectedPlatforms = if (checked) selectedPlatforms + platform else selectedPlatforms - platform
                                },
                                colors = CheckboxDefaults.colors(checkedColor = ElectricBlue)
                            )
                            Text(text = platform.displayName, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Step 3: Generate Button
        item {
            GradientButton(
                text = if (isGenerating) "CREATING 4 DESIGNS..." else "GENERATE 4 AD POSTERS",
                isLoading = isGenerating,
                enabled = selectedCourse != null,
                onClick = {
                    val course = selectedCourse ?: return@GradientButton
                    isGenerating = true
                    scope.launch {
                        val result = repository.generatePostersForCourse(
                            course = course,
                            platforms = selectedPlatforms.toList()
                        )
                        generatedPosters = result
                        isGenerating = false
                    }
                }
            )
        }

        // Step 4: Preview Generated 4 Posters
        if (generatedPosters.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Generated Posters (${generatedPosters.size})", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            items(generatedPosters) { poster ->
                PosterPreviewCard(
                    poster = poster,
                    onEdit = { onEditPoster(poster.id) },
                    onShare = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "image/png"
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "com.adnan.tara.fileprovider",
                                java.io.File(poster.imagePath)
                            )
                            putExtra(android.content.Intent.EXTRA_STREAM, uri)
                            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(android.content.Intent.createChooser(intent, "Share Poster"))
                    }
                )
            }
        }
    }
}

@Composable
fun PosterPreviewCard(
    poster: PosterEntity,
    onEdit: () -> Unit,
    onShare: () -> Unit
) {
    NeumorphicCard {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                AsyncImage(
                    model = poster.imagePath,
                    contentDescription = poster.courseTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = poster.designStyle.replace("_", " "), color = ElectricBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = poster.platform, color = TextSecondary, fontSize = 12.sp)
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ElectricBlue)
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = AccentEmerald)
                    }
                }
            }
        }
    }
}
