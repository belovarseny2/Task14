package com.example.kotlinandroid20

data class CompassUiState(
    val azimuthDeg: Float = 0f,
    val hasSensor: Boolean = true,
    val errorMessage: String? = null
)