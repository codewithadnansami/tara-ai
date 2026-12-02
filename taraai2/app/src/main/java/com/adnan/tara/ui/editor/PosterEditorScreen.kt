package com.adnan.tara.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.adnan.tara.data.entities.PosterEntity
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.domain.models.DesignStyle
import com.adnan.tara.ui.components.GradientButton
import com.adnan.tara.ui.components.NeumorphicCard
import com.adnan.tara.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosterEditorScreen(
    posterId: Long,
    repository: MarketingRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var poster by remember { mutableStateOf<PosterEntity?>(null) }

    var headlineText by remember { mutableStateOf("") }
    var mainTitleText by remember { mutableStateOf("") }
    var descriptionText by remember { mutableStateOf("") }
    var ctaText by remember { mutableStateOf("REGISTER NOW") }
    var priceText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf(DesignStyle.PREMIUM_TECHNOLOGY) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(posterId) {
        val loaded = repository.getPosterById(posterId)
        if (loaded != null) {
            poster = loaded
            headlineText = loaded.headlineText
            mainTitleText = loaded.mainTitleText
            descriptionText = loaded.descriptionText
            ctaText = loaded.ctaText
            priceText = loaded.priceText
            durationText = loaded.durationText
            selectedStyle = try { DesignStyle.valueOf(loaded.designStyle) } catch (_: Exception) { DesignStyle.PREMIUM_TECHNOLOGY }
        }
    }

    if (poster == null) {
        Box(modifier = Modifier.fillMaxSize().background(DarkBackground), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ElectricBlue)
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Poster Editor", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Preview Card
            item {
                NeumorphicCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                        ) {
                            AsyncImage(
                                model = poster?.imagePath,
                                contentDescription = "Poster Preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Style Selector
            item {
                NeumorphicCard {
                    Column {
                        Text(text = "Art Direction / Design Style", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))

                        DesignStyle.entries.forEach { style ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedStyle == style,
                                    onClick = { selectedStyle = style },
                                    colors = RadioButtonDefaults.colors(selectedColor = ElectricBlue)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = style.title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            // Text Customization
            item {
                NeumorphicCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = "Content & Typography Customization", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = headlineText,
                            onValueChange = { headlineText = it },
                            label = { Text("Promotional Headline") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )

                        OutlinedTextField(
                            value = mainTitleText,
                            onValueChange = { mainTitleText = it },
                            label = { Text("Main Course Title") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )

                        OutlinedTextField(
                            value = descriptionText,
                            onValueChange = { descriptionText = it },
                            label = { Text("Course Description") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { priceText = it },
                                label = { Text("Price") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                            )
                            OutlinedTextField(
                                value = durationText,
                                onValueChange = { durationText = it },
                                label = { Text("Duration") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                            )
                        }

                        OutlinedTextField(
                            value = ctaText,
                            onValueChange = { ctaText = it },
                            label = { Text("Call To Action (CTA)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )
                    }
                }
            }

            // Actions
            item {
                GradientButton(
                    text = if (isSaving) "RE-RENDERING POSTER..." else "RE-RENDER & SAVE",
                    isLoading = isSaving,
                    onClick = {
                        val currentPoster = poster ?: return@GradientButton
                        isSaving = true
                        scope.launch {
                            val updated = repository.updateSinglePoster(
                                poster = currentPoster,
                                newHeadline = headlineText,
                                newTitle = mainTitleText,
                                newDescription = descriptionText,
                                newCta = ctaText,
                                newPrice = priceText,
                                newDuration = durationText,
                                newStyle = selectedStyle
                            )
                            poster = updated
                            isSaving = false
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val currentPoster = poster ?: return@OutlinedButton
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "image/png"
                                val uri = androidx.core.content.FileProvider.getUriForFile(
                                    context,
                                    "com.adnan.tara.fileprovider",
                                    java.io.File(currentPoster.imagePath)
                                )
                                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(android.content.Intent.createChooser(intent, "Share Poster"))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}
