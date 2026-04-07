package com.spankyourdroid.game

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Context.streakStore: DataStore<Preferences> by preferencesDataStore(name = "streak_data")

/**
 * Tracks daily usage streaks and awards bonus XP.
 * Persisted via DataStore so streaks survive app restarts.
 */
class StreakManager(private val context: Context) {

    companion object {
        private val LAST_PLAY_DATE_KEY = stringPreferencesKey("last_play_date")
        private val STREAK_COUNT_KEY = intPreferencesKey("streak_count")
        private val TOTAL_DAYS_KEY = intPreferencesKey("total_days_played")

        /** Bonus XP per streak day */
        const val STREAK_BONUS_XP = 50

        private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }

    /**
     * Record that the user played today. Updates streak accordingly.
     *
     * @return Updated streak count
     */
    suspend fun recordPlay(): Int {
        val today = LocalDate.now().format(dateFormatter)

        val prefs = context.streakStore.data.first()
        val lastPlayDate = prefs[LAST_PLAY_DATE_KEY] ?: ""
        val currentStreak = prefs[STREAK_COUNT_KEY] ?: 0
        val totalDays = prefs[TOTAL_DAYS_KEY] ?: 0

        val newStreak = when {
            lastPlayDate == today -> currentStreak // Already played today
            lastPlayDate == LocalDate.now().minusDays(1).format(dateFormatter) -> currentStreak + 1 // Consecutive!
            else -> 1 // Streak broken, restart
        }

        context.streakStore.edit { mutablePrefs ->
            mutablePrefs[LAST_PLAY_DATE_KEY] = today
            mutablePrefs[STREAK_COUNT_KEY] = newStreak
            if (lastPlayDate != today) {
                mutablePrefs[TOTAL_DAYS_KEY] = totalDays + 1
            }
        }

        return newStreak
    }

    /**
     * Get current streak count.
     */
    suspend fun getStreak(): Int {
        return context.streakStore.data
            .map { it[STREAK_COUNT_KEY] ?: 0 }
            .first()
    }

    /**
     * Calculate bonus XP for current streak.
     */
    suspend fun getStreakBonusXp(): Int {
        return getStreak() * STREAK_BONUS_XP
    }
}
