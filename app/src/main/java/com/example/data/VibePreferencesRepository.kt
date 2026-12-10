package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CustomPackData
import com.example.model.MatchHistoryEntry
import com.example.model.PersonalityTraits
import com.example.model.VibeAvatar
import com.example.model.VibeOption
import com.example.model.VibePack
import com.example.model.VibeQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.vibeDataStore: DataStore<Preferences> by preferencesDataStore(name = "vibe_match_prefs")

data class PlayerStatsSnapshot(
    val points: Int = 0,
    val unlockedBadgeIds: Set<String> = emptySet(),
    val quizzesCompleted: Int = 0,
    val comparisonsCompleted: Int = 0,
    val completedWeeklyId: String = "",
    val isMuted: Boolean = false,
    val selectedAvatarId: String = VibeAvatar.SPARK.id,
    val dailyStreak: Int = 1,
    val matchHistory: List<MatchHistoryEntry> = emptyList(),
    val customPacks: List<CustomPackData> = emptyList(),
    val personalityTraits: PersonalityTraits = PersonalityTraits()
)

class VibePreferencesRepository(private val context: Context) {

    private object Keys {
        val POINTS = intPreferencesKey("player_points")
        val BADGES = stringSetPreferencesKey("unlocked_badges")
        val QUIZZES_COMPLETED = intPreferencesKey("quizzes_completed")
        val COMPARISONS_COMPLETED = intPreferencesKey("comparisons_completed")
        val COMPLETED_WEEKLY_ID = stringPreferencesKey("completed_weekly_id")
        val IS_MUTED = booleanPreferencesKey("sound_is_muted")
        val AVATAR_ID = stringPreferencesKey("selected_avatar_id")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_day")
        val MATCH_HISTORY_JSON = stringPreferencesKey("match_history_json")
        val CUSTOM_PACKS_JSON = stringPreferencesKey("custom_packs_json")
        val TRAIT_SPONTANEITY = intPreferencesKey("trait_spontaneity")
        val TRAIT_SOCIAL = intPreferencesKey("trait_social")
        val TRAIT_BOLDNESS = intPreferencesKey("trait_boldness")
        val TRAIT_TOTAL = intPreferencesKey("trait_total")
    }

    val statsFlow: Flow<PlayerStatsSnapshot> = context.vibeDataStore.data.map { prefs ->
        PlayerStatsSnapshot(
            points = prefs[Keys.POINTS] ?: 0,
            unlockedBadgeIds = prefs[Keys.BADGES] ?: emptySet(),
            quizzesCompleted = prefs[Keys.QUIZZES_COMPLETED] ?: 0,
            comparisonsCompleted = prefs[Keys.COMPARISONS_COMPLETED] ?: 0,
            completedWeeklyId = prefs[Keys.COMPLETED_WEEKLY_ID] ?: "",
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            selectedAvatarId = prefs[Keys.AVATAR_ID] ?: VibeAvatar.SPARK.id,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 1,
            matchHistory = decodeHistory(prefs[Keys.MATCH_HISTORY_JSON]),
            customPacks = decodeCustomPacks(prefs[Keys.CUSTOM_PACKS_JSON]),
            personalityTraits = PersonalityTraits(
                spontaneityScore = prefs[Keys.TRAIT_SPONTANEITY] ?: 0,
                socialScore = prefs[Keys.TRAIT_SOCIAL] ?: 0,
                boldnessScore = prefs[Keys.TRAIT_BOLDNESS] ?: 0,
                totalAnswers = prefs[Keys.TRAIT_TOTAL] ?: 0
            )
        )
    }.flowOn(Dispatchers.IO)

    suspend fun setMuted(muted: Boolean) {
        context.vibeDataStore.edit { prefs ->
            prefs[Keys.IS_MUTED] = muted
        }
    }

    suspend fun setAvatar(avatarId: String) {
        context.vibeDataStore.edit { prefs ->
            prefs[Keys.AVATAR_ID] = avatarId
        }
    }

    suspend fun saveCustomPack(pack: CustomPackData) {
        context.vibeDataStore.edit { prefs ->
            val existing = decodeCustomPacks(prefs[Keys.CUSTOM_PACKS_JSON]).filterNot { it.id == pack.id }
            val updated = (listOf(pack) + existing).take(12)
            prefs[Keys.CUSTOM_PACKS_JSON] = encodeCustomPacks(updated)
        }
    }

    suspend fun deleteCustomPack(packId: String) {
        context.vibeDataStore.edit { prefs ->
            val existing = decodeCustomPacks(prefs[Keys.CUSTOM_PACKS_JSON]).filterNot { it.id == packId }
            prefs[Keys.CUSTOM_PACKS_JSON] = encodeCustomPacks(existing)
        }
    }

    suspend fun mergeCloudStats(
        cloudPoints: Int,
        cloudBadges: Set<String>,
        cloudQuizzes: Int,
        cloudComparisons: Int,
        cloudStreak: Int,
        cloudAvatarId: String,
        cloudWeeklyId: String,
        cloudSpontaneity: Int,
        cloudSocial: Int,
        cloudBoldness: Int
    ) {
        context.vibeDataStore.edit { prefs ->
            prefs[Keys.POINTS] = maxOf(prefs[Keys.POINTS] ?: 0, cloudPoints)
            prefs[Keys.BADGES] = (prefs[Keys.BADGES] ?: emptySet()) + cloudBadges
            prefs[Keys.QUIZZES_COMPLETED] = maxOf(prefs[Keys.QUIZZES_COMPLETED] ?: 0, cloudQuizzes)
            prefs[Keys.COMPARISONS_COMPLETED] = maxOf(prefs[Keys.COMPARISONS_COMPLETED] ?: 0, cloudComparisons)
            prefs[Keys.DAILY_STREAK] = maxOf(prefs[Keys.DAILY_STREAK] ?: 1, cloudStreak)
            if (cloudAvatarId.isNotBlank()) prefs[Keys.AVATAR_ID] = cloudAvatarId
            if (cloudWeeklyId.isNotBlank()) prefs[Keys.COMPLETED_WEEKLY_ID] = cloudWeeklyId
            prefs[Keys.TRAIT_SPONTANEITY] = maxOf(prefs[Keys.TRAIT_SPONTANEITY] ?: 0, cloudSpontaneity)
            prefs[Keys.TRAIT_SOCIAL] = maxOf(prefs[Keys.TRAIT_SOCIAL] ?: 0, cloudSocial)
            prefs[Keys.TRAIT_BOLDNESS] = maxOf(prefs[Keys.TRAIT_BOLDNESS] ?: 0, cloudBoldness)
        }
    }

    suspend fun recordProgress(
        addedPoints: Int,
        newBadgeIds: Set<String>,
        incrementQuizCount: Boolean,
        incrementComparisonCount: Boolean,
        completedWeeklyId: String? = null,
        historyEntry: MatchHistoryEntry? = null,
        answersForTraits: List<Int> = emptyList()
    ) {
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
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

            if (answersForTraits.isNotEmpty()) {
                var spDelta = 0
                var soDelta = 0
                var boDelta = 0
                answersForTraits.forEachIndexed { idx, ans ->
                    when (idx % 3) {
                        0 -> spDelta += ans.coerceIn(0, 3)
                        1 -> soDelta += ans.coerceIn(0, 3)
                        else -> boDelta += ans.coerceIn(0, 3)
                    }
                }
                prefs[Keys.TRAIT_SPONTANEITY] = (prefs[Keys.TRAIT_SPONTANEITY] ?: 0) + spDelta
                prefs[Keys.TRAIT_SOCIAL] = (prefs[Keys.TRAIT_SOCIAL] ?: 0) + soDelta
                prefs[Keys.TRAIT_BOLDNESS] = (prefs[Keys.TRAIT_BOLDNESS] ?: 0) + boDelta
                prefs[Keys.TRAIT_TOTAL] = (prefs[Keys.TRAIT_TOTAL] ?: 0) + (answersForTraits.size / 3).coerceAtLeast(1)
            }

            // Update Daily Streak
            val lastDay = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
            val currentStreak = prefs[Keys.DAILY_STREAK] ?: 0
            val updatedStreak = when {
                lastDay == todayEpochDay -> currentStreak.coerceAtLeast(1)
                lastDay == todayEpochDay - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.DAILY_STREAK] = updatedStreak
            prefs[Keys.LAST_ACTIVE_DAY] = todayEpochDay

            if (historyEntry != null) {
                val existing = decodeHistory(prefs[Keys.MATCH_HISTORY_JSON])
                val updated = (listOf(historyEntry) + existing).take(10)
                prefs[Keys.MATCH_HISTORY_JSON] = encodeHistory(updated)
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
            prefs.remove(Keys.DAILY_STREAK)
            prefs.remove(Keys.LAST_ACTIVE_DAY)
            prefs.remove(Keys.MATCH_HISTORY_JSON)
            prefs.remove(Keys.TRAIT_SPONTANEITY)
            prefs.remove(Keys.TRAIT_SOCIAL)
            prefs.remove(Keys.TRAIT_BOLDNESS)
            prefs.remove(Keys.TRAIT_TOTAL)
        }
    }

    private fun encodeHistory(list: List<MatchHistoryEntry>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("a", item.playerAName)
                    put("b", item.playerBName)
                    put("p", item.pack.id)
                    put("pct", item.percentage)
                    put("title", item.chemistryTitle)
                    put("ts", item.timestampMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String?): List<MatchHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        MatchHistoryEntry(
                            id = obj.optString("id"),
                            playerAName = obj.optString("a"),
                            playerBName = obj.optString("b"),
                            pack = VibePack.fromId(obj.optString("p")),
                            percentage = obj.optInt("pct"),
                            chemistryTitle = obj.optString("title"),
                            timestampMs = obj.optLong("ts")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomPacks(list: List<CustomPackData>): String {
        val arr = JSONArray()
        list.forEach { pack ->
            val qArr = JSONArray()
            pack.questions.forEach { q ->
                val oArr = JSONArray()
                q.options.forEach { o ->
                    oArr.put(JSONObject().apply {
                        put("id", o.id)
                        put("e", o.emoji)
                        put("l", o.labelAr)
                    })
                }
                qArr.put(JSONObject().apply {
                    put("id", q.id)
                    put("p", q.promptAr)
                    put("t", q.topicTagAr)
                    put("o", oArr)
                })
            }
            arr.put(JSONObject().apply {
                put("id", pack.id)
                put("title", pack.title)
                put("emoji", pack.emoji)
                put("questions", qArr)
            })
        }
        return arr.toString()
    }

    private fun decodeCustomPacks(raw: String?): List<CustomPackData> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val qArr = obj.getJSONArray("questions")
                    val qs = buildList {
                        for (qi in 0 until qArr.length()) {
                            val qo = qArr.getJSONObject(qi)
                            val oArr = qo.getJSONArray("o")
                            val opts = buildList {
                                for (oi in 0 until oArr.length()) {
                                    val oo = oArr.getJSONObject(oi)
                                    add(
                                        VibeOption(
                                            id = oo.getInt("id"),
                                            emoji = oo.optString("e", "✨"),
                                            labelAr = oo.getString("l")
                                        )
                                    )
                                }
                            }
                            add(
                                VibeQuestion(
                                    id = qo.getInt("id"),
                                    promptAr = qo.getString("p"),
                                    topicTagAr = qo.getString("t"),
                                    options = opts
                                )
                            )
                        }
                    }
                    add(
                        CustomPackData(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            emoji = obj.optString("emoji", "✍️"),
                            questions = qs
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
