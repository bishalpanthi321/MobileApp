package com.example.sensorexplorer

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SensorData(
    val sensor: Sensor,
    val values: List<Float> = emptyList(),
    val accuracy: String = "Unknown"
)

class SensorViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager =
        application.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager

    private val _sensorDataList = MutableStateFlow<List<SensorData>>(emptyList())
    val sensorDataList: StateFlow<List<SensorData>> = _sensorDataList.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val allSensors: List<Sensor> =
        sensorManager.getSensorList(Sensor.TYPE_ALL)

    init {
        _sensorDataList.value = allSensors.map { SensorData(sensor = it) }
        registerListeners()
    }

    private fun registerListeners() {
        allSensors.forEach { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun unregisterListeners() {
        sensorManager.unregisterListener(this)
    }

    fun togglePause() {
        _isPaused.update { paused ->
            if (paused) {
                registerListeners()
                false
            } else {
                unregisterListeners()
                true
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        _sensorDataList.update { list ->
            list.map { data ->
                if (data.sensor.type == event.sensor.type && data.sensor.name == event.sensor.name) {
                    data.copy(values = event.values.toList())
                } else data
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        sensor ?: return
        val label = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low"
            SensorManager.SENSOR_STATUS_UNRELIABLE -> "Unreliable"
            else -> "No Contact"
        }
        _sensorDataList.update { list ->
            list.map { data ->
                if (data.sensor.name == sensor.name) data.copy(accuracy = label)
                else data
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        unregisterListeners()
    }
}