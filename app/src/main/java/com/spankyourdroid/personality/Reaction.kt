package com.spankyourdroid.personality

/**
 * Animation types that can be triggered by reactions.
 */
enum class AnimationType {
    /** Subtle pulse */
    PULSE,
    /** Screen shake */
    SHAKE,
    /** Screen crack overlay */
    CRACK,
    /** Full glowing pulse + shake combo */
    EXPLOSION
}

/**
 * Represents a personality-driven reaction to an impact.
 *
 * @property text Text overlay shown on screen
 * @property animationType Visual effect to trigger
 * @property toneLevel Escalation level (1=playful, 2=annoyed, 3=chaotic)
 * @property soundCategory Sound category hint for AudioEngine
 */
data class Reaction(
    val text: String,
    val animationType: AnimationType,
    val toneLevel: Int,
    val soundCategory: String = "impact"
)
