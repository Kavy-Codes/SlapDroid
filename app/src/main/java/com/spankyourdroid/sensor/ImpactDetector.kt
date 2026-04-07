package com.spankyourdroid.sensor

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.math.sqrt

/**
 * Core impact detection engine with advanced signal processing.
 *
 * Pipeline:
 * 1. High-pass filter removes gravity/DC offset from linear acceleration
 * 2. Magnitude is computed from filtered 3-axis data
 * 3. Noise gate rejects magnitudes below minimum threshold
 * 4. Dynamic thresholding adapts to ambient vibration baseline
 * 5. Peak detection identifies local maxima (rising → falling)
 * 6. Cooldown prevents double-triggering from a single physical hit
 * 7. Combo system tracks rapid successive hits
 * 8. Drop detector rejects false positives from phone drops
 *
 * @param sensitivity User-configurable sensitivity multiplier (0.0–1.0)
 */
class ImpactDetector(
    private var sensitivity: Float = 0.5f
) {
    companion object {
        // --- Thresholds (m/s²) ---
        /** Absolute minimum to even consider (noise gate) */
        private const val NOISE_FLOOR = 4.0f

        /** Base threshold for LIGHT detection */
        private const val LIGHT_THRESHOLD = 8.0f

        /** Threshold for MEDIUM classification */
        private const val MEDIUM_THRESHOLD = 18.0f

        /** Threshold for HARD classification */
        private const val HARD_THRESHOLD = 35.0f

        // --- High-pass filter ---
        /** Filter coefficient (0.8 = responsive, 0.95 = smooth) */
        private const val FILTER_ALPHA = 0.85f

        // --- Timing ---
        /** Minimum time between detected hits (ms) */
        private const val COOLDOWN_MS = 120L

        /** Maximum gap between hits to maintain combo (ms) */
        private const val COMBO_WINDOW_MS = 1500L

        // --- Dynamic threshold ---
        /** EMA coefficient for baseline tracking */
        private const val BASELINE_ALPHA = 0.98f

        /** Multiplier above baseline to trigger */
        private const val SPIKE_MULTIPLIER = 3.0f
    }

    // High-pass filter state (per axis)
    private var prevRawX = 0f; private var prevRawY = 0f; private var prevRawZ = 0f
    private var filteredX = 0f; private var filteredY = 0f; private var filteredZ = 0f

    // Peak detection state
    private var prevMagnitude = 0f
    private var isRising = false
    private var peakValue = 0f

    // Cooldown
    private var lastImpactTime = 0L

    // Combo tracking
    private var comboCount = 0
    private var lastComboHitTime = 0L

    // Dynamic baseline
    private var baselineMagnitude = 0f
    private var baselineInitialized = false

    // Drop detector
    private val dropDetector = DropDetector()

    // Output flow
    private val _impactFlow = MutableSharedFlow<ImpactEvent>(extraBufferCapacity = 16)
    val impactFlow: SharedFlow<ImpactEvent> = _impactFlow.asSharedFlow()

    /**
     * Process incoming linear acceleration data.
     * Called on every sensor event from SensorEngine.
     *
     * @param rawX Linear acceleration X (m/s²)
     * @param rawY Linear acceleration Y (m/s²)
     * @param rawZ Linear acceleration Z (m/s²)
     */
    fun onSensorData(rawX: Float, rawY: Float, rawZ: Float) {
        // Step 1: High-pass filter to remove low-frequency drift
        filteredX = FILTER_ALPHA * (filteredX + rawX - prevRawX)
        filteredY = FILTER_ALPHA * (filteredY + rawY - prevRawY)
        filteredZ = FILTER_ALPHA * (filteredZ + rawZ - prevRawZ)
        prevRawX = rawX; prevRawY = rawY; prevRawZ = rawZ

        // Step 2: Compute magnitude
        val magnitude = sqrt(filteredX * filteredX + filteredY * filteredY + filteredZ * filteredZ)

        // Step 3: Update dynamic baseline (EMA of ambient noise)
        if (!baselineInitialized) {
            baselineMagnitude = magnitude
            baselineInitialized = true
        } else {
            baselineMagnitude = BASELINE_ALPHA * baselineMagnitude + (1 - BASELINE_ALPHA) * magnitude
        }

        // Step 4: Noise gate
        if (magnitude < NOISE_FLOOR) {
            prevMagnitude = magnitude
            return
        }

        // Step 5: Peak detection — detect local maximum (was rising, now falling)
        val currentlyRising = magnitude > prevMagnitude

        if (isRising && !currentlyRising) {
            // We just passed a peak — peakValue is the local maximum
            peakValue = prevMagnitude
            processPeak(peakValue)
        }

        isRising = currentlyRising
        prevMagnitude = magnitude
    }

    /**
     * Also feed raw accelerometer data for drop detection.
     */
    fun onRawAccelerometerData(ax: Float, ay: Float, az: Float) {
        dropDetector.onAccelerometerData(ax, ay, az)
    }

    /**
     * Evaluate a detected peak and emit an ImpactEvent if valid.
     */
    private fun processPeak(peak: Float) {
        val now = System.currentTimeMillis()

        // Cooldown check
        if (now - lastImpactTime < COOLDOWN_MS) return

        // Dynamic threshold: peak must be significantly above baseline
        val dynamicThreshold = maxOf(
            getEffectiveThreshold(),
            baselineMagnitude * SPIKE_MULTIPLIER
        )
        if (peak < dynamicThreshold) return

        // Drop filter
        if (dropDetector.isLikelyDrop()) return

        // Classify impact type
        val impactType = classifyImpact(peak)

        // Update combo
        if (now - lastComboHitTime <= COMBO_WINDOW_MS) {
            comboCount++
        } else {
            comboCount = 1
        }
        lastComboHitTime = now
        lastImpactTime = now

        // Emit event
        val event = ImpactEvent(
            intensity = peak,
            type = impactType,
            timestamp = now,
            isCombo = comboCount > 1,
            comboCount = comboCount
        )
        _impactFlow.tryEmit(event)
    }

    /**
     * Get the effective detection threshold adjusted by user sensitivity.
     * Higher sensitivity → lower threshold → easier to trigger.
     */
    private fun getEffectiveThreshold(): Float {
        // Sensitivity 0.0 → threshold = LIGHT * 1.5 (hard to trigger)
        // Sensitivity 1.0 → threshold = LIGHT * 0.5 (easy to trigger)
        val multiplier = 1.5f - sensitivity
        return LIGHT_THRESHOLD * multiplier
    }

    /**
     * Classify the peak magnitude into an impact type.
     */
    private fun classifyImpact(magnitude: Float): ImpactType {
        val adjustedMedium = MEDIUM_THRESHOLD * (1.5f - sensitivity)
        val adjustedHard = HARD_THRESHOLD * (1.5f - sensitivity)

        return when {
            magnitude >= adjustedHard -> ImpactType.HARD
            magnitude >= adjustedMedium -> ImpactType.MEDIUM
            else -> ImpactType.LIGHT
        }
    }

    /**
     * Reset combo counter (called when combo times out).
     */
    fun resetCombo() {
        comboCount = 0
        lastComboHitTime = 0L
    }

    /**
     * Update sensitivity from settings.
     */
    fun setSensitivity(value: Float) {
        sensitivity = value.coerceIn(0f, 1f)
    }

    fun getCurrentComboCount(): Int = comboCount
}
