package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.math.SubSkill
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calculo_pro_prefs")

data class UserTelemetry(
    val masteryBySkill: Map<SubSkill, Int> = SubSkill.entries.associateWith { 15 },
    val cleanStreakBySkill: Map<SubSkill, Int> = SubSkill.entries.associateWith { 0 },
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalXp: Int = 0,
    val solvedCount: Int = 0,
    val completedClassics: Set<String> = emptySet(),
    val completedBootcamps: Set<String> = emptySet(),
    val isMuted: Boolean = false
) {
    val overallMastery: Int
        get() = if (masteryBySkill.isEmpty()) 0 else masteryBySkill.values.sum() / masteryBySkill.size

    val multiplierLabel: String
        get() = when {
            currentStreak >= 8 -> "x3.0"
            currentStreak >= 5 -> "x2.0"
            currentStreak >= 3 -> "x1.5"
            else -> "x1.0"
        }

    val multiplierValue: Float
        get() = when {
            currentStreak >= 8 -> 3.0f
            currentStreak >= 5 -> 2.0f
            currentStreak >= 3 -> 1.5f
            else -> 1.0f
        }
}

class MasteryRepository(private val context: Context) {

    private val keyStreak = intPreferencesKey("current_streak")
    private val keyBestStreak = intPreferencesKey("best_streak")
    private val keyTotalXp = intPreferencesKey("total_xp")
    private val keySolvedCount = intPreferencesKey("solved_count")
    private val keyCompletedClassics = stringSetPreferencesKey("completed_classics")
    private val keyCompletedBootcamps = stringSetPreferencesKey("completed_bootcamps")
    private val keyMuted = booleanPreferencesKey("is_muted")

    private fun masteryKey(skill: SubSkill) = intPreferencesKey("mastery_${skill.name}")
    private fun cleanStreakKey(skill: SubSkill) = intPreferencesKey("clean_${skill.name}")

    val telemetryFlow: Flow<UserTelemetry> = context.dataStore.data.map { prefs ->
        val mastery = SubSkill.entries.associateWith { skill ->
            prefs[masteryKey(skill)] ?: 15
        }
        val clean = SubSkill.entries.associateWith { skill ->
            prefs[cleanStreakKey(skill)] ?: 0
        }
        UserTelemetry(
            masteryBySkill = mastery,
            cleanStreakBySkill = clean,
            currentStreak = prefs[keyStreak] ?: 0,
            bestStreak = prefs[keyBestStreak] ?: 0,
            totalXp = prefs[keyTotalXp] ?: 0,
            solvedCount = prefs[keySolvedCount] ?: 0,
            completedClassics = prefs[keyCompletedClassics] ?: emptySet(),
            completedBootcamps = prefs[keyCompletedBootcamps] ?: emptySet(),
            isMuted = prefs[keyMuted] ?: false
        )
    }

    suspend fun recordBootcampCompleted(routeId: String) {
        context.dataStore.edit { prefs ->
            val existing = prefs[keyCompletedBootcamps] ?: emptySet()
            prefs[keyCompletedBootcamps] = existing + routeId
            val xp = prefs[keyTotalXp] ?: 0
            prefs[keyTotalXp] = xp + 30
        }
    }

    suspend fun setMuted(muted: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyMuted] = muted
        }
    }

    suspend fun recordStepOutcome(
        skill: SubSkill,
        correct: Boolean,
        fastBonus: Boolean
    ) {
        context.dataStore.edit { prefs ->
            val currentMastery = prefs[masteryKey(skill)] ?: 15
            val currentStreak = prefs[keyStreak] ?: 0
            val bestStreak = prefs[keyBestStreak] ?: 0
            val totalXp = prefs[keyTotalXp] ?: 0

            if (correct) {
                val delta = if (fastBonus) 8 else 5
                prefs[masteryKey(skill)] = (currentMastery + delta).coerceAtMost(100)
                val nextStreak = currentStreak + 1
                prefs[keyStreak] = nextStreak
                if (nextStreak > bestStreak) {
                    prefs[keyBestStreak] = nextStreak
                }
                val mult = when {
                    nextStreak >= 8 -> 3.0f
                    nextStreak >= 5 -> 2.0f
                    nextStreak >= 3 -> 1.5f
                    else -> 1.0f
                }
                val xpGain = (15 * mult).toInt()
                prefs[keyTotalXp] = totalXp + xpGain
            } else {
                prefs[masteryKey(skill)] = (currentMastery - 9).coerceAtLeast(0)
                prefs[keyStreak] = 0
                prefs[cleanStreakKey(skill)] = 0
            }
        }
    }

    suspend fun recordExerciseCompleted(
        skill: SubSkill,
        hadErrorsInExercise: Boolean,
        classicId: String?
    ) {
        context.dataStore.edit { prefs ->
            val solved = prefs[keySolvedCount] ?: 0
            prefs[keySolvedCount] = solved + 1

            val clean = prefs[cleanStreakKey(skill)] ?: 0
            if (hadErrorsInExercise) {
                prefs[cleanStreakKey(skill)] = 0
            } else {
                prefs[cleanStreakKey(skill)] = clean + 1
                val curM = prefs[masteryKey(skill)] ?: 15
                prefs[masteryKey(skill)] = (curM + 6).coerceAtMost(100)
            }

            if (classicId != null) {
                val existing = prefs[keyCompletedClassics] ?: emptySet()
                prefs[keyCompletedClassics] = existing + classicId
            }

            val xp = prefs[keyTotalXp] ?: 0
            prefs[keyTotalXp] = xp + (if (hadErrorsInExercise) 20 else 45)
        }
    }

    suspend fun resetProgress() {
        context.dataStore.edit { it.clear() }
    }
}
