package com.spankyourdroid.game

import com.spankyourdroid.sensor.ImpactEvent
import com.spankyourdroid.sensor.ImpactType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Core game logic engine.
 *
 * Processes ImpactEvents from the sensor pipeline and updates GameState:
 * - Combo counter with auto-reset after timeout
 * - Rage meter (fills per hit, decays over time)
 * - XP with combo multiplier bonus
 * - Level progression with escalating XP requirements
 */
class GameEngine {

    companion object {
        // --- Rage meter ---
        /** Rage gained per hit intensity point */
        private const val RAGE_PER_INTENSITY = 0.8f

        /** Rage bonus per combo multiplier */
        private const val RAGE_COMBO_BONUS = 0.5f

        /** Rage decay per frame when not hitting (called at ~60fps) */
        private const val RAGE_DECAY_RATE = 0.15f

        // --- XP ---
        /** Base XP per hit */
        private const val BASE_XP = 10

        /** XP multiplier for MEDIUM hits */
        private const val MEDIUM_XP_MULTIPLIER = 2

        /** XP multiplier for HARD hits */
        private const val HARD_XP_MULTIPLIER = 5

        /** Additional XP per combo count */
        private const val COMBO_XP_BONUS = 2

        // --- Leveling ---
        /** Base XP needed for level 2 */
        private const val BASE_LEVEL_XP = 100

        /** XP scaling factor per level */
        private const val LEVEL_SCALE = 1.5f
    }

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    /**
     * Process an incoming impact event and update game state.
     *
     * @param event The detected impact from SensorEngine
     * @return The updated GameState
     */
    fun processImpact(event: ImpactEvent): GameState {
        val current = _state.value

        // Calculate XP earned
        val typeMultiplier = when (event.type) {
            ImpactType.LIGHT -> 1
            ImpactType.MEDIUM -> MEDIUM_XP_MULTIPLIER
            ImpactType.HARD -> HARD_XP_MULTIPLIER
        }
        val comboBonus = event.comboCount * COMBO_XP_BONUS
        val earnedXp = (BASE_XP * typeMultiplier) + comboBonus

        // Calculate rage increase
        val rageIncrease = (event.intensity * RAGE_PER_INTENSITY) +
                (event.comboCount * RAGE_COMBO_BONUS)

        // Calculate new XP and level
        var newXp = current.xp + earnedXp
        var newLevel = current.level
        var xpToNext = calculateXpForLevel(newLevel + 1)

        // Level up check (can multi-level)
        while (newXp >= xpToNext) {
            newXp -= xpToNext
            newLevel++
            xpToNext = calculateXpForLevel(newLevel + 1)
        }

        val newState = current.copy(
            comboCount = event.comboCount,
            maxCombo = maxOf(current.maxCombo, event.comboCount),
            rageMeter = (current.rageMeter + rageIncrease).coerceIn(0f, 100f),
            totalHits = current.totalHits + 1,
            xp = newXp,
            level = newLevel,
            xpToNextLevel = xpToNext
        )

        _state.value = newState
        return newState
    }

    /**
     * Decay the rage meter over time. Call this on a timer (~60fps or UI frame).
     */
    fun decayRage() {
        val current = _state.value
        if (current.rageMeter > 0f) {
            _state.value = current.copy(
                rageMeter = (current.rageMeter - RAGE_DECAY_RATE).coerceAtLeast(0f)
            )
        }
    }

    /**
     * Reset combo (called when combo timeout elapses).
     */
    fun resetCombo() {
        val current = _state.value
        if (current.comboCount > 0) {
            _state.value = current.copy(comboCount = 0)
        }
    }

    /**
     * Update streak count in state.
     */
    fun setStreak(streak: Int) {
        _state.value = _state.value.copy(streak = streak)
    }

    /**
     * Update unlocked achievements in state.
     */
    fun setUnlockedAchievements(achievements: Set<String>) {
        _state.value = _state.value.copy(unlockedAchievements = achievements)
    }

    /**
     * Calculate total XP required to reach a given level.
     * Uses exponential scaling: each level requires ~1.5x more XP.
     */
    private fun calculateXpForLevel(level: Int): Int {
        return (BASE_LEVEL_XP * Math.pow(LEVEL_SCALE.toDouble(), (level - 2).coerceAtLeast(0).toDouble())).toInt()
    }

    /**
     * Reset entire game state (for testing or new session).
     */
    fun reset() {
        _state.value = GameState()
    }
}
