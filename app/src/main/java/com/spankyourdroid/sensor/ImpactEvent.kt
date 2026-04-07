package com.spankyourdroid.sensor

/**
 * Classification of detected impact intensity.
 */
enum class ImpactType {
    /** Gentle tap — magnitude < 15 m/s² */
    LIGHT,
    /** Medium slap — magnitude 15–30 m/s² */
    MEDIUM,
    /** Hard hit — magnitude > 30 m/s² */
    HARD
}

/**
 * Represents a single detected impact event from the sensor engine.
 *
 * @property intensity Raw magnitude of the detected impact (m/s²)
 * @property type Classified impact strength
 * @property timestamp System time when the impact was detected
 * @property isCombo Whether this hit is part of an active combo chain
 * @property comboCount Current combo count at time of detection
 */
data class ImpactEvent(
    val intensity: Float,
    val type: ImpactType,
    val timestamp: Long,
    val isCombo: Boolean = false,
    val comboCount: Int = 1
)
