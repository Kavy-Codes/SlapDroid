package com.spankyourdroid.game

/**
 * Complete game state — observed by the UI via ViewModel StateFlow.
 *
 * @property comboCount Current active combo chain count
 * @property maxCombo Highest combo ever achieved in this session
 * @property rageMeter Current rage level (0–100)
 * @property totalHits Total number of detected hits in this session
 * @property xp Current experience points
 * @property level Current player level
 * @property xpToNextLevel XP needed for next level
 * @property streak Current daily streak count
 * @property unlockedAchievements Set of achievement IDs that have been unlocked
 */
data class GameState(
    val comboCount: Int = 0,
    val maxCombo: Int = 0,
    val rageMeter: Float = 0f,
    val totalHits: Int = 0,
    val xp: Int = 0,
    val level: Int = 1,
    val xpToNextLevel: Int = 100,
    val streak: Int = 0,
    val unlockedAchievements: Set<String> = emptySet()
) {
    /** Progress toward next level as a percentage (0–100) */
    val levelProgress: Int
        get() = if (xpToNextLevel > 0) ((xp.toFloat() / xpToNextLevel) * 100).toInt().coerceIn(0, 100) else 0
}
