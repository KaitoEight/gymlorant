package com.example.gymcustomaddon2.repository

import com.example.gymcustomaddon2.data.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Calendar

class ExerciseRepository(private val exerciseDao: ExerciseDao) {
    // ... (Phần Retrofit giữ nguyên) ...
    private val apiService: GifApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.giphy.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GifApiService::class.java)
    }

    val allExercises = exerciseDao.getAllExercises()

    suspend fun addExercise(name: String) {
        try {
            val response = apiService.searchGifs("vnYI8283v831vX", name)
            val url = response.data.firstOrNull()?.images?.original?.url ?: ""
            exerciseDao.insertExercise(ExerciseEntity(name = name, gifUrl = url))
        } catch (e: Exception) {
            exerciseDao.insertExercise(ExerciseEntity(name = name, gifUrl = ""))
        }
    }

    // --- LOGIC GHI LOG TẬP LUYỆN ---

    suspend fun logSet(exerciseId: Int, weight: Float, reps: Int) {
        // 1. Xác định thời gian bắt đầu ngày hôm nay (00:00 sáng)
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis

        // 2. Kiểm tra xem hôm nay đã tạo Session chưa
        var session = exerciseDao.getSessionByDate(startOfDay)

        // 3. Nếu chưa có, tạo mới
        val sessionId = if (session == null) {
            exerciseDao.insertSession(WorkoutSession(date = System.currentTimeMillis())).toInt()
        } else {
            session.sessionId
        }

        // 4. Lưu Set tập vào Session đó
        val newSet = WorkoutSet(
            parentSessionId = sessionId,
            parentExerciseId = exerciseId,
            weight = weight,
            reps = reps
        )
        exerciseDao.insertSet(newSet)
    }
}