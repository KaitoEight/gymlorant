package com.example.gymcustomaddon2.data
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(entity = WorkoutSession::class, parentColumns = ["sessionId"], childColumns = ["parentSessionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ExerciseEntity::class, parentColumns = ["exerciseId"], childColumns = ["parentExerciseId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val setId: Int = 0,
    val parentSessionId: Int, // Thuộc buổi tập nào
    val parentExerciseId: Int, // Là bài tập nào
    val weight: Float, // Mức tạ (kg)
    val reps: Int, // Số lần nâng
    val rpe: Int = 0 // Độ mệt (1-10) - Optional
)