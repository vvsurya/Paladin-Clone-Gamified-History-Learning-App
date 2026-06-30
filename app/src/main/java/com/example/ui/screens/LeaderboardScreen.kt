package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.UserStats
import com.example.ui.theme.*

@Composable
fun LeaderboardScreen(
    stats: UserStats?,
    leaderboardUsers: List<LeaderboardUser> = emptyList(),
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("weekly") }
    val scrollState = rememberScrollState()

    val leaderboardData = remember(selectedTab, leaderboardUsers) {
        if (leaderboardUsers.isNotEmpty()) {
            leaderboardUsers
        } else {
            if (selectedTab == "weekly") {
                listOf(
                    LeaderboardUser("Marcus Aurelius", "Philosopher King", "12,450 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuAiN5zugCgzSztHycRz3_H_9Bpu62tQ6Me0kshGrJeGl_NcLwvLbH7kOZvkueZIsjRUN_PM_0V7l2NVYpSIchJP8M12kVIBY25mheVhvc1XrE5Mc65UPBZcmnDzk_3be7sKsmcVvazA-_qhb5zDzsM8wgZFQozjWqxKBGAhTJNLlbykB1fGmr2ob8JlccwNL2-LZNTBp61Myl_q4KyEDP7QZ57hj8JIVtkynA67nKQjf4S_cfH7VfCqiyYMLTiLX8OOEDu3JqDTYGg", 1),
                    LeaderboardUser("Gorgo of Sparta", "Strategos", "11,200 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCOEdKW0pehCoFMG6EX634W4pSwKoSZUda0ibGozzSbK8pbO3mxFn4zqLrEy4L9qLxRA3w_l7jqGytnTmIiWP9AEr3WWUf2uWGJc0W5kN2frzo_251EyRI2h1JU22spZwjd3eF8hnK8ln_2XlgQqoNd24M0QtyQMYMhhfqrM2f5ft8vkd_GwuoiAOyVRtSTfFTGGuRP6dJQ999fvFBiJW6J021pIaNlGzCNNZZIXGhOoAsAV9ABgSPny-_3sd5iDJhtWlECDyNc2L4", 2),
                    LeaderboardUser("Hypatia", "Archivist", "9,800 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuBI5cHRyoIqpQBXGKuj_GqsAaAPNdLbtnB3rAOcf5yv5UAxXIskek-7mACpot53npUgjeH-g658s-r0hL7E_z7uwwDDNkoE3J5NZJLzC_PYhz-4_Z8amEW24sd52TJK5-xY4udAQW_ZWiMbOjri9AG3xp4JHPunwt2iDJyFXBPL-6TaeqgphYeU4hutWGa6lTme0VFuC6Fma-zkknlVJKWDG2Dy4w5olZAQERioNWIlmUphLheZP-oMFjckHpsQ_xccUjEZUqnM9Ww", 3),
                    LeaderboardUser("Scipio Africanus", "Centurion", "8,450 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuB87CB-I5S_KxTwpKRzByWTGtssl_vZX-K8VllKlw4Tpe3k7H5bG0uk9K_E_6_IxosGxruGNd3JmVcoCT0K6IKxvKGGLE_3Wdp3XDmak76M7Uxq-36avBw4lLxhLpBiHNCgPIgzgC6C1aUSLONfn-7t7A25h3WRlXZXRUE6kyVRuA5kCBfM-YlcpEIZrIr9r7dQm1yoQQQLtkhSAfVYBF-zCcX5CqzbjN-0CSL9U2f_A1KK_8CPgYnqJ4p7IouYdoyZSF-qToEEOkI", 4),
                    LeaderboardUser("Player One (You)", "Legionnaire", "7,920 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCu35PuQudqJYVLi7lEKpDtc50DtYXQAZn5eUVBjIFQj9aES6aU6VXuU_syl4_3qAnWfbzS5rtZIqKBIDe60z4iu5ADRBIsDOdx0I2rUw3_yoXQ0Z5N0RO1UNj9fPDMlcjcLOxMo4FRhtvbZEhaW0A2jScU3dKO-K64sj-w01V_RnRQ_AFGi6O-0MzMCs7_c03BVDQUf_d0K9vNf6Edoltv-Svf4AZG8__sQw1QrHJ6JI2DzvBP2KD9lvWhfUOkonrhwLUaquie45k", 5, true),
                    LeaderboardUser("Hiram of Tyre", "Merchant Prince", "7,100 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCU1sMwjXDbJoF1_5zzvShGuEJmeXUMITm6ihEDeJBBPtJEiHC4KfgFxNprpMxdFmckd4fsA_MC3y3je6Ox51oCQkXDc90rHxkHYwgV6Gi6LhDSWo1PzQSbQhSVeHycCCOGPQgOTq-J-rz7mSW1ootfIOoWy7D75amKv1NluldKXzaY1O8dNSfypgDu6hcXT58Yo9N0ajA0MZZZ5nr2qDnxpuQbj656KMl9p68dpFRJV-ImbV69DR3snqZR7YNRHx5XFuzZ8FkeQtc", 6),
                    LeaderboardUser("Nefertari", "Acolyte", "6,550 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuAmbkN6zUyrVDtfqKLHzdhSWkE6RkoEC3W-Q_Kj2W9fpgqiO1SiIshFnIjHM1AbmpG8U8vZYYZq8Wxfvd0uXpuPqhhuyqw4DNC0klyZlgdvL-BzyflmG87U36tOxfDvRg2qKP7AywxnvmGWQUGucpULedNsGNWTtCQGCDlbYqu_acRFVPcjSWqVDV974MNhIKCxHZGPQ-fIrj_LYav3UWlDTORLQ0g8liTqkCk6EWvxPr8w7RIqj8DLSmKvP2SC9VFgTgBTQq62Xw4", 7)
                )
            } else {
                listOf(
                    LeaderboardUser("Marcus Aurelius", "Philosopher King", "45,210 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuAiN5zugCgzSztHycRz3_H_9Bpu62tQ6Me0kshGrJeGl_NcLwvLbH7kOZvkueZIsjRUN_PM_0V7l2NVYpSIchJP8M12kVIBY25mheVhvc1XrE5Mc65UPBZcmnDzk_3be7sKsmcVvazA-_qhb5zDzsM8wgZFQozjWqxKBGAhTJNLlbykB1fGmr2ob8JlccwNL2-LZNTBp61Myl_q4KyEDP7QZ57hj8JIVtkynA67nKQjf4S_cfH7VfCqiyYMLTiLX8OOEDu3JqDTYGg", 1),
                    LeaderboardUser("Gorgo of Sparta", "Strategos", "42,800 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCOEdKW0pehCoFMG6EX634W4pSwKoSZUda0ibGozzSbK8pbO3mxFn4zqLrEy4L9qLxRA3w_l7jqGytnTmIiWP9AEr3WWUf2uWGJc0W5kN2frzo_251EyRI2h1JU22spZwjd3eF8hnK8ln_2XlgQqoNd24M0QtyQMYMhhfqrM2f5ft8vkd_GwuoiAOyVRtSTfFTGGuRP6dJQ999fvFBiJW6J021pIaNlGzCNNZZIXGhOoAsAV9ABgSPny-_3sd5iDJhtWlECDyNc2L4", 2),
                    LeaderboardUser("Hypatia", "Archivist", "39,120 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuBI5cHRyoIqpQBXGKuj_GqsAaAPNdLbtnB3rAOcf5yv5UAxXIskek-7mACpot53npUgjeH-g658s-r0hL7E_z7uwwDDNkoE3J5NZJLzC_PYhz-4_Z8amEW24sd52TJK5-xY4udAQW_ZWiMbOjri9AG3xp4JHPunwt2iDJyFXBPL-6TaeqgphYeU4hutWGa6lTme0VFuC6Fma-zkknlVJKWDG2Dy4w5olZAQERioNWIlmUphLheZP-oMFjckHpsQ_xccUjEZUqnM9Ww", 3),
                    LeaderboardUser("Scipio Africanus", "Centurion", "36,500 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuB87CB-I5S_KxTwpKRzByWTGtssl_vZX-K8VllKlw4Tpe3k7H5bG0uk9K_E_6_IxosGxruGNd3JmVcoCT0K6IKxvKGGLE_3Wdp3XDmak76M7Uxq-36avBw4lLxhLpBiHNCgPIgzgC6C1aUSLONfn-7t7A25h3WRlXZXRUE6kyVRuA5kCBfM-YlcpEIZrIr9r7dQm1yoQQQLtkhSAfVYBF-zCcX5CqzbjN-0CSL9U2f_A1KK_8CPgYnqJ4p7IouYdoyZSF-qToEEOkI", 4),
                    LeaderboardUser("Player One (You)", "Legionnaire", "32,450 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCu35PuQudqJYVLi7lEKpDtc50DtYXQAZn5eUVBjIFQj9aES6aU6VXuU_syl4_3qAnWfbzS5rtZIqKBIDe60z4iu5ADRBIsDOdx0I2rUw3_yoXQ0Z5N0RO1UNj9fPDMlcjcLOxMo4FRhtvbZEhaW0A2jScU3dKO-K64sj-w01V_RnRQ_AFGi6O-0MzMCs7_c03BVDQUf_d0K9vNf6Edoltv-Svf4AZG8__sQw1QrHJ6JI2DzvBP2KD9lvWhfUOkonrhwLUaquie45k", 5, true),
                    LeaderboardUser("Hiram of Tyre", "Merchant Prince", "29,400 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCU1sMwjXDbJoF1_5zzvShGuEJmeXUMITm6ihEDeJBBPtJEiHC4KfgFxNprpMxdFmckd4fsA_MC3y3je6Ox51oCQkXDc90rHxkHYwgV6Gi6LhDSWo1PzQSbQhSVeHycCCOGPQgOTq-J-rz7mSW1ootfIOoWy7D75amKv1NluldKXzaY1O8dNSfypgDu6hcXT58Yo9N0ajA0MZZZ5nr2qDnxpuQbj656KMl9p68dpFRJV-ImbV69DR3snqZR7YNRHx5XFuzZ8FkeQtc", 6),
                    LeaderboardUser("Nefertari", "Acolyte", "28,100 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuAmbkN6zUyrVDtfqKLHzdhSWkE6RkoEC3W-Q_Kj2W9fpgqiO1SiIshFnIjHM1AbmpG8U8vZYYZq8Wxfvd0uXpuPqhhuyqw4DNC0klyZlgdvL-BzyflmG87U36tOxfDvRg2qKP7AywxnvmGWQUGucpULedNsGNWTtCQGCDlbYqu_acRFVPcjSWqVDV974MNhIKCxHZGPQ-fIrj_LYav3UWlDTORLQ0g8liTqkCk6EWvxPr8w7RIqj8DLSmKvP2SC9VFgTgBTQq62Xw4", 7)
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MarbleWhite)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("leaderboard_screen")
    ) {
        // Segmented Control Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceMedium, shape = RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { selectedTab = "weekly" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == "weekly") DeepRoyalBlue else Color.Transparent,
                    contentColor = if (selectedTab == "weekly") Color.White else OnSurfaceVariant
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Weekly", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { selectedTab = "alltime" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == "alltime") DeepRoyalBlue else Color.Transparent,
                    contentColor = if (selectedTab == "alltime") Color.White else OnSurfaceVariant
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "All-Time", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pantheon Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Pantheon of Heroes",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DeepRoyalBlue,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "\"Fortune favors the bold.\"",
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                color = OnSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
                fontFamily = FontFamily.Serif
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Leaderboard list
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            leaderboardData.forEach { user ->
                val isMe = user.isCurrentUser
                val isRank1 = user.rank == 1
                val isRank2 = user.rank == 2
                val isRank3 = user.rank == 3

                // Dynamic stats overlay
                val finalXp = if (isMe && stats != null) "${stats.xp} XP" else user.xp

                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isMe) 2.dp else 1.dp,
                            color = when {
                                isMe -> DeepRoyalBlue
                                isRank1 -> GoldGlow
                                else -> OutlineVariant.copy(alpha = 0.3f)
                            },
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isMe -> DeepRoyalBlue.copy(alpha = 0.05f)
                            isRank1 -> GoldLeafFixed.copy(alpha = 0.1f)
                            else -> SurfaceLowest
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rank / Medal Icon
                        Box(
                            modifier = Modifier.width(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isRank1 || isRank2 || isRank3) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = "Rank ${user.rank}",
                                    tint = when {
                                        isRank1 -> GoldGlow
                                        isRank2 -> Color(0xFFC0C0C0) // Silver
                                        else -> Terracotta // Bronze
                                    },
                                    modifier = Modifier.size(32.dp)
                                )
                            } else {
                                Text(
                                    text = user.rank.toString(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Avatar
                        Card(
                            shape = CircleShape,
                            modifier = Modifier
                                .size(48.dp)
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        isRank1 -> GoldGlow
                                        else -> OutlineVariant
                                    },
                                    shape = CircleShape
                                )
                        ) {
                            AsyncImage(
                                model = user.imageUrl,
                                contentDescription = user.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Name & Grade
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfaceDark,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = user.title,
                                fontSize = 11.sp,
                                color = if (isMe) DeepRoyalBlue else OnSurfaceVariant,
                                fontWeight = if (isMe) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        // XP points
                        Text(
                            text = finalXp,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepRoyalBlue,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Next Milestone Progress Card
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceLowest)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "NEXT MILESTONE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Terracotta,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Ascend to Centurion",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepRoyalBlue,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "Gain 530 more XP to surpass Scipio Africanus.",
                        fontSize = 12.sp,
                        color = OnSurfaceVariant,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { 0.75f },
                        color = GoldGlow,
                        trackColor = SurfaceHigh,
                        strokeWidth = 6.dp,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "75%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepRoyalBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(88.dp))
    }
}

data class LeaderboardUser(
    val name: String,
    val title: String,
    val xp: String,
    val imageUrl: String,
    val rank: Int,
    val isCurrentUser: Boolean = false
)
