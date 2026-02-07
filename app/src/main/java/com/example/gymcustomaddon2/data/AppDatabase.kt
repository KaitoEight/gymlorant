package com.example.gymcustomaddon2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// TĂNG VERSION LÊN 3 (hoặc cao hơn số cũ của bạn)
@Database(
    entities = [ExerciseEntity::class, WorkoutSession::class, WorkoutSet::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    // abstract fun sessionDao(): SessionDao (Sẽ tạo sau)

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gym_database"
                )
                    .fallbackToDestructiveMigration() // Xóa DB cũ nếu lệch version
                    .build().also { INSTANCE = it }
            }
        }
    }
}