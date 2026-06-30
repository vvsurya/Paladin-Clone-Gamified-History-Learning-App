package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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
import com.example.ui.components.TactileButton
import com.example.ui.theme.*

@Composable
fun QuizScreen(
    quizType: String, // "rome" (Hannibal), "cleopatra" (Alexandria), "mosaic" ( Hastings Match)
    onQuizComplete: (Int) -> Unit, // Awards XP
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOptionIndex by remember { mutableStateOf(-1) }
    var hasCheckedAnswer by remember { mutableStateOf(false) }
    var isAnswerCorrect by remember { mutableStateOf(false) }
    var showFeedbackDrawer by remember { mutableStateOf(false) }

    // Mosaic Match State
    var selectedEventId by remember { mutableStateOf<String?>(null) }
    var selectedYearId by remember { mutableStateOf<Int?>(null) }
    val matchedPairs = remember { mutableStateMapOf<String, Int>() } // EventId -> Year

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MarbleWhite)
            .testTag("quiz_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Quiz Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .background(MarbleWhite)
                    .border(width = 1.dp, color = OutlineVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onCloseClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = OnSurfaceDark
                    )
                }

                // Progress Indicator bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .height(8.dp)
                        .background(SurfaceHigh, shape = RoundedCornerShape(4.dp))
                ) {
                    val progressValue = when (quizType) {
                        "rome" -> 0.33f
                        "cleopatra" -> 0.66f
                        else -> 1.0f
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressValue)
                            .fillMaxHeight()
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    colors = listOf(GoldGlow, GoldLeafFixed)
                                ),
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }

                Text(
                    text = "12 🔥",
                    color = Terracotta,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }

            // Main Contents Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (quizType == "rome") {
                    // Hannibal Alps Quiz
                    HannibalQuizLayout(
                        selectedOptionIndex = selectedOptionIndex,
                        isAnswerCorrect = isAnswerCorrect,
                        hasCheckedAnswer = hasCheckedAnswer,
                        onOptionSelected = {
                            if (!hasCheckedAnswer) {
                                selectedOptionIndex = it
                            }
                        }
                    )
                } else if (quizType == "cleopatra") {
                    // Alexandria Capital Quiz
                    CleopatraQuizLayout(
                        selectedOptionIndex = selectedOptionIndex,
                        isAnswerCorrect = isAnswerCorrect,
                        hasCheckedAnswer = hasCheckedAnswer,
                        onOptionSelected = {
                            if (!hasCheckedAnswer) {
                                selectedOptionIndex = it
                            }
                        }
                    )
                } else {
                    // Chronological Match Quiz (Hastings)
                    ChronologicalMatchLayout(
                        selectedEventId = selectedEventId,
                        selectedYearId = selectedYearId,
                        matchedPairs = matchedPairs,
                        onEventSelect = {
                            if (!hasCheckedAnswer) {
                                selectedEventId = it
                                // Auto-link if year is also selected
                                val activeYear = selectedYearId
                                if (activeYear != null) {
                                    matchedPairs[it] = activeYear
                                    selectedEventId = null
                                    selectedYearId = null
                                }
                            }
                        },
                        onYearSelect = {
                            if (!hasCheckedAnswer) {
                                selectedYearId = it
                                // Auto-link if event is also selected
                                val activeEvent = selectedEventId
                                if (activeEvent != null) {
                                    matchedPairs[activeEvent] = it
                                    selectedEventId = null
                                    selectedYearId = null
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(110.dp)) // padding for absolute check button bottom spacing
            }
        }

        // Absolute bottom check bar area
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(1.dp, OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(SurfaceLowest)
                .navigationBarsPadding()
                .padding(20.dp),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onCloseClick,
                    enabled = !hasCheckedAnswer
                ) {
                    Text(
                        text = "SKIP",
                        color = if (hasCheckedAnswer) OnSurfaceVariant.copy(alpha = 0.4f) else DeepRoyalBlue,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                val canCheck = when (quizType) {
                    "rome", "cleopatra" -> selectedOptionIndex != -1
                    else -> matchedPairs.size == 4
                }

                TactileButton(
                    onClick = {
                        if (!hasCheckedAnswer) {
                            hasCheckedAnswer = true
                            if (quizType == "rome") {
                                isAnswerCorrect = (selectedOptionIndex == 1) // "Hannibal"
                            } else if (quizType == "cleopatra") {
                                isAnswerCorrect = (selectedOptionIndex == 1) // "Alexandria"
                            } else {
                                // Mosaic checks matching:
                                // Hastings -> 1066
                                // Constantinople -> 1453
                                // Rome -> 410
                                // Pompeii -> 1748
                                isAnswerCorrect = (
                                    matchedPairs["hastings"] == 1066 &&
                                    matchedPairs["constantinople"] == 1453 &&
                                    matchedPairs["rome"] == 410 &&
                                    matchedPairs["pompeii"] == 1748
                                )
                            }
                            showFeedbackDrawer = true
                        } else {
                            val xpEarned = if (isAnswerCorrect) 20 else 5
                            onQuizComplete(xpEarned)
                        }
                    },
                    backgroundColor = if (canCheck) DeepRoyalBlue else Color(0xFFC6C5D4),
                    shadowColor = if (canCheck) Color(0xFF000333) else Color(0xFF9E9EAE),
                    enabled = canCheck,
                    modifier = Modifier.width(200.dp)
                ) {
                    Text(
                        text = if (hasCheckedAnswer) "CONTINUE" else "CHECK",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }

        // Feedback bottom drawer/modal dialog
        if (showFeedbackDrawer) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable { showFeedbackDrawer = false }
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .border(1.dp, OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(24.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        color = if (isAnswerCorrect) Color(0xFFD1FAE5) else Color(0xFFFFDAD6),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAnswerCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (isAnswerCorrect) Color(0xFF059669) else Terracotta,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = if (isAnswerCorrect) "Correct!" else "Incorrect",
                                    color = if (isAnswerCorrect) Color(0xFF059669) else Terracotta,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )

                                Text(
                                    text = when (quizType) {
                                        "rome" -> "Hannibal Barca of Carthage famously crossed the Alps in 218 BC during the Second Punic War with an army of 38,000 infantry, 8,000 cavalry, and 37 elephants."
                                        "cleopatra" -> "Alexandria was founded by Alexander the Great in 331 BC and served as the capital of the Ptolemaic Kingdom of Egypt for nearly three centuries."
                                        else -> "Matches completed successfully! Hastings occurred in 1066, Fall of Constantinople in 1453, Sack of Rome in 410, and Pompeii discovery in 1748."
                                    },
                                    color = OnSurfaceVariant,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        TactileButton(
                            onClick = {
                                showFeedbackDrawer = false
                                val xpEarned = if (isAnswerCorrect) 20 else 5
                                onQuizComplete(xpEarned)
                            },
                            backgroundColor = if (isAnswerCorrect) Color(0xFF10B981) else Terracotta,
                            shadowColor = if (isAnswerCorrect) Color(0xFF047857) else Color(0xFF7A1E00),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "CONTINUE",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HannibalQuizLayout(
    selectedOptionIndex: Int,
    isAnswerCorrect: Boolean,
    hasCheckedAnswer: Boolean,
    onOptionSelected: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.padding(bottom = 16.dp)) {
            // Rounded epic avatar of Hannibal
            Card(
                shape = CircleShape,
                modifier = Modifier
                    .size(180.dp)
                    .border(4.dp, SurfaceHigh, CircleShape),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCkk7_gxnVfvOw0hd3EBMGzPD0es3v7KIdJeMhWkcpQvIdZkRsGpD2mekhcWhvOv2wnd49bgNWnU4qTgSDiB197sDxHokvSg2wS0K1lNVm0X7Ptlh2yg3-xf-uuOlEoytndqxQo5TTSOF5VM0r4jkHdfIvkx9aiMC52QNen2-Ng1Wun8M9bEBnPbKzvcRcT2JzvcGIZnQjP15BGPgzJTglyXNM-CA_F6MRvz1Tp44RDeY7G6oU2zKmw3eJOB3FdP-BytEQ1o6vRyhU",
                    contentDescription = "Hannibal",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Surface(
                color = GoldLeafFixed,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 8.dp)
            ) {
                Text(
                    text = "LEGENDARY LEADER",
                    color = GoldLeaf,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontFamily = FontFamily.SansSerif
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Which legendary leader crossed the Alps with elephants?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceDark,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.padding(horizontal = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        val options = listOf("Julius Caesar", "Hannibal", "Alexander the Great")
        options.forEachIndexed { index, option ->
            val isSelected = selectedOptionIndex == index
            val isOptionCorrect = index == 1

            val optionColor = when {
                isSelected && hasCheckedAnswer && isAnswerCorrect -> Color(0xFFD1FAE5) // Green
                isSelected && hasCheckedAnswer && !isAnswerCorrect -> Color(0xFFFFDAD6) // Red
                isSelected -> DeepRoyalBlue.copy(alpha = 0.05f)
                else -> SurfaceLowest
            }

            val borderColor = when {
                isSelected && hasCheckedAnswer && isAnswerCorrect -> Color(0xFF10B981)
                isSelected && hasCheckedAnswer && !isAnswerCorrect -> Terracotta
                isSelected -> DeepRoyalBlue
                else -> OutlineVariant.copy(alpha = 0.5f)
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = optionColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onOptionSelected(index) }
                    .border(2.dp, borderColor, RoundedCornerShape(16.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (isSelected) DeepRoyalBlue else SurfaceHigh,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            color = if (isSelected) Color.White else OnSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = option,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) DeepRoyalBlue else OnSurfaceDark,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
    }
}

@Composable
fun CleopatraQuizLayout(
    selectedOptionIndex: Int,
    isAnswerCorrect: Boolean,
    hasCheckedAnswer: Boolean,
    onOptionSelected: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "QUESTION 2 OF 5",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurfaceVariant,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "40% Complete",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GoldLeaf
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Where was the capital of Cleopatra's kingdom located?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceDark,
            fontFamily = FontFamily.Serif,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Text(
            text = "Think back to the Ptolemaic legacy in the Mediterranean.",
            fontSize = 14.sp,
            color = OnSurfaceVariant,
            fontFamily = FontFamily.SansSerif,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(top = 4.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Alexandria lighthouse background illustration
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .border(1.dp, OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCgMMV4C4XiwAOevXP0sBQte13Pr_iXpkZ1Bfz6flN48QdL1y_VcpjyZgpDjnwiJclaFK5YD6T9zPfxbJ_Ij_2Hr6wyjlsU0kgYO7rQKvGmOg9wsr_kwonP0auUsi-aKHs_xMjqwHCviFhAfeUNnhJuQ84PGnWDtcBKJoxp6B48O5qTnY4V91Ua4Rx16zEBYvQFRKFbqs5BqwxNdzPiS9SaA-UPGuIDIYyPfeNgzb4TQKwXeCgNRmzCGMyxprsPSeQPXExL6MbZBvA",
                    contentDescription = "Lighthouse of Alexandria",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    color = DeepRoyalBlue,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Text(
                        text = "HISTORICAL CONTEXT",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val options = listOf("Rome", "Alexandria", "Athens", "Carthage")
        val letters = listOf("A", "B", "C", "D")

        options.forEachIndexed { index, option ->
            val isSelected = selectedOptionIndex == index

            val optionColor = when {
                isSelected && hasCheckedAnswer && isAnswerCorrect -> Color(0xFFD1FAE5) // Green
                isSelected && hasCheckedAnswer && !isAnswerCorrect -> Color(0xFFFFDAD6) // Red
                isSelected -> DeepRoyalBlue.copy(alpha = 0.05f)
                else -> SurfaceLowest
            }

            val borderColor = when {
                isSelected && hasCheckedAnswer && isAnswerCorrect -> Color(0xFF10B981)
                isSelected && hasCheckedAnswer && !isAnswerCorrect -> Terracotta
                isSelected -> DeepRoyalBlue
                else -> OutlineVariant.copy(alpha = 0.5f)
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = optionColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onOptionSelected(index) }
                    .border(2.dp, borderColor, RoundedCornerShape(16.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (isSelected) DeepRoyalBlue else SurfaceHigh,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letters[index],
                            color = if (isSelected) Color.White else OnSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = option,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) DeepRoyalBlue else OnSurfaceDark,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
    }
}

@Composable
fun ChronologicalMatchLayout(
    selectedEventId: String?,
    selectedYearId: Int?,
    matchedPairs: Map<String, Int>,
    onEventSelect: (String) -> Unit,
    onYearSelect: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Chronological Mosaic",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DeepRoyalBlue,
            fontFamily = FontFamily.Serif
        )
        Text(
            text = "Match the historical event to its year.",
            fontSize = 14.sp,
            color = OnSurfaceVariant,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Events Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "HISTORICAL EVENTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurfaceVariant,
                    letterSpacing = 1.5.sp
                )

                val events = listOf(
                    MatchEvent("hastings", "Battle of Hastings"),
                    MatchEvent("constantinople", "Fall of Constantinople"),
                    MatchEvent("rome", "Sack of Rome"),
                    MatchEvent("pompeii", "Discovery of Pompeii")
                )

                events.forEach { event ->
                    val isMatched = matchedPairs.containsKey(event.id)
                    val isSelected = selectedEventId == event.id

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isMatched -> DeepRoyalBlue.copy(alpha = 0.08f)
                                isSelected -> DeepRoyalBlue.copy(alpha = 0.05f)
                                else -> SurfaceLowest
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clickable(enabled = !isMatched) { onEventSelect(event.id) }
                            .border(
                                width = if (isSelected || isMatched) 2.dp else 1.dp,
                                color = if (isSelected || isMatched) DeepRoyalBlue else OutlineVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected || isMatched) 2.dp else 1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = event.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMatched || isSelected) DeepRoyalBlue else OnSurfaceDark,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(end = 24.dp)
                            )

                            if (isMatched) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = DeepRoyalBlue,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }

            // Years Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "EPOCH YEARS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurfaceVariant,
                    letterSpacing = 1.5.sp
                )

                val years = listOf(1453, 410, 1066, 1748)

                years.forEach { year ->
                    val isMatched = matchedPairs.values.contains(year)
                    val isSelected = selectedYearId == year

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isMatched -> DeepRoyalBlue.copy(alpha = 0.08f)
                                isSelected -> DeepRoyalBlue.copy(alpha = 0.05f)
                                else -> SurfaceLowest
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clickable(enabled = !isMatched) { onYearSelect(year) }
                            .border(
                                width = if (isSelected || isMatched) 2.dp else 1.dp,
                                color = if (isSelected || isMatched) DeepRoyalBlue else OutlineVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected || isMatched) 2.dp else 1.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = year.toString(),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMatched || isSelected) DeepRoyalBlue else OnSurfaceDark,
                                    fontFamily = FontFamily.Serif
                                )
                                if (isMatched) {
                                    Text(
                                        text = "Matched",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepRoyalBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class MatchEvent(val id: String, val label: String)
