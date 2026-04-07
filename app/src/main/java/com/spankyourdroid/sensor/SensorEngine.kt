package com.spankyourdroid.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.SharedFlow

/**
 * Manages Android sensor registration and feeds data into ImpactDetector.
 *
 * Listens to three sensors at SENSOR_DELAY_GAME rate:
 * - TYPE_LINEAR_ACCELERATION: Primary impact detection (gravity-free)
 * - TYPE_ACCELEROMETER: Drop detection (includes gravity)
 * - TYPE_GYROSCOPE: Reserved for future rotation-based classification
 *
 * Lifecycle: Call [start] in onResume, [stop] in onPause.
 */
class SensorEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val linearAccSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val impactDetector = ImpactDetector()

    /** Stream of detected impact events */
    val impactFlow: SharedFlow<ImpactEvent> = impactDetector.impactFlow

    // Gyroscope data (stored for potential future use)
    private var gyroX = 0f; private var gyroY = 0f; private var gyroZ = 0f

    /**
     * Start listening to all sensors.
     * Call in Activity.onResume().
     */
    fun start() {
        linearAccSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    /**
     * Stop all sensor listeners.
     * Call in Activity.onPause().
     */
    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        when (event.sensor.type) {
            Sensor.TYPE_LINEAR_ACCELERATION -> {
                // Primary impact detection — gravity-free acceleration
                impactDetector.onSensorData(
                    event.values[0],
                    event.values[1],
                    event.values[2]
                )
            }
            Sensor.TYPE_ACCELEROMETER -> {
                // Feed to drop detector (needs gravity component)
                impactDetector.onRawAccelerometerData(
                    event.values[0],
                    event.values[1],
                    event.values[2]
                )
            }
            Sensor.TYPE_GYROSCOPE -> {
                // Store gyroscope data for potential rotation-based classification
                gyroX = event.values[0]
                gyroY = event.values[1]
                gyroZ = event.values[2]
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this application
    }

    /**
     * Update sensitivity from user settings.
     */
    fun setSensitivity(value: Float) {
        impactDetector.setSensitivity(value)
    }

    /**
     * Reset combo tracking.
     */
    fun resetCombo() {
        impactDetector.resetCombo()
    }
}
