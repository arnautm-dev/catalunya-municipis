package com.arnautmdev.rodamon.data.repository

import android.content.Context
import com.arnautmdev.rodamon.data.catalog.CataloniaMunicipalities
import com.arnautmdev.rodamon.data.db.RodamonDatabase
import com.arnautmdev.rodamon.data.model.Achievement
import com.arnautmdev.rodamon.data.model.MunicipalityRecord
import com.arnautmdev.rodamon.data.model.MunicipalityWithRecord
import com.arnautmdev.rodamon.data.model.ThemeMode
import com.arnautmdev.rodamon.data.model.UserStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.Normalizer
import java.time.LocalDate

class RodamonRepository(context: Context) {

    private val db = RodamonDatabase(context.applicationContext)
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _recordsMap = MutableStateFlow<Map<String, MunicipalityRecord>>(emptyMap())

    private val _municipalities = MutableStateFlow<List<MunicipalityWithRecord>>(emptyList())
    val municipalities: StateFlow<List<MunicipalityWithRecord>> = _municipalities.asStateFlow()

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

    private val _stats = MutableStateFlow(UserStats())
    val stats: StateFlow<UserStats> = _stats.asStateFlow()

    private val _unlockedEvents = MutableSharedFlow<Achievement>(extraBufferCapacity = 8)
    val unlockedEvents: SharedFlow<Achievement> = _unlockedEvents.asSharedFlow()

    init {
        val loaded = db.getAllRecords()
        _recordsMap.value = loaded
        recompute(loaded, emitNewUnlocks = false)
    }

    private fun recompute(records: Map<String, MunicipalityRecord>, emitNewUnlocks: Boolean) {
        val prevUnlocked = _achievements.value
            .filter { it.isUnlocked }
            .map { it.id }
            .toSet()

        val merged = CataloniaMunicipalities.all.map { mun ->
            val rec = records[mun.id] ?: MunicipalityRecord(municipalityId = mun.id)
            MunicipalityWithRecord(municipality = mun, record = rec)
        }
        val evaluated = AchievementEngine.evaluate(merged)

        _municipalities.value = merged
        _achievements.value = evaluated
        _stats.value = UserStats(
            visitedCount = merged.count { it.visited },
            totalMunicipalities = 947,
            favoriteCount = merged.count { it.favorite },
            exploredComarquesCount = merged.filter { it.visited }.map { it.comarca }.distinct().size,
            totalComarques = CataloniaMunicipalities.totalComarques,
            unlockedAchievementsCount = evaluated.count { it.isUnlocked },
            totalAchievements = evaluated.size
        )

        if (emitNewUnlocks) {
            for (ach in evaluated) {
                if (ach.isUnlocked && ach.id !in prevUnlocked) {
                    _unlockedEvents.tryEmit(ach)
                }
            }
        }
    }

    private fun updateRecord(id: String, transform: (MunicipalityRecord) -> MunicipalityRecord) {
        val current = _recordsMap.value[id] ?: MunicipalityRecord(municipalityId = id)
        val updated = transform(current)
        db.upsertRecord(updated)
        val nextMap = _recordsMap.value.toMutableMap()
        nextMap[id] = updated
        _recordsMap.value = nextMap
        recompute(nextMap, emitNewUnlocks = true)
    }

    fun getMunicipality(id: String): MunicipalityWithRecord? =
        _municipalities.value.find { it.id == id }

    fun markVisited(id: String) {
        val today = LocalDate.now().toEpochDay()
        updateRecord(id) { rec ->
            if (rec.visited) rec else rec.copy(visited = true, visitDateEpochDay = today)
        }
    }

    fun unmarkVisitedAndClear(id: String) {
        updateRecord(id) { rec ->
            rec.copy(
                visited = false,
                visitDateEpochDay = null,
                rating = null,
                notes = ""
            )
        }
    }

    fun updateVisitDate(id: String, epochDay: Long) {
        val today = LocalDate.now().toEpochDay()
        val safeDate = epochDay.coerceAtMost(today)
        updateRecord(id) { rec ->
            rec.copy(visitDateEpochDay = safeDate)
        }
    }

    fun updateRating(id: String, rating: Float?) {
        val safeRating = rating?.takeIf { it in 0.5f..5.0f }
        updateRecord(id) { rec ->
            rec.copy(rating = safeRating)
        }
    }

    fun updateNotes(id: String, notes: String) {
        updateRecord(id) { rec ->
            rec.copy(notes = notes)
        }
    }

    fun toggleFavorite(id: String) {
        updateRecord(id) { rec ->
            rec.copy(favorite = !rec.favorite)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
        _themeMode.value = mode
    }

    fun exportToJson(): String =
        ExportImportManager.serialize(_recordsMap.value.values.toList(), _themeMode.value)

    fun importFromJson(json: String): Result<Int> {
        val parsed = ExportImportManager.parseAndValidate(json)
        return parsed.map { payload ->
            db.replaceAllRecords(payload.records)
            setThemeMode(payload.themeMode)
            val nextMap = payload.records.associateBy { it.municipalityId }
            _recordsMap.value = nextMap
            recompute(nextMap, emitNewUnlocks = false)
            payload.records.size
        }
    }

    fun searchMunicipalities(query: String): List<MunicipalityWithRecord> {
        val normalized = normalizeForSearch(query)
        if (normalized.isBlank()) return emptyList()
        return _municipalities.value.filter { item ->
            normalizeForSearch(item.name).contains(normalized) ||
                normalizeForSearch(item.comarca).contains(normalized)
        }.sortedWith(
            compareByDescending<MunicipalityWithRecord> {
                normalizeForSearch(it.name).startsWith(normalized)
            }.thenBy { it.name }
        )
    }

    companion object {
        private const val PREFS_NAME = "rodamon_prefs"
        private const val KEY_THEME_MODE = "theme_mode"

        fun normalizeForSearch(text: String): String {
            val nfd = Normalizer.normalize(text.lowercase().trim(), Normalizer.Form.NFD)
            return nfd.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        }
    }
}
