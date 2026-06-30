package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserStats::class,
        UnlockedFigure::class,
        UnlockedCollectionItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PaladinDatabase : RoomDatabase() {
    abstract fun paladinDao(): PaladinDao

    companion object {
        @Volatile
        private var INSTANCE: PaladinDatabase? = null

        fun getDatabase(context: Context): PaladinDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PaladinDatabase::class.java,
                    "paladin_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
