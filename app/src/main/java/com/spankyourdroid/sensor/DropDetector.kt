package com.spankyourdroid.sensor

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Detects drops (free-fall → sudden impact) to filter false triggers.
 *
 * A drop is characterized by:
 * 1. A period of near-zero gravity (free fall): total acceleration < 3 m/s²
 * 2. Followed by a sudden spike (landing): total acceleration > threshold
 *
 * If we detect free-fall recently before a spike, we classify it as a DROP
 * rather than an intentional hit.
 */
class DropDetector {

    companion object {
        /** Duration to track free-fall state (ms) */
        private const val FREE_FALL_WINDOW_MS = 500L

        /** Threshold below which we consider the device in free-fall (m/s²) */
        private const val FREE_FALL_THRESHOLD = 3.0f

        /** Minimum free-fall duration to count as a drop (ms) */
        private const val MIN_FREE_FALL_DURATION_MS = 80L
    }

    private var freeFallStartTime: Long = 0L
    private var isInFreeFall: Boolean = false
    private var lastFreeFallEnd: Long = 0L

    /**
     * Feed raw accelerometer data (including gravity) to track free-fall state.
     *
     * @param ax Accelerometer X (m/s²)
     * @param ay Accelerometer Y (m/s²)
     * @param az Accelerometer Z (m/s²)
     */
    fun onAccelerometerData(ax: Float, ay: Float, az: Float) {
        val magnitude = sqrt(ax * ax + ay * ay + az * az)
        val now = System.currentTimeMillis()

        if (magnitude < FREE_FALL_THRESHOLD) {
            if (!isInFreeFall) {
                freeFallStartTime = now
                isInFreeFall = true
            }
        } else {
            if (isInFreeFall) {
                val freeFallDuration = now - freeFallStartTime
                if (freeFallDuration >= MIN_FREE_FALL_DURATION_MS) {
                    lastFreeFallEnd = now
                }
                isInFreeFall = false
            }
        }
    }

    /**
     * Check if a detected spike is likely a drop (free-fall preceded it).
     *
     * @return true if the impact is likely from a drop, not an intentional hit
     */
    fun isLikelyDrop(): Boolean {
        val now = System.currentTimeMillis()
        return (now - lastFreeFallEnd) < FREE_FALL_WINDOW_MS
    }

    fun reset() {
        isInFreeFall = false
        freeFallStartTime = 0L
        lastFreeFallEnd = 0L
    }
}
