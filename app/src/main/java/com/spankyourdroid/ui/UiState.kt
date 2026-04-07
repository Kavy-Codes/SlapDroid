package com.spankyourdroid.ui

import com.spankyourdroid.personality.AnimationType
import com.spankyourdroid.personality.PersonalityMode

/**
 * Immutable UI state observed by the Activity via ViewModel StateFlow.
 * All UI rendering decisions derive from this single state object.
 */
data class UiState(
    // Game stats
    val comboCount: Int = 0,
    val rageMeter: Float = 0f,
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNext: Int = 100,
    val totalHits: Int = 0,

    // Visual state
    val reactionText: String = "",
    val showReaction: Boolean = false,
    val screenShake: Boolean = false,
    val showCrack: Boolean = false,
    val animationType: AnimationType = AnimationType.PULSE,
    val comboTier: ComboTier = ComboTier.NORMAL,

    // Personality
    val currentPersonality: PersonalityMode = PersonalityMode.ANGRY,

    // Notifications
    val achievementText: String? = null,
    val safetyWarning: String? = null,

    // Settings
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val sensitivity: Float = 0.5f,
    val vibrationStrength: Float = 0.7f
)

/**
 * Combo tier determines combo counter color/effects.
 */
enum class ComboTier {
    /** 0–9: Default cyan */
    NORMAL,
    /** 10–24: Orange/hot */
    HOT,
    /** 25–49: Red/fire */
    FIRE,
    /** 50+: Purple/insane */
    INSANE;

    companion object {
        fun fromCombo(count: Int): ComboTier = when {
            count >= 50 -> INSANE
            count >= 25 -> FIRE
            count >= 10 -> HOT
            else -> NORMAL
        }
    }
}
