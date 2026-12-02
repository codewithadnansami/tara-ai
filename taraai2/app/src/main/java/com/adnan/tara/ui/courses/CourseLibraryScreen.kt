package com.adnan.tara.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.data.entities.CourseEntity
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.ui.components.BadgeTag
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NewBadge
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CourseLibraryScreen(
    repository: MarketingRepository,
    onGeneratePosters: (Long) -> Unit
) {
    val courses by repository.allCourses.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedCourseIds by remember { mutableStateOf(setOf<Long>()) }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    val scope = rememberCoroutineScope()

    val filteredCourses = courses.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Course Library", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Extracted course database (${courses.size} total)", color = TextSecondary, fontSize = 13.sp)
                    }

                    if (courses.isNotEmpty()) {
                        TextButton(onClick = {
                            if (selectedCourseIds.size == filteredCourses.size) {
                                selectedCourseIds = emptySet()
                            } else {
                                selectedCourseIds = filteredCourses.map { it.id }.toSet()
                            }
                        }) {
                            Text(
                                if (selectedCourseIds.size == filteredCourses.size) "Deselect All" else "Select All",
                                color = ElectricBlue
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search courses by title, topic, category...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricBlue) },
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
            }

            if (filteredCourses.isEmpty()) {
                item {
                    NeumorphicCard {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        ) {
                            Text(text = "No courses found in library.", color = TextSecondary, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(filteredCourses) { course ->
                    CourseCard(
                        course = course,
                        isSelected = selectedCourseIds.contains(course.id),
                        onToggleSelect = {
                            selectedCourseIds = if (selectedCourseIds.contains(course.id)) {
                                selectedCourseIds - course.id
                            } else {
                                selectedCourseIds + course.id
                            }
                            if (course.isNew) {
                                scope.launch { repository.markCourseAsSeen(course.id) }
                            }
                        },
                        onEdit = { editingCourse = course }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // Floating Bottom Action Bar when course is selected
        if (selectedCourseIds.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(SurfaceDark.copy(alpha = 0.95f))
                    .padding(16.dp)
            ) {
                GradientButton(
                    text = "GENERATE POSTERS (${selectedCourseIds.size} SELECTED)",
                    onClick = {
                        val firstSelected = selectedCourseIds.firstOrNull()
                        if (firstSelected != null) {
                            onGeneratePosters(firstSelected)
                        }
                    }
                )
            }
        }
    }

    // Course Edit Dialog
    editingCourse?.let { course ->
        EditCourseDialog(
            course = course,
            onDismiss = { editingCourse = null },
            onSave = { updated ->
                editingCourse = null
            }
        )
    }
}

@Composable
fun CourseCard(
    course: CourseEntity,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onEdit: () -> Unit
) {
    NeumorphicCard(
        onClick = onToggleSelect,
        borderColor = if (isSelected) ElectricBlue else SurfaceBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleSelect() },
                colors = CheckboxDefaults.colors(
                    checkedColor = ElectricBlue,
                    uncheckedColor = TextMuted
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = course.title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (course.isNew) {
                            NewBadge()
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                BadgeTag(text = course.category, backgroundColor = ElectricViolet.copy(alpha = 0.2f), textColor = ElectricViolet)

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = course.shortDescription.ifBlank { course.description }, color = TextSecondary, fontSize = 12.sp, maxLines = 2)

                Spacer(modifier = Modifier.height(8.dp))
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
}

@Composable
fun EditCourseDialog(
    course: CourseEntity,
    onDismiss: () -> Unit,
    onSave: (CourseEntity) -> Unit
) {
    var title by remember { mutableStateOf(course.title) }
    var description by remember { mutableStateOf(course.description) }
    var price by remember { mutableStateOf(course.price) }
    var duration by remember { mutableStateOf(course.duration) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Edit Course Information", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (e.g. ₹4,999 or Free)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (e.g. 6 Weeks)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(course.copy(title = title, description = description, price = price, duration = duration)) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
