package com.spankyourdroid.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.spankyourdroid.sensor.ImpactType

/**
 * Intensity-based haptic feedback engine.
 *
 * Features:
 * - Impact-proportional vibration amplitude and duration
 * - Combo patterns with rhythmic pulse sequences
 * - "Feedback illusion" — delayed micro-bursts that feel like the phone
 *   is reacting back to you, not just acknowledging the hit
 * - Adjustable strength via user settings
 */
class HapticsEngine(context: Context) {

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private var isEnabled = true
    private var strengthMultiplier = 0.7f // 0.0–1.0

    companion object {
        // Duration mappings (ms)
        private const val LIGHT_DURATION = 30L
        private const val MEDIUM_DURATION = 60L
        private const val HARD_DURATION = 120L

        // Amplitude mappings (1–255)
        private const val LIGHT_AMPLITUDE = 40
        private const val MEDIUM_AMPLITUDE = 120
        private const val HARD_AMPLITUDE = 255
    }

    /**
     * Trigger haptic feedback based on impact type and combo status.
     *
     * @param impactType Classified impact strength
     * @param comboCount Current combo for pattern variation
     * @param intensity Raw magnitude for fine-tuning
     */
    fun onImpact(impactType: ImpactType, comboCount: Int = 1, intensity: Float = 0f) {
        if (!isEnabled || !vibrator.hasVibrator()) return

        when {
            comboCount >= 10 -> playComboPattern(impactType, comboCount)
            impactType == ImpactType.HARD -> playHardWithFeedbackIllusion()
            else -> playSimple(impactType)
        }
    }

    /**
     * Simple single-pulse vibration matched to impact type.
     */
    private fun playSimple(impactType: ImpactType) {
        val duration = when (impactType) {
            ImpactType.LIGHT -> LIGHT_DURATION
            ImpactType.MEDIUM -> MEDIUM_DURATION
            ImpactType.HARD -> HARD_DURATION
        }
        val amplitude = when (impactType) {
            ImpactType.LIGHT -> (LIGHT_AMPLITUDE * strengthMultiplier).toInt().coerceIn(1, 255)
            ImpactType.MEDIUM -> (MEDIUM_AMPLITUDE * strengthMultiplier).toInt().coerceIn(1, 255)
            ImpactType.HARD -> (HARD_AMPLITUDE * strengthMultiplier).toInt().coerceIn(1, 255)
        }

        val effect = VibrationEffect.createOneShot(duration, amplitude)
        vibrator.vibrate(effect)
    }

    /**
     * Rhythmic combo pattern — rapid pulses that intensify with combo count.
     * Creates a rapid-fire tactile rhythm that reinforces the combo feeling.
     */
    private fun playComboPattern(impactType: ImpactType, comboCount: Int) {
        val baseAmplitude = when (impactType) {
            ImpactType.LIGHT -> LIGHT_AMPLITUDE
            ImpactType.MEDIUM -> MEDIUM_AMPLITUDE
            ImpactType.HARD -> HARD_AMPLITUDE
        }

        // More combo = more pulse bursts (capped at 5)
        val pulseCount = (comboCount / 10).coerceIn(2, 5)

        val timings = mutableListOf<Long>()
        val amplitudes = mutableListOf<Int>()

        for (i in 0 until pulseCount) {
            // Pulse on
            timings.add(20L)
            amplitudes.add((baseAmplitude * strengthMultiplier * (0.5f + i * 0.15f)).toInt().coerceIn(1, 255))
            // Gap
            timings.add(15L)
            amplitudes.add(0)
        }

        val effect = VibrationEffect.createWaveform(
            timings.toLongArray(),
            amplitudes.toIntArray(),
            -1 // Don't repeat
        )
        vibrator.vibrate(effect)
    }

    /**
     * "Feedback illusion" for HARD impacts.
     *
     * Two-phase vibration:
     * 1. Strong initial hit (feels like absorbing the blow)
     * 2. Brief pause
     * 3. Softer delayed response (feels like the phone "reacting back")
     *
     * This 2-phase pattern tricks the brain into feeling like the phone
     * is alive and responding, not just passively vibrating.
     */
    private fun playHardWithFeedbackIllusion() {
        val timings = longArrayOf(
            0,    // Start immediately
            80,   // Phase 1: Strong hit
            50,   // Brief pause (brain processes the first pulse)
            40,   // Phase 2: "Reaction" pulse
            20,   // Tiny gap
            25    // Phase 3: Final "shudder"
        )
        val amplitudes = intArrayOf(
            0,
            (255 * strengthMultiplier).toInt().coerceIn(1, 255),  // Strong
            0,                                                       // Pause
            (160 * strengthMultiplier).toInt().coerceIn(1, 255),  // Medium (reaction)
            0,                                                       // Gap
            (80 * strengthMultiplier).toInt().coerceIn(1, 255)    // Soft (shudder)
        )

        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
        vibrator.vibrate(effect)
    }

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
    }

    fun isEnabled(): Boolean = isEnabled

    fun setStrength(strength: Float) {
        strengthMultiplier = strength.coerceIn(0f, 1f)
    }

    fun cancelAll() {
        vibrator.cancel()
    }
}
