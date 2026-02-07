package com.example.gymcustomaddon2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    // 1. Lấy danh sách bài tập (như cũ)
    @Query("SELECT * FROM exercises ORDER BY exerciseId DESC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity)

    // --- PHẦN MỚI THÊM ---

    // 2. Tạo buổi tập mới
    @Insert
    suspend fun insertSession(session: WorkoutSession): Long

    // 3. Tìm xem hôm nay đã có buổi tập nào chưa (để đỡ tạo nhiều cái trùng nhau)
    @Query("SELECT * FROM sessions WHERE date >= :startTime ORDER BY sessionId DESC LIMIT 1")
    suspend fun getSessionByDate(startTime: Long): WorkoutSession?

    // 4. Lưu 1 set tập
    @Insert
    suspend fun insertSet(set: WorkoutSet)

    // 5. Lấy lịch sử các set tập của ngày hôm nay (để hiện lên UI)
    @Query("""
        SELECT * FROM workout_sets 
        WHERE parentSessionId = :sessionId AND parentExerciseId = :exerciseId 
        ORDER BY setId ASC
    """)
    fun getSetsForExercise(sessionId: Int, exerciseId: Int): Flow<List<WorkoutSet>>
}