package com.example.kotlinandroid20

import android.app.Application
import android.content.Context
import android.view.Display
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CompassViewModel(app: Application) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(CompassUiState())
    val uiState: StateFlow<CompassUiState> = _uiState

    private var controller: CompassSensorController? = null

    fun attachController(visualContext: Context, display: Display) {
        if (controller != null) return

        controller = CompassSensorController(
            context = visualContext.applicationContext,
            display = display,
            onAzimuthDeg = { az ->
                _uiState.update { it.copy(azimuthDeg = az, hasSensor = true, errorMessage = null) }
            },
            onSensorMissing = {
                _uiState.update {
                    it.copy(
                        hasSensor = false,
                        errorMessage = "Устройство не поддерживает датчик ориентации"
                    )
                }
            }
        )
    }

    fun startListening() = controller?.start()
    fun stopListening() = controller?.stop()

    override fun onCleared() {
        controller?.stop()
        super.onCleared()
    }
}