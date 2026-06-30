package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.example.data.PaladinDatabase
import com.example.data.PaladinRepository
import com.example.ui.components.PaladinBottomNavBar
import com.example.ui.components.PaladinTopAppBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PaladinViewModel
import com.example.viewmodel.PaladinViewModelFactory

sealed class Screen {
    object Map : Screen()
    object Lessons : Screen()
    object Social : Screen()
    object Profile : Screen()
    object Chronicle : Screen()
    data class Quiz(val quizType: String) : Screen()
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Safely check and initialize Firebase fallback if default auto-init is missing
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApplicationId("1:1234567890:android:abc123def456")
                    .setApiKey("dummy_api_key_for_offline_fallback")
                    .setProjectId("paladin-chronicles-fallback")
                    .build()
                FirebaseApp.initializeApp(this, options)
                Log.d("MainActivity", "Firebase initialized with dummy fallback options")
            } else {
                Log.d("MainActivity", "Firebase initialized automatically by Google Services")
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Firebase fallback initialization failed", e)
        }

        // Initialize Room Database & Repository
        val database = PaladinDatabase.getDatabase(this)
        val repository = PaladinRepository(database.paladinDao())

        setContent {
            // Instantiate ViewModel
            val viewModel: PaladinViewModel by viewModels {
                PaladinViewModelFactory(repository)
            }

            val userStats by viewModel.userStats.collectAsState()
            val figures by viewModel.figures.collectAsState()
            val collectionItems by viewModel.collectionItems.collectAsState()
            val currentUser by viewModel.currentUser.collectAsState()
            val authLoading by viewModel.authLoading.collectAsState()
            val authError by viewModel.authError.collectAsState()
            val leaderboardUsers by viewModel.leaderboard.collectAsState()

            var currentScreen by remember { mutableStateOf<Screen>(Screen.Map) }

            // Track active tab string for Bottom Bar
            val activeTab = when (currentScreen) {
                is Screen.Map -> "map"
                is Screen.Lessons -> "lessons"
                is Screen.Social -> "social"
                is Screen.Profile -> "profile"
                else -> ""
            }

            MyApplicationTheme {
                if (currentUser == null) {
                    AuthScreen(
                        onSignIn = { email, password -> viewModel.signInWithEmail(email, password) },
                        onSignUp = { email, password, displayName -> viewModel.signUpWithEmail(email, password, displayName) },
                        onGuestSignIn = { viewModel.signInAnonymously() },
                        isLoading = authLoading,
                        errorMessage = authError
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            // Display top bar on main tabs
                            if (activeTab.isNotEmpty()) {
                                PaladinTopAppBar(
                                    stats = userStats,
                                    onNavigationClick = {
                                        // Set menu click default behavior or change screen
                                        currentScreen = Screen.Profile
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            // Display bottom nav bar on main tabs
                            if (activeTab.isNotEmpty()) {
                                PaladinBottomNavBar(
                                    currentRoute = activeTab,
                                    onTabClick = { route ->
                                        currentScreen = when (route) {
                                            "map" -> Screen.Map
                                            "lessons" -> Screen.Lessons
                                            "social" -> Screen.Social
                                            "profile" -> Screen.Profile
                                            else -> Screen.Map
                                        }
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (val screen = currentScreen) {
                                is Screen.Map -> {
                                    MapScreen(
                                        stats = userStats,
                                        onNodeClick = { nodeId ->
                                            currentScreen = when (nodeId) {
                                                "rome" -> Screen.Quiz("rome")
                                                "cleopatra" -> Screen.Quiz("cleopatra")
                                                "greece" -> Screen.Quiz("mosaic")
                                                else -> Screen.Map
                                            }
                                        },
                                        onDailyChallengeClick = {
                                            currentScreen = Screen.Quiz("mosaic")
                                        }
                                    )
                                }
                                is Screen.Lessons -> {
                                    LessonsScreen(
                                        figures = figures,
                                        onViewChronicle = { figureId ->
                                            currentScreen = Screen.Chronicle
                                        }
                                    )
                                }
                                is Screen.Social -> {
                                    LeaderboardScreen(
                                        stats = userStats,
                                        leaderboardUsers = leaderboardUsers
                                    )
                                }
                                is Screen.Profile -> {
                                    ProfileScreen(
                                        stats = userStats,
                                        collectionItems = collectionItems,
                                        username = currentUser?.displayName ?: "Player One",
                                        onStartCampaign = {
                                            currentScreen = Screen.Map
                                        },
                                        onSignOut = {
                                            viewModel.signOut()
                                        }
                                    )
                                }
                                is Screen.Chronicle -> {
                                    ChronicleScreen(
                                        onBackClick = { currentScreen = Screen.Lessons },
                                        onStartQuiz = { currentScreen = Screen.Quiz("cleopatra") }
                                    )
                                }
                                is Screen.Quiz -> {
                                    QuizScreen(
                                        quizType = screen.quizType,
                                        onQuizComplete = { xpEarned ->
                                            viewModel.addXp(xpEarned)
                                            // Auto increment some user stats for feedback
                                            viewModel.addFlameAndGems(1, 15)
                                            viewModel.incrementGreekLessons()
                                            // Unlock Cleopatra's character after completing her capital quiz!
                                            if (screen.quizType == "cleopatra") {
                                                viewModel.unlockFigure("cleopatra")
                                            }
                                            currentScreen = Screen.Map
                                        },
                                        onCloseClick = {
                                            currentScreen = Screen.Map
                                        }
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

