package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vibeDataStore: DataStore<Preferences> by preferencesDataStore(name = "vibe_match_prefs")

data class PlayerStatsSnapshot(
    val points: Int = 0,
    val unlockedBadgeIds: Set<String> = emptySet(),
    val quizzesCompleted: Int = 0,
    val comparisonsCompleted: Int = 0,
    val completedWeeklyId: String = "",
    val isMuted: Boolean = false
)

class VibePreferencesRepository(private val context: Context) {

    private object Keys {
        val POINTS = intPreferencesKey("player_points")
        val BADGES = stringSetPreferencesKey("unlocked_badges")
        val QUIZZES_COMPLETED = intPreferencesKey("quizzes_completed")
        val COMPARISONS_COMPLETED = intPreferencesKey("comparisons_completed")
        val COMPLETED_WEEKLY_ID = stringPreferencesKey("completed_weekly_id")
        val IS_MUTED = booleanPreferencesKey("sound_is_muted")
    }

    val statsFlow: Flow<PlayerStatsSnapshot> = context.vibeDataStore.data.map { prefs ->
        PlayerStatsSnapshot(
            points = prefs[Keys.POINTS] ?: 0,
            unlockedBadgeIds = prefs[Keys.BADGES] ?: emptySet(),
            quizzesCompleted = prefs[Keys.QUIZZES_COMPLETED] ?: 0,
            comparisonsCompleted = prefs[Keys.COMPARISONS_COMPLETED] ?: 0,
            completedWeeklyId = prefs[Keys.COMPLETED_WEEKLY_ID] ?: "",
            isMuted = prefs[Keys.IS_MUTED] ?: false
        )
    }

    suspend fun setMuted(muted: Boolean) {
        context.vibeDataStore.edit { prefs ->
            prefs[Keys.IS_MUTED] = muted
        }
    }

    suspend fun recordProgress(
        addedPoints: Int,
        newBadgeIds: Set<String>,
        incrementQuizCount: Boolean,
        incrementComparisonCount: Boolean,
        completedWeeklyId: String? = null
    ) {
        context.vibeDataStore.edit { prefs ->
            val currentPoints = prefs[Keys.POINTS] ?: 0
            val currentBadges = prefs[Keys.BADGES] ?: emptySet()
            prefs[Keys.POINTS] = currentPoints + addedPoints
            prefs[Keys.BADGES] = currentBadges + newBadgeIds
            if (incrementQuizCount) {
                prefs[Keys.QUIZZES_COMPLETED] = (prefs[Keys.QUIZZES_COMPLETED] ?: 0) + 1
            }
            if (incrementComparisonCount) {
                prefs[Keys.COMPARISONS_COMPLETED] = (prefs[Keys.COMPARISONS_COMPLETED] ?: 0) + 1
            }
            if (completedWeeklyId != null) {
                prefs[Keys.COMPLETED_WEEKLY_ID] = completedWeeklyId
            }
        }
    }

    suspend fun resetStats() {
        context.vibeDataStore.edit { prefs ->
            prefs.remove(Keys.POINTS)
            prefs.remove(Keys.BADGES)
            prefs.remove(Keys.QUIZZES_COMPLETED)
            prefs.remove(Keys.COMPARISONS_COMPLETED)
            prefs.remove(Keys.COMPLETED_WEEKLY_ID)
        }
    }
}
