package com.example.gymcustomaddon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.gymcustomaddon2.data.AppDatabase
import com.example.gymcustomaddon2.repository.ExerciseRepository
import com.example.gymcustomaddon2.ui.ExerciseScreen
import com.example.gymcustomaddon2.ui.ExerciseViewModel
import com.example.gymcustomaddon2.ui.ExerciseViewModelFactory
import com.example.gymcustomaddon2.ui.theme.GymCustomAddon2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Khoi tao Database
        val db = AppDatabase.getDatabase(this)

        // 2. Khoi tao Repository
        val repo = ExerciseRepository(db.exerciseDao())

        // 3. Khoi tao Factory cho ViewModel
        val factory = ExerciseViewModelFactory(repo)

        // 4. Lay ViewModel (Buoc nay hay bi loi neu quen Factory)
        val viewModel = ViewModelProvider(this, factory)[ExerciseViewModel::class.java]

        setContent {
            GymCustomAddon2Theme { // Hoac ten Theme cua ban
                ExerciseScreen(viewModel)
            }
        }
    }
}