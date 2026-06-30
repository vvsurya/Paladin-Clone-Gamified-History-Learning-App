package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PaladinDao {
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStats(): Flow<UserStats?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    @Query("SELECT * FROM unlocked_figures")
    fun getFigures(): Flow<List<UnlockedFigure>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFigures(figures: List<UnlockedFigure>)

    @Query("UPDATE unlocked_figures SET isUnlocked = :unlocked WHERE id = :id")
    suspend fun unlockFigure(id: String, unlocked: Boolean = true)

    @Query("SELECT * FROM unlocked_collection_items")
    fun getCollectionItems(): Flow<List<UnlockedCollectionItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectionItems(items: List<UnlockedCollectionItem>)

    @Query("UPDATE unlocked_collection_items SET isUnlocked = :unlocked WHERE id = :id")
    suspend fun unlockCollectionItem(id: String, unlocked: Boolean = true)
}
