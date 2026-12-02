package com.adnan.tara.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.adnan.tara.data.entities.PosterEntity
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*

@Composable
fun DashboardScreen(
    repository: MarketingRepository,
    onNavigate: (String) -> Unit
) {
    val websitesCount by repository.websitesCount.collectAsState(initial = 0)
    val coursesCount by repository.coursesCount.collectAsState(initial = 0)
    val newCoursesCount by repository.newCoursesCount.collectAsState(initial = 0)
    val postersCount by repository.postersCount.collectAsState(initial = 0)
    val recentPosters by repository.allPosters.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcome Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(listOf(ElectricBlue.copy(alpha = 0.2f), ElectricViolet.copy(alpha = 0.2f)))
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "TARA",
                        color = ElectricBlue,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your Automated Marketing Studio",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Scan course websites, detect updates & generate instant ad posters.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Quick Stats Grid
        item {
            Text(text = "Studio Analytics", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Websites",
                    value = "$websitesCount",
                    icon = Icons.Default.Language,
                    accentColor = ElectricBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Courses",
                    value = "$coursesCount",
                    icon = Icons.Default.School,
                    accentColor = ElectricViolet,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "New Courses",
                    value = "$newCoursesCount",
                    icon = Icons.Default.NewReleases,
                    accentColor = AccentEmerald,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Posters",
                    value = "$postersCount",
                    icon = Icons.Default.PhotoLibrary,
                    accentColor = AccentPink,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Website Scanner Card
        item {
            NeumorphicCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Scan New Website", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Extract courses & highlights automatically", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    GradientButton(
                        text = "Open Website Scanner",
                        onClick = { onNavigate("scanner") }
                    )
                }
            }
        }

        // Recent Generated Posters Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Recent Poster Generations", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "View All",
                    color = ElectricBlue,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onNavigate("gallery") }
                )
            }
        }

        if (recentPosters.isEmpty()) {
            item {
                NeumorphicCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "No posters generated yet.", color = TextSecondary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        GradientButton(
                            text = "Quick Generate",
                            onClick = { onNavigate("generator") },
                            modifier = Modifier.fillMaxWidth(0.7f)
                        )
                    }
                }
            }
        } else {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentPosters.take(5)) { poster ->
                        RecentPosterCard(poster = poster, onClick = { onNavigate("gallery") })
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    NeumorphicCard(modifier = modifier) {
        Column {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = title, color = TextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun RecentPosterCard(poster: PosterEntity, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(140.dp)
            .height(180.dp),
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(8.dp)
            ) {
                Text(
                    text = poster.courseTitle,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
