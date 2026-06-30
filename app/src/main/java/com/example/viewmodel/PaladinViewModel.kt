package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.screens.LeaderboardUser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PaladinViewModel(private val repository: PaladinRepository) : ViewModel() {

    private val firebaseManager = FirebaseManager.getInstance()
    val currentUser = firebaseManager.currentUserState

    val authLoading = MutableStateFlow(false)
    val authError = MutableStateFlow<String?>(null)
    val leaderboard = MutableStateFlow<List<LeaderboardUser>>(emptyList())

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
        }

        // Initialize and refresh leaderboard
        refreshLeaderboard()

        // Sync from Firestore on log in
        viewModelScope.launch {
            currentUser.collectLatest { user ->
                if (user != null) {
                    syncFromFirestore()
                    refreshLeaderboard()
                }
            }
        }

        // Auto-save local updates to Firestore in real time
        viewModelScope.launch {
            combine(repository.userStats, repository.figures, repository.collectionItems) { stats, figs, items ->
                Triple(stats, figs, items)
            }.collectLatest { (stats, figs, items) ->
                val user = currentUser.value
                if (user != null && stats != null) {
                    try {
                        firebaseManager.saveUserProgress(
                            uid = user.uid,
                            stats = stats,
                            unlockedFigures = figs.filter { it.isUnlocked }.map { it.id },
                            unlockedItems = items.filter { it.isUnlocked }.map { it.id },
                            displayName = user.displayName ?: "Player One (You)"
                        )
                    } catch (e: Exception) {
                        Log.e("PaladinViewModel", "Auto-save failed: ${e.message}")
                    }
                }
            }
        }
    }

    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val figures: StateFlow<List<UnlockedFigure>> = repository.figures
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val collectionItems: StateFlow<List<UnlockedCollectionItem>> = repository.collectionItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addXp(amount: Int) {
        viewModelScope.launch {
            val current = userStats.value ?: UserStats()
            val newXp = current.xp + amount
            // If user crossed milestone, increment badges
            val currentMilestoneIndex = current.xp / 1000
            val newMilestoneIndex = newXp / 1000
            val extraBadges = if (newMilestoneIndex > currentMilestoneIndex) {
                newMilestoneIndex - currentMilestoneIndex
            } else 0

            repository.saveUserStats(
                current.copy(
                    xp = newXp,
                    badges = current.badges + extraBadges
                )
            )
        }
    }

    fun addFlameAndGems(flames: Int, gems: Int) {
        viewModelScope.launch {
            val current = userStats.value ?: UserStats()
            repository.saveUserStats(
                current.copy(
                    streak = current.streak + flames,
                    currencyFlames = current.currencyFlames + flames,
                    currencyGems = current.currencyGems + gems
                )
            )
        }
    }

    fun incrementGreekLessons() {
        viewModelScope.launch {
            val current = userStats.value ?: UserStats()
            if (current.greekLessonsMastered < 10) {
                repository.saveUserStats(
                    current.copy(
                        greekLessonsMastered = current.greekLessonsMastered + 1
                    )
                )
            }
        }
    }

    fun unlockFigure(id: String) {
        viewModelScope.launch {
            repository.unlockFigure(id)
        }
    }

    fun unlockItem(id: String) {
        viewModelScope.launch {
            repository.unlockCollectionItem(id)
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            authLoading.value = true
            authError.value = null
            try {
                firebaseManager.signInWithEmail(email, password)
            } catch (e: Exception) {
                authError.value = e.localizedMessage ?: "Sign in failed"
            } finally {
                authLoading.value = false
            }
        }
    }

    fun signUpWithEmail(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            authLoading.value = true
            authError.value = null
            try {
                firebaseManager.signUpWithEmail(email, password, displayName)
            } catch (e: Exception) {
                authError.value = e.localizedMessage ?: "Sign up failed"
            } finally {
                authLoading.value = false
            }
        }
    }

    fun signInAnonymously() {
        viewModelScope.launch {
            authLoading.value = true
            authError.value = null
            try {
                firebaseManager.signInAnonymously()
            } catch (e: Exception) {
                authError.value = e.localizedMessage ?: "Guest login failed"
            } finally {
                authLoading.value = false
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            firebaseManager.signOut()
            authError.value = null
        }
    }

    fun refreshLeaderboard() {
        viewModelScope.launch {
            try {
                leaderboard.value = firebaseManager.getLeaderboard()
            } catch (e: Exception) {
                Log.e("PaladinViewModel", "Failed to load leaderboard: ${e.message}")
            }
        }
    }

    fun syncFromFirestore() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            try {
                val cloudProgress = firebaseManager.loadUserProgress(user.uid)
                if (cloudProgress != null) {
                    // Update local Room database from Firestore
                    repository.saveUserStats(cloudProgress.stats)
                    
                    val currentFigures = repository.figures.firstOrNull() ?: emptyList()
                    val updatedFigures = currentFigures.map { fig ->
                        fig.copy(isUnlocked = cloudProgress.unlockedFigures.contains(fig.id))
                    }
                    repository.saveFigures(updatedFigures)

                    val currentItems = repository.collectionItems.firstOrNull() ?: emptyList()
                    val updatedItems = currentItems.map { item ->
                        item.copy(isUnlocked = cloudProgress.unlockedCollectionItems.contains(item.id))
                    }
                    repository.saveCollectionItems(updatedItems)
                    
                    Log.d("PaladinViewModel", "Successfully loaded progress from Firestore")
                } else {
                    // No cloud data, upload local data to seed the cloud
                    val stats = userStats.value ?: UserStats()
                    val figs = figures.value.filter { it.isUnlocked }.map { it.id }
                    val items = collectionItems.value.filter { it.isUnlocked }.map { it.id }
                    firebaseManager.saveUserProgress(
                        uid = user.uid,
                        stats = stats,
                        unlockedFigures = figs,
                        unlockedItems = items,
                        displayName = user.displayName ?: "Player One (You)"
                    )
                    Log.d("PaladinViewModel", "Seeded Firestore with local progress")
                }
            } catch (e: Exception) {
                Log.e("PaladinViewModel", "Error syncing from Firestore: ${e.message}")
            }
        }
    }
}

class PaladinViewModelFactory(private val repository: PaladinRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaladinViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PaladinViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
