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
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.sanctuaryDataStore: DataStore<Preferences> by preferencesDataStore(name = "sanctuary_prefs")

class PreferencesRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val FIQH_RULE = stringPreferencesKey("fiqh_rule")
        val STORAGE_MODE = stringPreferencesKey("storage_mode")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val CITY_INDEX = intPreferencesKey("city_index")
        val BOOKMARKS = stringSetPreferencesKey("bookmarked_ayahs")
        val HADITH_BOOKMARKS = stringSetPreferencesKey("bookmarked_hadiths")
        val AYAH_NOTES_JSON = stringPreferencesKey("ayah_notes_json")
        val LAST_SURAH = intPreferencesKey("last_read_surah")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_LIFETIME = intPreferencesKey("tasbih_lifetime")
        val TASBIH_ACTIVE_ID = stringPreferencesKey("tasbih_active_id")
        val DAILY_AYAH_GOAL = intPreferencesKey("daily_ayah_goal")
        val AYAHS_READ_COUNT = intPreferencesKey("ayahs_read_count")
        val COMPLETED_DAILY_HABITS = stringSetPreferencesKey("completed_daily_habits")
        val DHIKR_SESSION_CYCLES = intPreferencesKey("dhikr_session_cycles")
    }

    val preferencesFlow: Flow<UserPreferences> = context.sanctuaryDataStore.data.map { prefs ->
        val notesMap = runCatching {
            val raw = prefs[Keys.AYAH_NOTES_JSON]
            if (raw.isNullOrBlank()) emptyMap()
            else json.decodeFromString<Map<String, String>>(raw)
        }.getOrDefault(emptyMap())

        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            fiqhRule = FiqhPrayerRule.entries.find { it.id == prefs[Keys.FIQH_RULE] } ?: FiqhPrayerRule.HANAFI,
            storageMode = StorageMode.entries.find { it.id == prefs[Keys.STORAGE_MODE] } ?: StorageMode.OFFLINE_BUNDLE,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            offlineModeActive = prefs[Keys.OFFLINE_MODE] ?: false,
            cityIndex = prefs[Keys.CITY_INDEX] ?: 0,
            bookmarkedAyahKeys = prefs[Keys.BOOKMARKS] ?: emptySet(),
            bookmarkedHadithKeys = prefs[Keys.HADITH_BOOKMARKS] ?: emptySet(),
            ayahNotes = notesMap,
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = (prefs[Keys.TASBIH_TARGET] ?: 33).coerceAtLeast(1),
            tasbihLifetimeTotal = prefs[Keys.TASBIH_LIFETIME] ?: 0,
            tasbihActiveId = prefs[Keys.TASBIH_ACTIVE_ID] ?: "subhanallah",
            dailyAyahGoal = (prefs[Keys.DAILY_AYAH_GOAL] ?: 20).coerceIn(5, 300),
            ayahsReadCount = prefs[Keys.AYAHS_READ_COUNT] ?: 0,
            completedDailyHabits = prefs[Keys.COMPLETED_DAILY_HABITS] ?: emptySet(),
            dhikrSessionCycles = prefs[Keys.DHIKR_SESSION_CYCLES] ?: 0
        )
    }

    suspend fun completeOnboarding(
        languageCode: String,
        fiqhRule: FiqhPrayerRule,
        storageMode: StorageMode
    ) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.LANGUAGE_CODE] = languageCode
            prefs[Keys.FIQH_RULE] = fiqhRule.id
            prefs[Keys.STORAGE_MODE] = storageMode.id
            prefs[Keys.OFFLINE_MODE] = storageMode == StorageMode.OFFLINE_BUNDLE
        }
    }

    suspend fun reopenOnboarding() {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = false
        }
    }

    suspend fun setLanguage(code: String) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = code
        }
    }

    suspend fun setFiqhRule(rule: FiqhPrayerRule) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.FIQH_RULE] = rule.id
        }
    }

    suspend fun setStorageMode(mode: StorageMode) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.STORAGE_MODE] = mode.id
        }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2)
        }
    }

    suspend fun setOfflineMode(active: Boolean) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.OFFLINE_MODE] = active
        }
    }

    suspend fun setCityIndex(index: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.CITY_INDEX] = index
        }
    }

    suspend fun setLastReadSurah(surahNumber: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.LAST_SURAH] = surahNumber
        }
    }

    suspend fun toggleAyahBookmark(key: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS] ?: emptySet()
            prefs[Keys.BOOKMARKS] = if (key in current) current - key else current + key
        }
    }

    suspend fun toggleHadithBookmark(key: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = prefs[Keys.HADITH_BOOKMARKS] ?: emptySet()
            prefs[Keys.HADITH_BOOKMARKS] = if (key in current) current - key else current + key
        }
    }

    suspend fun saveAyahNote(key: String, noteText: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = runCatching {
                val raw = prefs[Keys.AYAH_NOTES_JSON]
                if (raw.isNullOrBlank()) emptyMap<String, String>()
                else json.decodeFromString<Map<String, String>>(raw)
            }.getOrDefault(emptyMap()).toMutableMap()

            val trimmed = noteText.trim()
            if (trimmed.isEmpty()) {
                current.remove(key)
            } else {
                current[key] = trimmed
            }
            prefs[Keys.AYAH_NOTES_JSON] = json.encodeToString(current)
        }
    }

    suspend fun incrementTasbih() {
        context.sanctuaryDataStore.edit { prefs ->
            val target = (prefs[Keys.TASBIH_TARGET] ?: 33).coerceAtLeast(1)
            val current = prefs[Keys.TASBIH_COUNT] ?: 0
            val completedCycle = current + 1 >= target
            val next = if (completedCycle) 0 else current + 1
            prefs[Keys.TASBIH_COUNT] = next
            prefs[Keys.TASBIH_LIFETIME] = (prefs[Keys.TASBIH_LIFETIME] ?: 0) + 1
            if (completedCycle) {
                prefs[Keys.DHIKR_SESSION_CYCLES] = (prefs[Keys.DHIKR_SESSION_CYCLES] ?: 0) + 1
            }
        }
    }

    suspend fun resetTasbih() {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun selectDhikrPreset(id: String, target: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.TASBIH_ACTIVE_ID] = id
            prefs[Keys.TASBIH_TARGET] = target.coerceAtLeast(1)
            prefs[Keys.TASBIH_COUNT] = 0
        }
    }

    suspend fun setDailyAyahGoal(goal: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.DAILY_AYAH_GOAL] = goal.coerceIn(5, 300)
        }
    }

    suspend fun incrementAyahsRead(delta: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            val next = ((prefs[Keys.AYAHS_READ_COUNT] ?: 0) + delta).coerceAtLeast(0)
            prefs[Keys.AYAHS_READ_COUNT] = next
        }
    }

    suspend fun toggleDailyHabit(habitId: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_DAILY_HABITS] ?: emptySet()
            prefs[Keys.COMPLETED_DAILY_HABITS] = if (habitId in current) current - habitId else current + habitId
        }
    }
}
