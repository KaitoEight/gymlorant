package com.example.gymcustomaddon2.ui

// Hàm tính toán số bánh tạ cần lắp
fun calculatePlates(targetWeight: Double, barWeight: Double = 20.0): Map<Double, Int> {
    var remaining = (targetWeight - barWeight) / 2
    val plates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    val result = mutableMapOf<Double, Int>()

    for (plate in plates) {
        val count = (remaining / plate).toInt()
        if (count > 0) {
            result[plate] = count
            remaining -= count * plate
        }
    }
    return result
}