package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.UnlockedFigure
import com.example.ui.components.TactileButton
import com.example.ui.theme.*

@Composable
fun LessonsScreen(
    figures: List<UnlockedFigure>,
    onViewChronicle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Find featured figure (Cleopatra)
    val featuredFigure = figures.find { it.id == "cleopatra" }
    // Recently unlocked figures (Caesar, Aurelius, Boudica, Alexander)
    val recentlyUnlocked = figures.filter { it.id in listOf("caesar", "aurelius", "boudica", "alexander") }
    // Others in Archive (Lincoln, Napoleon, Joan of Arc, Genghis)
    val archiveFigures = figures.filter { it.id in listOf("lincoln", "napoleon", "joanofarc", "genghiskhan") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MarbleWhite)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("lessons_screen")
    ) {
        // Section title
        Text(
            text = "Featured Figure",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepRoyalBlue,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Cleopatra Featured Card
        featuredFigure?.let { figure ->
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .border(2.dp, GoldGlow, RoundedCornerShape(16.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = figure.imageUrl,
                        contentDescription = "Cleopatra",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Soft gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                    startY = 150f
                                )
                            )
                    )

                    // Text contents
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Surface(
                            color = GoldLeaf,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = figure.rarity,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        Text(
                            text = figure.name,
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )

                        Text(
                            text = "Queen of the Ptolemaic Kingdom of Egypt and the last active ruler before Rome's conquest.",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier.padding(bottom = 16.dp, top = 4.dp)
                        )

                        TactileButton(
                            onClick = { onViewChronicle(figure.id) },
                            backgroundColor = DeepRoyalBlue,
                            shadowColor = Color(0xFF000333),
                            modifier = Modifier.width(200.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "View Chronicle",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Recently Unlocked Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recently Unlocked",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepRoyalBlue,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "View All →",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Terracotta,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.clickable { }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            recentlyUnlocked.forEach { figure ->
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .height(210.dp)
                        .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.background(SurfaceLowest)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            AsyncImage(
                                model = figure.imageUrl,
                                contentDescription = figure.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            Surface(
                                color = when (figure.rarity) {
                                    "LEGENDARY" -> GoldLeaf
                                    "EPIC" -> Terracotta
                                    "RARE" -> DeepRoyalBlue
                                    else -> Color.Gray
                                },
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .padding(6.dp)
                                    .align(Alignment.TopEnd)
                              ) {
                                Text(
                                    text = figure.rarity,
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = figure.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfaceDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = figure.title,
                                fontSize = 10.sp,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Historical Archive
        Text(
            text = "Historical Archive",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepRoyalBlue,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Abraham Lincoln bento card
        val lincoln = archiveFigures.find { it.id == "lincoln" }
        lincoln?.let { figure ->
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .background(SurfaceLowest)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = figure.imageUrl,
                            contentDescription = "Lincoln",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = RoyalBlueContainer,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "NEW WORLD",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "LVL 4 Unlocked",
                                fontSize = 10.sp,
                                color = OnSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = figure.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceDark,
                            fontFamily = FontFamily.Serif
                        )

                        Text(
                            text = "Led the nation through its greatest moral, constitutional, and political crisis.",
                            fontSize = 12.sp,
                            color = OnSurfaceVariant,
                            lineHeight = 16.sp,
                            fontFamily = FontFamily.SansSerif,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = SurfaceLow,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Presidency",
                                    fontSize = 10.sp,
                                    color = OnSurfaceDark,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                color = SurfaceLow,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Civil War",
                                    fontSize = 10.sp,
                                    color = OnSurfaceDark,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Master of Antiquity challenge card
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepRoyalBlue),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = GoldLeafFixed,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Master of Antiquity",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )

                Text(
                    text = "Collect 5 legendary figures to unlock the Platinum Seal.",
                    color = OnPrimaryContainer,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { 0.6f },
                        color = GoldGlow,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "60%",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Rest of figures cards (Napoleon, Joan, Genghis)
        archiveFigures.filter { it.id != "lincoln" }.forEach { figure ->
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.background(SurfaceLowest)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        AsyncImage(
                            model = figure.imageUrl,
                            contentDescription = figure.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = figure.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfaceDark,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = figure.title,
                                fontSize = 11.sp,
                                color = OnSurfaceVariant,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        Surface(
                            color = when (figure.rarity) {
                                "LEGENDARY" -> GoldLeaf
                                "EPIC" -> Terracotta
                                "RARE" -> DeepRoyalBlue
                                else -> Color.Gray
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = figure.rarity,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(88.dp)) // padding for bottom navigation
    }
}
