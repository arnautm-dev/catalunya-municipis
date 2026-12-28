package com.arnautmdev.rodamon.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.arnautmdev.rodamon.data.model.MunicipalityRecord

class RodamonDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_RECORDS (
                $COL_ID TEXT PRIMARY KEY,
                $COL_VISITED INTEGER NOT NULL DEFAULT 0,
                $COL_VISIT_DATE INTEGER,
                $COL_RATING INTEGER,
                $COL_NOTES TEXT NOT NULL DEFAULT '',
                $COL_FAVORITE INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECORDS")
        onCreate(db)
    }

    fun getAllRecords(): Map<String, MunicipalityRecord> {
        val result = mutableMapOf<String, MunicipalityRecord>()
        readableDatabase.query(
            TABLE_RECORDS,
            null,
            null,
            null,
            null,
            null,
            null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
            val visIdx = cursor.getColumnIndexOrThrow(COL_VISITED)
            val dateIdx = cursor.getColumnIndexOrThrow(COL_VISIT_DATE)
            val ratIdx = cursor.getColumnIndexOrThrow(COL_RATING)
            val notesIdx = cursor.getColumnIndexOrThrow(COL_NOTES)
            val favIdx = cursor.getColumnIndexOrThrow(COL_FAVORITE)
            while (cursor.moveToNext()) {
                val id = cursor.getString(idIdx)
                result[id] = MunicipalityRecord(
                    municipalityId = id,
                    visited = cursor.getInt(visIdx) == 1,
                    visitDateEpochDay = if (cursor.isNull(dateIdx)) null else cursor.getLong(dateIdx),
                    rating = if (cursor.isNull(ratIdx)) null else cursor.getFloat(ratIdx),
                    notes = cursor.getString(notesIdx) ?: "",
                    favorite = cursor.getInt(favIdx) == 1
                )
            }
        }
        return result
    }

    fun upsertRecord(record: MunicipalityRecord) {
        val cv = ContentValues().apply {
            put(COL_ID, record.municipalityId)
            put(COL_VISITED, if (record.visited) 1 else 0)
            if (record.visitDateEpochDay != null) put(COL_VISIT_DATE, record.visitDateEpochDay)
            else putNull(COL_VISIT_DATE)
            if (record.rating != null) put(COL_RATING, record.rating)
            else putNull(COL_RATING)
            put(COL_NOTES, record.notes)
            put(COL_FAVORITE, if (record.favorite) 1 else 0)
        }
        writableDatabase.insertWithOnConflict(
            TABLE_RECORDS,
            null,
            cv,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun replaceAllRecords(records: List<MunicipalityRecord>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_RECORDS, null, null)
            for (record in records) {
                val cv = ContentValues().apply {
                    put(COL_ID, record.municipalityId)
                    put(COL_VISITED, if (record.visited) 1 else 0)
                    if (record.visitDateEpochDay != null) put(COL_VISIT_DATE, record.visitDateEpochDay)
                    else putNull(COL_VISIT_DATE)
                    if (record.rating != null) put(COL_RATING, record.rating)
                    else putNull(COL_RATING)
                    put(COL_NOTES, record.notes)
                    put(COL_FAVORITE, if (record.favorite) 1 else 0)
                }
                db.insertWithOnConflict(
                    TABLE_RECORDS,
                    null,
                    cv,
                    SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        private const val DB_NAME = "rodamon.db"
        private const val DB_VERSION = 1

        private const val TABLE_RECORDS = "municipality_records"
        private const val COL_ID = "municipality_id"
        private const val COL_VISITED = "visited"
        private const val COL_VISIT_DATE = "visit_date"
        private const val COL_RATING = "rating"
        private const val COL_NOTES = "notes"
        private const val COL_FAVORITE = "favorite"
    }
}
