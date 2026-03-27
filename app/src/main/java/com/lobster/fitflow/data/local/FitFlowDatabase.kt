package com.lobster.fitflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RoutineEntity::class, SessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FitFlowDatabase : RoomDatabase() {
    
    abstract fun fitFlowDao(): FitFlowDao
    
    companion object {
        @Volatile
        private var INSTANCE: FitFlowDatabase? = null
        
        fun getDatabase(context: Context): FitFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitFlowDatabase::class.java,
                    "fitflow_database"
                )
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
