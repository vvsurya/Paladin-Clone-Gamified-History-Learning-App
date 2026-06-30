package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 2450,
    val badges: Int = 15,
    val streak: Int = 12,
    val currencyFlames: Int = 12,
    val currencyGems: Int = 450,
    val greekLessonsMastered: Int = 4,
    val currentCampaign: String = "Ancient Rome"
)

@Entity(tableName = "unlocked_figures")
data class UnlockedFigure(
    @PrimaryKey val id: String,
    val name: String,
    val title: String,
    val rarity: String, // "LEGENDARY", "EPIC", "RARE", "COMMON"
    val imageUrl: String,
    val isUnlocked: Boolean = false
)

@Entity(tableName = "unlocked_collection_items")
data class UnlockedCollectionItem(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String, // "emoji_events", "account_circle", "token", "lock"
    val isUnlocked: Boolean = false
)
