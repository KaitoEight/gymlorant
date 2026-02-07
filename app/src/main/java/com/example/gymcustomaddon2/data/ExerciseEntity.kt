package com.example.gymcustomaddon2.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val exerciseId: Int = 0,
    val name: String,
    val gifUrl: String,
    val defaultSets: Int = 3
)