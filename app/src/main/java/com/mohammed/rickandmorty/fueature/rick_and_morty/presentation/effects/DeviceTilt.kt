package com.mohammed.rickandmorty.fueature.rick_and_morty.presentation.effects

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

/** How far the phone leans from a natural reading angle; both axes run from -1 to 1. */
val LocalDeviceTilt = staticCompositionLocalOf<State<Offset>> { mutableStateOf(Offset.Zero) }

private const val SMOOTHING = 0.12f
private const val READING_ANGLE = 0.65f

@Composable
fun rememberDeviceTilt(): State<Offset> {
    val context = LocalContext.current
    val enabled = !LocalReducedMotion.current
    val tilt = remember { mutableStateOf(Offset.Zero) }

    LifecycleResumeEffect(enabled) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val target = Offset(
                    x = (-event.values[0] / SensorManager.GRAVITY_EARTH * 1.6f).coerceIn(-1f, 1f),
                    y = ((event.values[1] / SensorManager.GRAVITY_EARTH - READING_ANGLE) * 1.6f)
                        .coerceIn(-1f, 1f)
                )
                val next = tilt.value + (target - tilt.value) * SMOOTHING
                if ((next - tilt.value).getDistance() > 0.002f) tilt.value = next
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (enabled && sensor != null) {
            manager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        onPauseOrDispose { manager?.unregisterListener(listener) }
    }
    return tilt
}
