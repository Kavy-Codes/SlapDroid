package com.spankyourdroid.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.achievementStore: DataStore<Preferences> by preferencesDataStore(name = "achievements")

/**
 * Achievement definitions and persistence.
 * Achievements are one-time unlocks that reward specific milestones.
 */
class AchievementSystem(private val context: Context) {

    /** All defined achievements */
    enum class Achievement(val id: String, val title: String, val description: String, val icon: String) {
        FIRST_BLOOD("first_blood", "First Blood", "Land your first hit", "🩸"),
        COMBO_10("combo_10", "Combo Starter", "Reach a 10x combo", "🔥"),
        COMBO_50("combo_50", "Combo King", "Reach a 50x combo", "👑"),
        COMBO_100("combo_100", "Centurion", "Reach a 100x combo", "💯"),
        TOTAL_100("total_100", "Warm Up", "Land 100 total hits", "💪"),
        TOTAL_1000("total_1000", "Rage Machine", "Land 1,000 total hits", "🤖"),
        RAGE_MAX("rage_max", "Maximum Overdrive", "Max out the rage meter", "☢️"),
        DAILY_3("daily_3", "Daily Warrior", "Maintain a 3-day streak", "⚔️"),
        DAILY_7("daily_7", "Weekly Champion", "Maintain a 7-day streak", "🏆"),
        HARD_HIT("hard_hit", "Hulk Smash", "Land a HARD impact", "💥"),
    }

    private val unlockedKey = stringSetPreferencesKey("unlocked_achievements")

    /**
     * Get currently unlocked achievement IDs.
     */
    suspend fun getUnlocked(): Set<String> {
        return context.achievementStore.data
            .map { prefs -> prefs[unlockedKey] ?: emptySet() }
            .first()
    }

    /**
     * Attempt to unlock an achievement. Returns the achievement if newly unlocked, null if already unlocked.
     */
    suspend fun tryUnlock(achievement: Achievement): Achievement? {
        val current = getUnlocked()
        if (achievement.id in current) return null

        context.achievementStore.edit { prefs ->
            prefs[unlockedKey] = current + achievement.id
        }
        return achievement
    }

    /**
     * Check game state and unlock any newly earned achievements.
     * Returns list of newly unlocked achievements.
     */
    suspend fun evaluateAndUnlock(state: GameState): List<Achievement> {
        val newlyUnlocked = mutableListOf<Achievement>()

        val checks = mapOf(
            Achievement.FIRST_BLOOD to (state.totalHits >= 1),
            Achievement.COMBO_10 to (state.comboCount >= 10),
            Achievement.COMBO_50 to (state.comboCount >= 50),
            Achievement.COMBO_100 to (state.comboCount >= 100),
            Achievement.TOTAL_100 to (state.totalHits >= 100),
            Achievement.TOTAL_1000 to (state.totalHits >= 1000),
            Achievement.RAGE_MAX to (state.rageMeter >= 100f),
            Achievement.DAILY_3 to (state.streak >= 3),
            Achievement.DAILY_7 to (state.streak >= 7),
        )

        for ((achievement, condition) in checks) {
            if (condition) {
                tryUnlock(achievement)?.let { newlyUnlocked.add(it) }
            }
        }

        return newlyUnlocked
    }
}
