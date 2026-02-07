package com.example.gymcustomaddon2.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val sessionId: Int = 0,
    val date: Long = System.currentTimeMillis(), // Lưu thời gian tập
    val note: String = "" // Ghi chú cho buổi tập (VD: "Hôm nay hơi mệt")
)