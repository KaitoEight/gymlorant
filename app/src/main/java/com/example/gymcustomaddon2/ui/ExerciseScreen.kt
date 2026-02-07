package com.example.gymcustomaddon2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // Quan trọng
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import com.example.gymcustomaddon2.data.ExerciseEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(viewModel: ExerciseViewModel) {
    val exerciseList by viewModel.exercises.collectAsState()
    val searchText by viewModel.searchText.collectAsState()

    // Timer state
    val timerValue by viewModel.timerValue
    val isTimerRunning by viewModel.isTimerRunning

    val context = LocalContext.current
    val imageLoader = ImageLoader.Builder(context).components { add(GifDecoder.Factory()) }.build()

    Scaffold(
        topBar = {
            SearchBar(
                query = searchText,
                onQueryChange = viewModel::onSearchTextChange,
                onSearch = {},
                active = false,
                onActiveChange = {},
                placeholder = { Text("Tìm tên bài tập...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {}
        },
        bottomBar = {
            TimerBar(
                timeSeconds = timerValue,
                isRunning = isTimerRunning,
                onToggle = viewModel::toggleTimer,
                onReset = viewModel::resetTimer
            )
        }
    ) { paddingValues ->

        Column(Modifier.padding(paddingValues).padding(16.dp)) {
            Button(
                onClick = { viewModel.addExercise(searchText) },
                modifier = Modifier.fillMaxWidth(),
                enabled = searchText.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Thêm bài tập mới: $searchText")
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(exerciseList) { exercise ->
                    // Thêm tham số viewModel vào đây
                    ExerciseCard(exercise, imageLoader, viewModel)
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: ExerciseEntity, imageLoader: ImageLoader, viewModel: ExerciseViewModel) {
    // Biến lưu tạm Kg và Reps người dùng đang nhập
    var weightInput by remember { mutableStateOf("") }
    var repsInput by remember { mutableStateOf("") }

    Card(elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {
            // Phần hiển thị tên và GIF (Giữ nguyên)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (exercise.gifUrl.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(exercise.gifUrl).build(),
                        imageLoader = imageLoader,
                        contentDescription = null,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Gray)
                    )
                    Spacer(Modifier.width(16.dp))
                }
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            // --- PHẦN NHẬP LIỆU: KG & REPS ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ô nhập Kg
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Kg") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                // Ô nhập Reps
                OutlinedTextField(
                    value = repsInput,
                    onValueChange = { repsInput = it },
                    label = { Text("Reps") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                // Nút LƯU (Icon Check)
                Button(
                    onClick = {
                        // Gọi ViewModel để lưu vào DB
                        viewModel.logWorkoutSet(exercise.exerciseId, weightInput, repsInput)
                        // Reset ô nhập để nhập set tiếp theo
                        repsInput = ""
                        // (Thường thì Weight giữ nguyên, chỉ xóa Reps cho tiện)
                    },
                    modifier = Modifier.height(56.dp) // Chiều cao bằng TextField
                ) {
                    Text("Lưu")
                }
            }
        }
    }
}
@Composable
fun TimerBar(
    timeSeconds: Long,
    isRunning: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val minutes = timeSeconds / 60
    val seconds = timeSeconds % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)

    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Thời gian nghỉ", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row {
                IconButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }

                Button(onClick = onToggle) {
                    Icon(
                        if (isRunning) Icons.Default.Refresh else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isRunning) "Dừng" else "Bắt đầu")
                }
            }
        }
    }
}