package com.adnan.tara.ui.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*

@Composable
fun AssetLibraryScreen(
    repository: MarketingRepository
) {
    var selectedCategory by remember { mutableStateOf("Gradients") }
    val categories = listOf("Gradients", "Solids", "Tech Motifs", "Science Motifs", "3D Shapes", "Stickers")

    val bundledGradients = remember {
        listOf(
            Triple("Electric Ocean", "#0F172A", "#3B82F6"),
            Triple("Neon Sunset", "#7C3AED", "#EC4899"),
            Triple("Emerald Deep", "#064E3B", "#10B981"),
            Triple("Cyber Purple", "#2E1065", "#A855F7"),
            Triple("Midnight Gold", "#172554", "#EAB308")
        )
    }

    val bundledSolids = remember {
        listOf(
            "Dark Navy" to "#0A0E1A",
            "Deep Slate" to "#0F172A",
            "Pure White" to "#FFFFFF",
            "Soft Slate" to "#F8FAFC",
            "Midnight Blue" to "#1E293B"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Design Asset Library", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = "Bundled and custom local art assets for ad poster rendering", color = TextSecondary, fontSize = 13.sp)
        }

        // Category Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        when (selectedCategory) {
            "Gradients" -> {
                item {
                    Text(text = "Bundled Gradient Palettes", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                items(bundledGradients) { (name, hex1, hex2) ->
                    NeumorphicCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(android.graphics.Color.parseColor(hex1)),
                                                Color(android.graphics.Color.parseColor(hex2))
                                            )
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(text = "$hex1 ➔ $hex2", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            "Solids" -> {
                item {
                    Text(text = "Solid Background Colors", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                items(bundledSolids) { (name, hex) ->
                    NeumorphicCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(text = hex, color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    NeumorphicCard {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "$selectedCategory Library Loaded", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Assets are applied automatically based on course domain & selected design style.", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
