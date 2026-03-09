package com.example.kotlinandroid20

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Display
import android.view.Surface

class CompassSensorController(
    context: Context,
    private val display: Display,
    private val onAzimuthDeg: (Float) -> Unit,
    private val onSensorMissing: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationVector: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private var isRunning = false

    fun start() {
        if (isRunning) return
        if (rotationVector == null) {
            onSensorMissing()
            return
        }
        sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_GAME)
        isRunning = true
    }

    fun stop() {
        if (!isRunning) return
        sensorManager.unregisterListener(this)
        isRunning = false
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onSensorChanged(event: android.hardware.SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) return

        val rotationMatrix = FloatArray(9)
        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)

        val adjusted = FloatArray(9)
        when (display.rotation) {
            Surface.ROTATION_0 -> {
                System.arraycopy(rotationMatrix, 0, adjusted, 0, 9)
            }
            Surface.ROTATION_90 -> {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X,
                    adjusted
                )
            }
            Surface.ROTATION_180 -> {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y,
                    adjusted
                )
            }
            Surface.ROTATION_270 -> {
                SensorManager.remapCoordinateSystem(
                    rotationMatrix,
                    SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X,
                    adjusted
                )
            }
            else -> System.arraycopy(rotationMatrix, 0, adjusted, 0, 9)
        }

        val orientation = FloatArray(3)
        SensorManager.getOrientation(adjusted, orientation)

        var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
        if (azimuth < 0) azimuth += 360f

        onAzimuthDeg(azimuth)
    }
}