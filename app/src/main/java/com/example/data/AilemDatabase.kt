package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FamilyEntity::class,
        FamilyMemberEntity::class,
        AvailabilitySlotEntity::class,
        ActivityItemEntity::class,
        ScheduledActivityEntity::class,
        JournalEntryEntity::class,
        ReflectionLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AilemDatabase : RoomDatabase() {
    abstract fun ailemDao(): AilemDao

    companion object {
        @Volatile
        private var INSTANCE: AilemDatabase? = null

        fun getInstance(context: Context): AilemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AilemDatabase::class.java,
                    "ailem_local_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
