package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.TactileButton
import com.example.ui.theme.*

@Composable
fun ChronicleScreen(
    onBackClick: () -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val timelineNodes = remember {
        listOf(
            TimelineNode(
                year = "51 BC",
                title = "Ascension",
                progress = 0.25f,
                text = "Following her father's death, 18-year-old Cleopatra ascended to the throne alongside her younger brother, Ptolemy XIII. In the cutthroat world of Hellenistic royalty, shared power was a death sentence.\n\nCleopatra was unlike any of her predecessors. She was the first Ptolemy to speak Egyptian, making her a goddess in the eyes of her people, not just a foreign ruler.",
                didYouKnow = "Cleopatra was actually Greek, not Egyptian by blood. She belonged to the Ptolemaic dynasty founded by Alexander the Great's general."
            ),
            TimelineNode(
                year = "48 BC",
                title = "Exile & Caesar",
                progress = 0.50f,
                text = "Exiled by her brother's advisors, Cleopatra took a daring gamble. Legend says she had herself smuggled into Julius Caesar's quarters inside a laundry bag (or carpet) to win his support.\n\nThe Roman general was captivated not just by her beauty, but by her sharp political wit and vast wealth.",
                didYouKnow = "The 'carpet' story is likely a mistranslation. Ancient sources mention a large leather sack used for carrying bed-linens."
            ),
            TimelineNode(
                year = "41 BC",
                title = "Mark Antony",
                progress = 0.75f,
                text = "After Caesar's assassination, Cleopatra formed a powerful alliance with Mark Antony. Together, they styled themselves as living deities—Isis and Dionysus—and challenged Rome's rising power.\n\nTheir romance was as much a political merger as it was a legendary love affair.",
                didYouKnow = "Cleopatra and Mark Antony even formed a drinking club called 'The Inimitable Livers' whose members lived a life of luxury."
            ),
            TimelineNode(
                year = "30 BC",
                title = "The Final Act",
                progress = 1.0f,
                text = "Defeated at the Battle of Actium by Octavian (the future Emperor Augustus), Cleopatra chose a dramatic end. Preferring death to the humiliation of being paraded in a Roman triumph, she committed suicide.\n\nHer death marked the end of the Pharaohs and the transformation of Egypt into a Roman province.",
                didYouKnow = "Contrary to popular belief, most historians now think she died by poison (drank or applied via ointment) rather than an asp bite."
            )
        )
    }

    var selectedIndex by remember { mutableStateOf(0) }
    val activeNode = timelineNodes[selectedIndex]

    val randomFacts = remember {
        listOf(
            "Cleopatra was a gifted linguist and spoke at least nine languages.",
            "She influenced the fashion of Rome, with noblewomen adopting her 'melon' hairstyle.",
            "She spent the equivalent of millions of dollars on a single banquet to impress Marc Antony.",
            "Her reign lasted 21 years, one of the longest for a woman in antiquity."
        )
    }
    var randomFactIndex by remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MarbleWhite)
            .verticalScroll(scrollState)
            .testTag("chronicle_screen")
    ) {
        // Custom Lesson Progress Bar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .background(MarbleWhite)
                .border(width = 1.dp, color = OutlineVariant.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Back",
                    tint = DeepRoyalBlue
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .background(SurfaceHigh, shape = RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(activeNode.progress)
                        .fillMaxHeight()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(GoldGlow, GoldLeafFixed)
                            ),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "${(activeNode.progress * 100).toInt()}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DeepRoyalBlue,
                fontFamily = FontFamily.SansSerif
            )
        }

        // Hero image header section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            AsyncImage(
                model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDSKJtJ-5uknXKdUetkJHfZuYF6embutS1iAXTop_oXVZCH8-F-wYto5R8VtfF0Y7_uAgOX8vu82Mk2N9POkGl40MZbCaqn9mcOOMXKkMegz-NoY-xSOcLJBDpzTwf_jWv_i98KqUUfou2JS7c0Nmjjf0QUhSb50EPtrzN_X9aDO0VOKPt9zc6X7W42FjKDpi_TtkcSh0X1Hs44gECwPh_PwUGRm7P1UDjgaaPn-mvxNgG7dpzyAmB-3MNOqRvgIDPctYFzSj-Caag",
                contentDescription = "Cleopatra VII",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )

            // Text overlaid on banner
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Surface(
                    color = GoldLeaf,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "CHAPTER 1",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Text(
                    text = "The Serpent of the Nile",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )

                Text(
                    text = "Cleopatra VII Philopator: The brilliant polyglot and last active ruler of the Ptolemaic Kingdom of Egypt.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Story Arc timeline header
        Row(
            modifier = Modifier
                .padding(top = 24.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Timeline,
                contentDescription = null,
                tint = DeepRoyalBlue,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Story Arc",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepRoyalBlue,
                fontFamily = FontFamily.Serif
            )
        }

        // Story Arc Horizontal Timeline Scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            timelineNodes.forEachIndexed { index, node ->
                val isSelected = selectedIndex == index
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .clickable { selectedIndex = index }
                        .border(
                            width = 2.dp,
                            color = if (isSelected) DeepRoyalBlue else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DeepRoyalBlue.copy(alpha = 0.08f) else SurfaceLow
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = node.year,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) DeepRoyalBlue else OnSurfaceVariant,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = node.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceDark,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }

                if (index < timelineNodes.size - 1) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(2.dp)
                            .background(OutlineVariant)
                    )
                }
            }
        }

        // Dynamic Lesson Content Grid
        Column(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            // Main text card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    AnimatedContent(
                        targetState = activeNode.text,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "story_text"
                    ) { targetText ->
                        Text(
                            text = targetText,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = OnSurfaceDark,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = OutlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { },
                            colors = ButtonDefaults.textButtonColors(contentColor = DeepRoyalBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "View Source", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.Share, "Share", tint = OnSurfaceVariant)
                            }
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.Bookmark, "Bookmark", tint = OnSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Interactive DYK card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepRoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        randomFactIndex = (randomFactIndex + 1) % randomFacts.size
                    }
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Transparent bulb icon
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .size(120.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 20.dp, y = (-20).dp)
                    )

                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "DID YOU KNOW?",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryContainer,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val activeDYK = if (randomFactIndex == 0) activeNode.didYouKnow else randomFacts[randomFactIndex]

                        Text(
                            text = activeDYK,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier.heightIn(min = 60.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.alpha(0.7f)
                        ) {
                            Text(
                                text = "Tap for another fact",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Topic Mastery status card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLowest),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(bottom = 32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(64.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { 0.65f },
                            color = DeepRoyalBlue,
                            trackColor = SurfaceHigh,
                            strokeWidth = 6.dp,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "65%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepRoyalBlue
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Royal Lineage",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceDark,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "Expert Level",
                            fontSize = 12.sp,
                            color = OnSurfaceVariant,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }

            // Start Quiz Tactile CTA Button
            TactileButton(
                onClick = onStartQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 4.dp),
                backgroundColor = Terracotta,
                shadowColor = Color(0xFF7A1E00)
            ) {
                Icon(
                    imageVector = Icons.Default.Quiz,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "START QUIZ",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

data class TimelineNode(
    val year: String,
    val title: String,
    val progress: Float,
    val text: String,
    val didYouKnow: String
)
