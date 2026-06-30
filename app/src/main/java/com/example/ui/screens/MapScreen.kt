package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.UserStats
import com.example.ui.theme.*

@Composable
fun MapScreen(
    stats: UserStats?,
    onNodeClick: (String) -> Unit,
    onDailyChallengeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Pulse animation for active node
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MarbleWhite)
            .testTag("map_screen")
    ) {
        // Vertical Trail Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CAMPAIGN PATH",
                fontSize = 14.sp,
                color = OnSurfaceVariant,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Chronicles of Antiquity",
                fontSize = 28.sp,
                color = DeepRoyalBlue,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(900.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Vertical Path Line in background
                Canvas(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                ) {
                    drawLine(
                        color = OutlineVariant,
                        start = androidx.compose.ui.geometry.Offset(size.width / 2, 0f),
                        end = androidx.compose.ui.geometry.Offset(size.width / 2, size.height),
                        strokeWidth = size.width,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Node 1: Completed (Ancient Greece)
                    QuestNodeItem(
                        title = "Ancient Greece",
                        subtitle = "Completed",
                        imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDVX6PC_YEPaula8BNuNAuQN3xknSBJiYPaxWm-C-weB6_ynW95_3eYD91YDaKyvb4BESL0P04iiZ9jjRC6zJqONBOGsnPQHZMxo5dyfoK52KJo_l1kQLoREim5bWQsB0vmXAmoKna8P8tQQ9Syiab9kHb3o3U8ZbNx7SkdVQnf29xEPYDfemnm9XYfCZbJZ1uQyK2WnkZKpYttU0v2OuJdl4GwsmuieuIdxFWJ80Loc8s16zz9NZ9djNiochPU4oDvjcmGSDHxLUg",
                        status = NodeStatus.COMPLETED,
                        onClick = { onNodeClick("greece") }
                    )

                    // Node 2: Active (The Rise of Rome)
                    QuestNodeItem(
                        title = "The Rise of Rome",
                        subtitle = "Active Quest",
                        imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAkfFzXJUg0ZopIfTx7VlbpSvlVr382tlxB2gQVSGbmYg5vwkgxOYSgfWz71aJ3mS-BW5nQkenXQR0ql5KPPkPaovdqjlEcHW7EqetAvPAzUdQfR0HItgHsCYQFwN6al1Gs4PsQyiDQ_lsoKQ6eUZB9xVLXkgVUIbts8-jwB4Vs0iUkE-IEXVUW-bSULZkqpopDfNtxqwkvvQNutxd7XtQmxrxcC8O-ucsHRdjr9gSgYy4kXzLWnt9Ig1FAZoaSK7vyqVkvWdQXKhs",
                        status = NodeStatus.ACTIVE,
                        pulseScale = pulseScale,
                        onClick = { onNodeClick("rome") }
                    )

                    // Node 3: Locked (Cleopatra's Reign)
                    QuestNodeItem(
                        title = "Cleopatra's Reign",
                        subtitle = "Locked",
                        imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA1riH5pugz45VrPewEi9gxyVYtYqXPK7kkmoIq7i5vjSNiRFsn2gzDYv_rScJHmUgEANZZEa9cOogc6FjtNhkB6B_pq7pzKhu2A2r9InhqandTR-a8Htg8Cnz3s2AgKYPrpKDMnd_quakv-2rMzhIstlSwIcjZ3dmB-alqbyYEeI5dnzj0LRB86dLSaSUKM1CN9nIBcw0Afxw2i7mxtHutCaUkyW_hHLffuk40a1W1-gJ18GbL6oHK1ztRzXKcjN-rIkhVgmxAPiU",
                        status = NodeStatus.LOCKED,
                        onClick = {}
                    )

                    // Node 4: Locked (Imperial China)
                    QuestNodeItem(
                        title = "Imperial China",
                        subtitle = "Locked",
                        imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBER-k2Bqc-sQ48xAcmNHuIOoD1hP8s5W_bbKrdN_KG1ICji00XDe89jnne7CpQX2_6k__rVU0OI4O5zNpUTr0fxrhnvIaLsQ-61CD4E8iUwL71PBtpsSczroCz_03pYL7b7i9QhnEXY7gmtTIMXK_DMvPT_nY2hTVL2hOkGvoHC8D2twTSTgnWmidqSI8TzeHstF4R6NeGziekUPU4M2iNl-wLKWBjFMvxNR12srgBVK0gng9QCFQR7ECBvA1YYbI075vVAIO-m6g",
                        status = NodeStatus.LOCKED,
                        onClick = {}
                    )
                }
            }
        }

        // Floating Action Button for Daily Challenge
        Button(
            onClick = onDailyChallengeClick,
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .padding(bottom = 88.dp, end = 20.dp)
                .align(Alignment.BottomEnd)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(28.dp))
                .height(56.dp)
                .testTag("daily_challenge_fab")
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Daily Challenge",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

enum class NodeStatus {
    COMPLETED,
    ACTIVE,
    LOCKED
}

@Composable
fun QuestNodeItem(
    title: String,
    subtitle: String,
    imageUrl: String,
    status: NodeStatus,
    onClick: () -> Unit,
    pulseScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val isLocked = status == NodeStatus.LOCKED
    val isActive = status == NodeStatus.ACTIVE
    val isCompleted = status == NodeStatus.COMPLETED

    val nodeAlpha = if (isLocked) 0.5f else 1f

    Column(
        modifier = modifier
            .alpha(nodeAlpha)
            .clickable(enabled = !isLocked, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(150.dp)
        ) {
            // Glowing border for active
            if (isActive) {
                Box(
                    modifier = Modifier
                        .size((144 * pulseScale).dp)
                        .background(GoldGlow.copy(alpha = 0.3f), shape = CircleShape)
                        .border(4.dp, GoldGlow, CircleShape)
                )
            } else if (isCompleted) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .border(2.dp, DeepRoyalBlue, CircleShape)
                )
            }

            // Image circular card
            Card(
                shape = CircleShape,
                modifier = Modifier
                    .size(124.dp)
                    .border(
                        width = 4.dp,
                        color = if (isActive) GoldLeafFixed else Color.White,
                        shape = CircleShape
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Black tint overlay for locked
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.4f))
                        )
                    }
                }
            }

            // Indicator badge overlay on bottom right
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        color = when (status) {
                            NodeStatus.COMPLETED -> DeepRoyalBlue
                            NodeStatus.ACTIVE -> GoldGlow
                            NodeStatus.LOCKED -> SurfaceHigh
                        },
                        shape = CircleShape
                    )
                    .border(
                        width = 2.dp,
                        color = Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (status) {
                        NodeStatus.COMPLETED -> Icons.Default.CheckCircle
                        NodeStatus.ACTIVE -> Icons.Default.PlayArrow
                        NodeStatus.LOCKED -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = if (isLocked) OnSurfaceVariant else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Text card under the node
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isActive) RoyalBlueContainer else SurfaceLowest
            ),
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = if (isActive) DeepRoyalBlue else OutlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .shadow(
                    elevation = if (isActive) 4.dp else 1.dp,
                    shape = RoundedCornerShape(12.dp)
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = if (isActive) Color.White else DeepRoyalBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = subtitle,
                    color = if (isActive) OnPrimaryContainer else OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}
