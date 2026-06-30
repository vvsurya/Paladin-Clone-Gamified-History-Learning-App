package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.UnlockedCollectionItem
import com.example.data.UserStats
import com.example.ui.components.TactileButton
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    stats: UserStats?,
    collectionItems: List<UnlockedCollectionItem>,
    username: String,
    onStartCampaign: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MarbleWhite)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("profile_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Profile Avatar section
        Box(
            modifier = Modifier
                .size(170.dp)
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Circle border outer
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .border(4.dp, RoyalBlueContainer, CircleShape)
                    .padding(4.dp)
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuByC4s1vwF2FTsIxiaRPW3xakEN9ZcZbytWenkQsMUJtdRo08_m0z25pbzKyEabKOCv8jI32RpX5WlBTQTTk-I2NX-dVD1qacrkyOQ-H3CmFez1x-GKIEoNRoak9wTHe2SHFBrXY0YFT1rZJed-UfBWwylq5hqs_WJkfRBGreZ2pKZF7-WWQyW6OucOmbk_e5L3p1urd7gvx1YUZDygnsNhEjf4b_QojYOukUxbeQPEriMJczcght543hTEppzOT4gnbTwM_EqPf7s",
                    contentDescription = "Decimus Aurelius",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            // Centurion badge top right
            Surface(
                color = GoldLeafFixed,
                shape = CircleShape,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.TopEnd)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GoldLeaf,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Grade Banner at the bottom
            Surface(
                color = DeepRoyalBlue,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 4.dp)
            ) {
                Text(
                    text = "CENTURION GRADE",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontFamily = FontFamily.SansSerif
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Username & Title
        Text(
            text = if (username.isNotBlank()) username else "Decimus Aurelius",
            fontSize = 28.sp,
            color = DeepRoyalBlue,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
        Text(
            text = "Archivist of the First Epoch",
            fontSize = 14.sp,
            color = OnSurfaceVariant,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Stats Row (XP, Badges, Streak)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsCard(
                value = if (stats != null) String.format("%,d", stats.xp) else "2,450",
                label = "Total XP",
                icon = "✨",
                iconColor = GoldGlow,
                modifier = Modifier.weight(1f)
            )
            StatsCard(
                value = "${stats?.badges ?: 15}",
                label = "Badges",
                icon = "🛡️",
                iconColor = DeepRoyalBlue,
                modifier = Modifier.weight(1f)
            )
            StatsCard(
                value = "${stats?.streak ?: 12}",
                label = "Day Streak",
                icon = "🔥",
                iconColor = Terracotta,
                modifier = Modifier.weight(1f)
            )
        }

        // Historical Collection Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Historical Collection",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepRoyalBlue,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "View All",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Terracotta,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.clickable { }
            )
        }

        // Collection Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            collectionItems.take(4).forEach { item ->
                ArtifactCardItem(
                    item = item,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Mastery Progress Section
        Text(
            text = "Mastery Progress",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepRoyalBlue,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val masteredCount = stats?.greekLessonsMastered ?: 4
        val percentageComplete = masteredCount * 10

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceLowest),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(bottom = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(RoyalBlueContainer, shape = RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Greek Philosophy",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfaceDark,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "$masteredCount / 10 Lessons Mastered",
                                fontSize = 12.sp,
                                color = OnSurfaceVariant,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }

                    Text(
                        text = "$percentageComplete%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepRoyalBlue,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom dynamic progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(SurfaceHigh, shape = RoundedCornerShape(5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(percentageComplete / 100f)
                            .fillMaxHeight()
                            .background(DeepRoyalBlue, shape = RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        // Campaign CTA Button
        TactileButton(
            onClick = onStartCampaign,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            backgroundColor = DeepRoyalBlue,
            shadowColor = Color(0xFF000333)
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "START NEXT CAMPAIGN",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sign Out CTA Button
        TactileButton(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            backgroundColor = Terracotta,
            shadowColor = Color(0xFF801E00)
        ) {
            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SIGN OUT / EXIT CHRONICLES",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }

        Spacer(modifier = Modifier.height(88.dp))
    }
}

@Composable
fun StatsCard(
    value: String,
    label: String,
    icon: String,
    iconColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLowest),
        modifier = modifier
            .border(1.dp, OutlineVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (iconColor != Color.Unspecified) iconColor else DeepRoyalBlue,
                fontFamily = FontFamily.SansSerif
            )
            Text(
                text = label.uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurfaceVariant,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
fun ArtifactCardItem(
    item: UnlockedCollectionItem,
    modifier: Modifier = Modifier
) {
    val isUnlocked = item.isUnlocked

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) SurfaceLowest else Color.Transparent
        ),
        modifier = modifier
            .aspectRatio(0.85f)
            .border(
                width = if (isUnlocked && item.id == "golden_laurel") 2.dp else 1.dp,
                color = when {
                    !isUnlocked -> OutlineVariant.copy(alpha = 0.5f)
                    item.id == "golden_laurel" -> GoldGlow
                    else -> OutlineVariant.copy(alpha = 0.3f)
                },
                shape = RoundedCornerShape(12.dp)
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isUnlocked) SurfaceLow else SurfaceHigh.copy(alpha = 0.5f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (item.iconName) {
                        "emoji_events" -> Icons.Default.EmojiEvents
                        "account_circle" -> Icons.Default.AccountCircle
                        "token" -> Icons.Default.Token
                        else -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = when {
                        !isUnlocked -> OnSurfaceVariant.copy(alpha = 0.4f)
                        item.id == "golden_laurel" -> GoldLeaf
                        else -> OnSurfaceVariant
                    },
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) OnSurfaceDark else OnSurfaceVariant.copy(alpha = 0.5f),
                fontFamily = FontFamily.SansSerif,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}
