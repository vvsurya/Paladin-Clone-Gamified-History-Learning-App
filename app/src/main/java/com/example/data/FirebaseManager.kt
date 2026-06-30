package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task
import com.example.ui.screens.LeaderboardUser

// Extension to await Tasks safely without play-services-coroutines dependency
suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            continuation.resume(task.result)
        } else {
            continuation.resumeWithException(task.exception ?: RuntimeException("Task failed"))
        }
    }
}

data class UserProgressData(
    val stats: UserStats,
    val unlockedFigures: List<String>,
    val unlockedCollectionItems: List<String>,
    val displayName: String
)

data class ChronicleUser(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val isAnonymous: Boolean
)

class FirebaseManager private constructor() {

    companion object {
        private const val TAG = "FirebaseManager"
        
        @Volatile
        private var instance: FirebaseManager? = null

        fun getInstance(): FirebaseManager {
            return instance ?: synchronized(this) {
                instance ?: FirebaseManager().also { instance = it }
            }
        }
    }

    private val isMockMode: Boolean by lazy {
        try {
            val app = com.google.firebase.FirebaseApp.getInstance()
            val apiKey = app.options.apiKey
            apiKey == "dummy_api_key_for_offline_fallback" || apiKey.isNullOrEmpty() || apiKey.contains("dummy")
        } catch (e: Exception) {
            true
        }
    }

    private val auth by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    private val db by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    private val _currentUserState = MutableStateFlow<ChronicleUser?>(null)
    val currentUserState: StateFlow<ChronicleUser?> = _currentUserState

    init {
        if (!isMockMode) {
            try {
                auth?.addAuthStateListener { firebaseAuth ->
                    val firebaseUser = firebaseAuth.currentUser
                    _currentUserState.value = firebaseUser?.let {
                        ChronicleUser(
                            uid = it.uid,
                            displayName = it.displayName,
                            email = it.email,
                            isAnonymous = it.isAnonymous
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error setting auth state listener", e)
            }
        }
    }

    val currentUser: ChronicleUser?
        get() = _currentUserState.value

    fun signOut() {
        if (isMockMode) {
            _currentUserState.value = null
        } else {
            try {
                auth?.signOut()
            } catch (e: Exception) {
                _currentUserState.value = null
            }
        }
    }

    suspend fun signInAnonymously(): ChronicleUser {
        if (isMockMode) {
            kotlinx.coroutines.delay(500)
            val user = ChronicleUser("mock_guest_uid", "Guest Hero", null, true)
            _currentUserState.value = user
            return user
        }
        val currentAuth = auth ?: throw RuntimeException("Firebase Auth not available")
        val result = currentAuth.signInAnonymously().awaitResult()
        val firebaseUser = result.user ?: throw RuntimeException("Anonymous sign in returned null user")
        return ChronicleUser(
            uid = firebaseUser.uid,
            displayName = firebaseUser.displayName,
            email = firebaseUser.email,
            isAnonymous = firebaseUser.isAnonymous
        )
    }

    suspend fun signUpWithEmail(email: String, password: String, displayName: String): ChronicleUser {
        if (isMockMode) {
            kotlinx.coroutines.delay(800)
            val user = ChronicleUser("mock_user_${System.currentTimeMillis()}", displayName, email, false)
            _currentUserState.value = user
            return user
        }
        val currentAuth = auth ?: throw RuntimeException("Firebase Auth not available")
        val result = currentAuth.createUserWithEmailAndPassword(email, password).awaitResult()
        val user = result.user ?: throw RuntimeException("Sign up returned null user")
        
        // Update profile display name
        val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
            this.displayName = displayName
        }
        user.updateProfile(profileUpdates).awaitResult()
        
        return ChronicleUser(
            uid = user.uid,
            displayName = displayName,
            email = user.email,
            isAnonymous = user.isAnonymous
        )
    }

    suspend fun signInWithEmail(email: String, password: String): ChronicleUser {
        if (isMockMode) {
            kotlinx.coroutines.delay(600)
            val displayName = email.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            val user = ChronicleUser("mock_user_123", displayName, email, false)
            _currentUserState.value = user
            return user
        }
        val currentAuth = auth ?: throw RuntimeException("Firebase Auth not available")
        val result = currentAuth.signInWithEmailAndPassword(email, password).awaitResult()
        val user = result.user ?: throw RuntimeException("Sign in returned null user")
        return ChronicleUser(
            uid = user.uid,
            displayName = user.displayName,
            email = user.email,
            isAnonymous = user.isAnonymous
        )
    }

    suspend fun saveUserProgress(
        uid: String,
        stats: UserStats,
        unlockedFigures: List<String>,
        unlockedItems: List<String>,
        displayName: String
    ) {
        if (isMockMode) return
        val currentDb = db ?: return
        
        val progressMap = hashMapOf(
            "stats" to hashMapOf(
                "xp" to stats.xp,
                "badges" to stats.badges,
                "streak" to stats.streak,
                "currencyFlames" to stats.currencyFlames,
                "currencyGems" to stats.currencyGems,
                "greekLessonsMastered" to stats.greekLessonsMastered,
                "currentCampaign" to stats.currentCampaign
            ),
            "unlockedFigures" to unlockedFigures,
            "unlockedCollectionItems" to unlockedItems,
            "displayName" to displayName,
            "updatedAt" to com.google.firebase.Timestamp.now()
        )

        currentDb.collection("users").document(uid)
            .set(progressMap, SetOptions.merge())
            .awaitResult()

        // Also update leaderboard entry asynchronously
        updateLeaderboardEntry(uid, displayName, stats.xp)
    }

    suspend fun loadUserProgress(uid: String): UserProgressData? {
        if (isMockMode) return null
        val currentDb = db ?: return null
        val doc = currentDb.collection("users").document(uid).get().awaitResult()
        if (!doc.exists()) return null

        val statsMap = doc.get("stats") as? Map<String, Any> ?: return null
        val unlockedFigures = doc.get("unlockedFigures") as? List<String> ?: emptyList()
        val unlockedCollectionItems = doc.get("unlockedCollectionItems") as? List<String> ?: emptyList()
        val displayName = doc.getString("displayName") ?: "Anonymous Hero"

        val stats = UserStats(
            id = 1,
            xp = (statsMap["xp"] as? Long)?.toInt() ?: 0,
            badges = (statsMap["badges"] as? Long)?.toInt() ?: 0,
            streak = (statsMap["streak"] as? Long)?.toInt() ?: 0,
            currencyFlames = (statsMap["currencyFlames"] as? Long)?.toInt() ?: 0,
            currencyGems = (statsMap["currencyGems"] as? Long)?.toInt() ?: 0,
            greekLessonsMastered = (statsMap["greekLessonsMastered"] as? Long)?.toInt() ?: 0,
            currentCampaign = statsMap["currentCampaign"] as? String ?: "Ancient Rome"
        )

        return UserProgressData(
            stats = stats,
            unlockedFigures = unlockedFigures,
            unlockedCollectionItems = unlockedCollectionItems,
            displayName = displayName
        )
    }

    private suspend fun updateLeaderboardEntry(uid: String, displayName: String, xp: Int) {
        if (isMockMode) return
        val currentDb = db ?: return
        val leaderboardMap = hashMapOf(
            "uid" to uid,
            "displayName" to displayName,
            "xp" to xp,
            "title" to when {
                xp > 10000 -> "Philosopher King"
                xp > 5000 -> "Strategos"
                xp > 2000 -> "Archivist"
                xp > 1000 -> "Centurion"
                else -> "Legionnaire"
            },
            "imageUrl" to "https://lh3.googleusercontent.com/aida-public/AB6AXuCu35PuQudqJYVLi7lEKpDtc50DtYXQAZn5eUVBjIFQj9aES6aU6VXuU_syl4_3qAnWfbzS5rtZIqKBIDe60z4iu5ADRBIsDOdx0I2rUw3_yoXQ0Z5N0RO1UNj9fPDMlcjcLOxMo4FRhtvbZEhaW0A2jScU3dKO-K64sj-w01V_RnRQ_AFGi6O-0MzMCs7_c03BVDQUf_d0K9vNf6Edoltv-Svf4AZG8__sQw1QrHJ6JI2DzvBP2KD9lvWhfUOkonrhwLUaquie45k",
            "updatedAt" to com.google.firebase.Timestamp.now()
        )

        currentDb.collection("leaderboard").document(uid)
            .set(leaderboardMap, SetOptions.merge())
            .awaitResult()
    }

    suspend fun getLeaderboard(): List<LeaderboardUser> {
        val results = mutableListOf<LeaderboardUser>()
        if (!isMockMode) {
            val currentDb = db
            if (currentDb != null) {
                try {
                    val snapshot = currentDb.collection("leaderboard")
                        .orderBy("xp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                        .limit(20)
                        .get()
                        .awaitResult()

                    var rank = 1
                    for (doc in snapshot.documents) {
                        val uid = doc.getString("uid") ?: ""
                        val name = doc.getString("displayName") ?: "Anonymous"
                        val xpNum = doc.getLong("xp")?.toInt() ?: 0
                        val title = doc.getString("title") ?: "Legionnaire"
                        val imageUrl = doc.getString("imageUrl") ?: "https://lh3.googleusercontent.com/aida-public/AB6AXuCu35PuQudqJYVLi7lEKpDtc50DtYXQAZn5eUVBjIFQj9aES6aU6VXuU_syl4_3qAnWfbzS5rtZIqKBIDe60z4iu5ADRBIsDOdx0I2rUw3_yoXQ0Z5N0RO1UNj9fPDMlcjcLOxMo4FRhtvbZEhaW0A2jScU3dKO-K64sj-w01V_RnRQ_AFGi6O-0MzMCs7_c03BVDQUf_d0K9vNf6Edoltv-Svf4AZG8__sQw1QrHJ6JI2DzvBP2KD9lvWhfUOkonrhwLUaquie45k"
                        val isMe = (uid == currentUser?.uid)

                        results.add(
                            LeaderboardUser(
                                name = name,
                                title = title,
                                xp = String.format("%,d XP", xpNum),
                                imageUrl = imageUrl,
                                rank = rank,
                                isCurrentUser = isMe
                            )
                        )
                        rank++
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error fetching live leaderboard, falling back to mock: ${e.message}")
                }
            }
        }

        // If leaderboard is empty, seed with some dummy heroes
        if (results.isEmpty()) {
            val mockEntries = listOf(
                LeaderboardUser("Marcus Aurelius", "Philosopher King", "12,450 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuAiN5zugCgzSztHycRz3_H_9Bpu62tQ6Me0kshGrJeGl_NcLwvLbH7kOZvkueZIsjRUN_PM_0V7l2NVYpSIchJP8M12kVIBY25mheVhvc1XrE5Mc65UPBZcmnDzk_3be7sKsmcVvazA-_qhb5zDzsM8wgZFQozjWqxKBGAhTJNLlbykB1fGmr2ob8JlccwNL2-LZNTBp61Myl_q4KyEDP7QZ57hj8JIVtkynA67nKQjf4S_cfH7VfCqiyYMLTiLX8OOEDu3JqDTYGg", 1),
                LeaderboardUser("Gorgo of Sparta", "Strategos", "11,200 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCOEdKW0pehCoFMG6EX634W4pSwKoSZUda0ibGozzSbK8pbO3mxFn4zqLrEy4L9qLxRA3w_l7jqGytnTmIiWP9AEr3WWUf2uWGJc0W5kN2frzo_251EyRI2h1JU22spZwjd3eF8hnK8ln_2XlgQqoNd24M0QtyQMYMhhfqrM2f5ft8vkd_GwuoiAOyVRtSTfFTGGuRP6dJQ999fvFBiJW6J021pIaNlGzCNNZZIXGhOoAsAV9ABgSPny-_3sd5iDJhtWlECDyNc2L4", 2),
                LeaderboardUser("Hypatia", "Archivist", "9,800 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuBI5cHRyoIqpQBXGKuj_GqsAaAPNdLbtnB3rAOcf5yv5UAxXIskek-7mACpot53npUgjeH-g658s-r0hL7E_z7uwwDDNkoE3J5NZJLzC_PYhz-4_Z8amEW24sd52TJK5-xY4udAQW_ZWiMbOjri9AG3xp4JHPunwt2iDJyFXBPL-6TaeqgphYeU4hutWGa6lTme0VFuC6Fma-zkknlVJKWDG2Dy4w5olZAQERioNWIlmUphLheZP-oMFjckHpsQ_xccUjEZUqnM9Ww", 3),
                LeaderboardUser("Scipio Africanus", "Centurion", "8,450 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuB87CB-I5S_KxTwpKRzByWTGtssl_vZX-K8VllKlw4Tpe3k7H5bG0uk9K_E_6_IxosGxruGNd3JmVcoCT0K6IKxvKGGLE_3Wdp3XDmak76M7Uxq-36avBw4lLxhLpBiHNCgPIgzgC6C1aUSLONfn-7t7A25h3WRlXZXRUE6kyVRuA5kCBfM-YlcpEIZrIr9r7dQm1yoQQQLtkhSAfVYBF-zCcX5CqzbjN-0CSL9U2f_A1KK_8CPgYnqJ4p7IouYdoyZSF-qToEEOkI", 4)
            )
            
            // Add current user to leaderboard if exists
            val activeUser = currentUser
            if (activeUser != null) {
                val myXp = 2450 // base
                val finalUserList = mockEntries.toMutableList()
                finalUserList.add(
                    LeaderboardUser(
                        name = activeUser.displayName ?: "Player One (You)",
                        title = "Centurion",
                        xp = String.format("%,d XP", myXp),
                        imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCu35PuQudqJYVLi7lEKpDtc50DtYXQAZn5eUVBjIFQj9aES6aU6VXuU_syl4_3qAnWfbzS5rtZIqKBIDe60z4iu5ADRBIsDOdx0I2rUw3_yoXQ0Z5N0RO1UNj9fPDMlcjcLOxMo4FRhtvbZEhaW0A2jScU3dKO-K64sj-w01V_RnRQ_AFGi6O-0MzMCs7_c03BVDQUf_d0K9vNf6Edoltv-Svf4AZG8__sQw1QrHJ6JI2DzvBP2KD9lvWhfUOkonrhwLUaquie45k",
                        rank = 5,
                        isCurrentUser = true
                    )
                )
                finalUserList.add(LeaderboardUser("Hiram of Tyre", "Merchant Prince", "7,100 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuCU1sMwjXDbJoF1_5zzvShGuEJmeXUMITm6ihEDeJBBPtJEiHC4KfgFxNprpMxdFmckd4fsA_MC3y3je6Ox51oCQkXDc90rHxkHYwgV6Gi6LhDSWo1PzQSbQhSVeHycCCOGPQgOTq-J-rz7mSW1ootfIOoWy7D75amKv1NluldKXzaY1O8dNSfypgDu6hcXT58Yo9N0ajA0MZZZ5nr2qDnxpuQbj656KMl9p68dpFRJV-ImbV69DR3snqZR7YNRHx5XFuzZ8FkeQtc", 6))
                finalUserList.add(LeaderboardUser("Nefertari", "Acolyte", "6,550 XP", "https://lh3.googleusercontent.com/aida-public/AB6AXuAmbkN6zUyrVDtfqKLHzdhSWkE6RkoEC3W-Q_Kj2W9fpgqiO1SiIshFnIjHM1AbmpG8U8vZYYZq8Wxfvd0uXpuPqhhuyqw4DNC0klyZlgdvL-BzyflmG87U36tOxfDvRg2qKP7AywxnvmGWQUGucpULedNsGNWTtCQGCDlbYqu_acRFVPcjSWqVDV974MNhIKCxHZGPQ-fIrj_LYav3UWlDTORLQ0g8liTqkCk6EWvxPr8w7RIqj8DLSmKvP2SC9VFgTgBTQq62Xw4", 7))
                return finalUserList.sortedByDescending { it.xp.replace(",", "").replace(" XP", "").toIntOrNull() ?: 0 }.mapIndexed { index, user ->
                    user.copy(rank = index + 1)
                }
            }
            return mockEntries
        }

        return results
    }
}
