package com.adnan.tara.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.adnan.tara.data.entities.PosterEntity
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun PosterGalleryScreen(
    repository: MarketingRepository,
    onEditPoster: (Long) -> Unit
) {
    val posters by repository.allPosters.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedFilter by remember { mutableStateOf("ALL") }
    var previewPoster by remember { mutableStateOf<PosterEntity?>(null) }

    val filters = listOf("ALL", "INSTAGRAM", "WHATSAPP", "LINKEDIN", "FACEBOOK", "YOUTUBE")

    val filteredPosters = posters.filter {
        if (selectedFilter == "ALL") true else it.platform.contains(selectedFilter, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(text = "Generated Posters Gallery", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Manage, preview, share and export your ad creations", color = TextSecondary, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (filteredPosters.isEmpty()) {
                NeumorphicCard(modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(text = "No posters available in this view.", color = TextSecondary, fontSize = 14.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredPosters) { poster ->
                        GalleryItemCard(
                            poster = poster,
                            onClick = { previewPoster = poster },
                            onEdit = { onEditPoster(poster.id) },
                            onDelete = {
                                scope.launch { repository.deletePoster(poster) }
                            }
                        )
                    }
                }
            }
        }

        // Full Preview Dialog
        previewPoster?.let { poster ->
            AlertDialog(
                onDismissRequest = { previewPoster = null },
                containerColor = SurfaceDark,
                title = { Text(poster.courseTitle, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Box(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                        AsyncImage(
                            model = poster.imagePath,
                            contentDescription = poster.courseTitle,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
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
                    }) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Poster")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { previewPoster = null }) {
                        Text("Close", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
fun GalleryItemCard(
    poster: PosterEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = poster.imagePath,
                contentDescription = poster.courseTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopEnd)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(8.dp)
            ) {
                Column {
                    Text(text = poster.courseTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(text = poster.platform, color = ElectricBlue, fontSize = 10.sp)
                }
            }
        }
    }
}
