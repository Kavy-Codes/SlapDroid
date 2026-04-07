package com.spankyourdroid.personality

import com.spankyourdroid.sensor.ImpactType

/**
 * The Personality Engine selects appropriate reactions based on:
 * - Current personality mode
 * - Impact intensity
 * - Rage meter level (influences escalation)
 * - Combo count (can override to higher-intensity reactions)
 *
 * This is the core "character" system — it makes the app feel alive
 * by providing varied, contextual, personality-driven responses.
 */
class PersonalityEngine {

    private var currentMode: PersonalityMode = PersonalityMode.ANGRY

    /**
     * Generate a reaction based on the current state.
     *
     * @param impactType Classified impact from sensor
     * @param rageMeter Current rage level (0–100)
     * @param comboCount Current combo chain count
     * @return A personality-appropriate Reaction
     */
    fun getReaction(
        impactType: ImpactType,
        rageMeter: Float = 0f,
        comboCount: Int = 1
    ): Reaction {
        // Escalation override: if rage is very high or combo is insane,
        // escalate the impact type for more dramatic reactions
        val escalatedImpactType = escalateImpact(impactType, rageMeter, comboCount)

        return ReactionDatabase.getReaction(currentMode, escalatedImpactType)
    }

    /**
     * Escalate impact type based on rage/combo for more dramatic responses.
     *
     * Rules:
     * - Rage > 80% → upgrade LIGHT → MEDIUM
     * - Rage > 95% or combo > 20 → upgrade all to at least MEDIUM
     * - Combo > 50 → everything becomes HARD-level chaos
     */
    private fun escalateImpact(
        original: ImpactType,
        rageMeter: Float,
        comboCount: Int
    ): ImpactType {
        return when {
            comboCount >= 50 -> ImpactType.HARD
            rageMeter >= 95f || comboCount >= 20 -> {
                if (original == ImpactType.LIGHT) ImpactType.MEDIUM else original
            }
            rageMeter >= 80f -> {
                if (original == ImpactType.LIGHT) ImpactType.MEDIUM else original
            }
            else -> original
        }
    }

    fun setMode(mode: PersonalityMode) {
        currentMode = mode
    }

    fun getMode(): PersonalityMode = currentMode

    /**
     * Get all available personality modes for UI selection.
     */
    fun getAvailableModes(): List<PersonalityMode> = PersonalityMode.entries.toList()
}
