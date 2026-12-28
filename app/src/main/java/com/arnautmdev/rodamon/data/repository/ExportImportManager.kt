package com.arnautmdev.rodamon.data.repository

import com.arnautmdev.rodamon.data.catalog.CataloniaMunicipalities
import com.arnautmdev.rodamon.data.model.MunicipalityRecord
import com.arnautmdev.rodamon.data.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

data class ExportPayload(
    val schemaVersion: Int,
    val themeMode: ThemeMode,
    val records: List<MunicipalityRecord>
)

object ExportImportManager {

    private const val APP_NAME = "Rodamon"
    private const val SCHEMA_VERSION = 1

    fun serialize(
        records: List<MunicipalityRecord>,
        themeMode: ThemeMode
    ): String {
        val root = JSONObject()
        root.put("app", APP_NAME)
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val prefs = JSONObject()
        prefs.put("themeMode", themeMode.key)
        root.put("preferences", prefs)

        val arr = JSONArray()
        for (record in records) {
            if (!record.visited && !record.favorite && record.notes.isBlank() && record.rating == null) {
                continue
            }
            val obj = JSONObject()
            obj.put("municipalityId", record.municipalityId)
            obj.put("visited", record.visited)
            if (record.visitDateEpochDay != null) {
                obj.put("visitDateEpochDay", record.visitDateEpochDay)
            } else {
                obj.put("visitDateEpochDay", JSONObject.NULL)
            }
            if (record.rating != null) {
                obj.put("rating", record.rating)
            } else {
                obj.put("rating", JSONObject.NULL)
            }
            obj.put("notes", record.notes)
            obj.put("favorite", record.favorite)
            arr.put(obj)
        }
        root.put("records", arr)
        return root.toString(2)
    }

    fun parseAndValidate(jsonString: String): Result<ExportPayload> {
        return try {
            val root = JSONObject(jsonString)
            val app = root.optString("app", "")
            if (app != APP_NAME) {
                return Result.failure(IllegalArgumentException("El fitxer no pertany a Rodamón."))
            }
            val version = root.optInt("schemaVersion", -1)
            if (version != SCHEMA_VERSION) {
                return Result.failure(
                    IllegalArgumentException("Versió del fitxer no compatible ($version).")
                )
            }
            if (!root.has("records")) {
                return Result.failure(IllegalArgumentException("Falta l'apartat de registres al fitxer."))
            }

            val prefsObj = root.optJSONObject("preferences")
            val themeMode = ThemeMode.fromKey(prefsObj?.optString("themeMode"))

            val arr = root.getJSONArray("records")
            val parsedRecords = mutableListOf<MunicipalityRecord>()
            val seenIds = mutableSetOf<String>()

            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("Registre invàlid a la posició $i."))
                val id = obj.optString("municipalityId", "")
                if (id.isBlank() || id !in CataloniaMunicipalities.byId) {
                    // Skip unknown IDs safely without corrupting database
                    continue
                }
                if (!seenIds.add(id)) continue

                val visited = obj.optBoolean("visited", false)
                val date = if (obj.isNull("visitDateEpochDay")) null else obj.optLong("visitDateEpochDay")
                val rawRating = if (obj.isNull("rating")) null else obj.optDouble("rating").toFloat()
                val rating = rawRating?.takeIf { it in 0.5f..5.0f }
                val notes = obj.optString("notes", "")
                val favorite = obj.optBoolean("favorite", false)

                parsedRecords.add(
                    MunicipalityRecord(
                        municipalityId = id,
                        visited = visited,
                        visitDateEpochDay = if (visited) date else null,
                        rating = if (visited) rating else null,
                        notes = if (visited) notes else "",
                        favorite = favorite
                    )
                )
            }

            Result.success(
                ExportPayload(
                    schemaVersion = version,
                    themeMode = themeMode,
                    records = parsedRecords
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalArgumentException("El fitxer JSON no té un format vàlid.")
            )
        }
    }
}
