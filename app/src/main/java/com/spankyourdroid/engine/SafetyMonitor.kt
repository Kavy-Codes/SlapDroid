package com.spankyourdroid.engine

import com.spankyourdroid.sensor.ImpactEvent
import com.spankyourdroid.sensor.ImpactType

/**
 * Safety monitor that detects dangerously aggressive usage patterns.
 *
 * Triggers a warning if the user delivers too many HARD impacts in
 * a short time window, which could indicate:
 * - Risk of phone damage
 * - Risk of self-injury
 * - Frustration-driven behavior that should be de-escalated
 *
 * The monitor uses a sliding window approach to track recent hard impacts.
 */
class SafetyMonitor {

    companion object {
        /** Maximum number of HARD hits allowed in the time window */
        private const val MAX_HARD_HITS = 5

        /** Time window for counting hard hits (ms) */
        private const val TIME_WINDOW_MS = 3000L

        /** Cooldown after showing a warning before showing another (ms) */
        private const val WARNING_COOLDOWN_MS = 30000L

        /** Extremely high intensity that suggests potential phone damage */
        private const val DANGER_INTENSITY = 60f
    }

    private val recentHardHits = mutableListOf<Long>()
    private var lastWarningTime = 0L

    /**
     * Evaluate an impact event for safety concerns.
     *
     * @param event The detected impact
     * @return SafetyWarning if a warning should be shown, null otherwise
     */
    fun evaluate(event: ImpactEvent): SafetyWarning? {
        val now = System.currentTimeMillis()

        // Prune old entries outside the time window
        recentHardHits.removeAll { now - it > TIME_WINDOW_MS }

        // Track hard hits
        if (event.type == ImpactType.HARD) {
            recentHardHits.add(event.timestamp)
        }

        // Check if we're in warning cooldown
        if (now - lastWarningTime < WARNING_COOLDOWN_MS) return null

        // Check for dangerous intensity (single extreme hit)
        if (event.intensity > DANGER_INTENSITY) {
            lastWarningTime = now
            return SafetyWarning.EXTREME_FORCE
        }

        // Check for sustained hard hits
        if (recentHardHits.size >= MAX_HARD_HITS) {
            lastWarningTime = now
            recentHardHits.clear()
            return SafetyWarning.SUSTAINED_AGGRESSION
        }

        return null
    }

    fun reset() {
        recentHardHits.clear()
        lastWarningTime = 0L
    }
}

/**
 * Types of safety warnings.
 */
enum class SafetyWarning(val message: String) {
    EXTREME_FORCE("Whoa! That was intense! Take it easy — your phone (and hands) will thank you. 😤"),
    SUSTAINED_AGGRESSION("You've been hitting pretty hard for a while. Maybe take a breather? Your phone has feelings too! 🥺")
}
