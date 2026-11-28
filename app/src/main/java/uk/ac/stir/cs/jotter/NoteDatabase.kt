package uk.ac.stir.cs.jotter

import android.content.ContentValues
import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

class NoteDatabase(context: Context) {

    private val helper = DatabaseHelper(context)

    fun addNote(date: LocalDate, text: String): Long {
        val values = ContentValues()
        values.put(KEY_DATE, date.toString())
        values.put(KEY_TEXT, text)
        values.put(KEY_CREATED, System.currentTimeMillis())
        return helper.writableDatabase.insert(TABLE_NOTES, null, values)
    }

    fun updateNote(id: Long, text: String) {
        val values = ContentValues()
        values.put(KEY_TEXT, text)
        helper.writableDatabase.update(TABLE_NOTES, values, "$KEY_ID = ?", arrayOf(id.toString()))
    }

    fun deleteNote(id: Long) {
        helper.writableDatabase.delete(TABLE_NOTES, "$KEY_ID = ?", arrayOf(id.toString()))
    }

    fun deleteAllNotes() {
        helper.writableDatabase.delete(TABLE_NOTES, null, null)
    }

    fun findNotes(search: String, onlyDate: LocalDate?): List<Note> {
        val escaped = search.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        var where = "$KEY_TEXT LIKE ? ESCAPE '\\'"
        val args = mutableListOf("%$escaped%")
        if (onlyDate != null) {
            where += " AND $KEY_DATE = ?"
            args.add(onlyDate.toString())
        }

        val notes = mutableListOf<Note>()
        helper.readableDatabase.query(
            TABLE_NOTES, null, where, args.toTypedArray(),
            null, null, "$KEY_DATE DESC, $KEY_CREATED DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                notes.add(
                    Note(
                        cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                        LocalDate.parse(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DATE))),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_TEXT))
                    )
                )
            }
        }
        return notes
    }

    fun countNotesOn(date: LocalDate): Int {
        return DatabaseUtils.queryNumEntries(
            helper.readableDatabase, TABLE_NOTES, "$KEY_DATE = ?", arrayOf(date.toString())
        ).toInt()
    }

    fun close() {
        helper.close()
    }

    private class DatabaseHelper(context: Context) :
        SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE $TABLE_NOTES (" +
                    "$KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$KEY_DATE TEXT NOT NULL, " +
                    "$KEY_TEXT TEXT NOT NULL, " +
                    "$KEY_CREATED INTEGER NOT NULL)"
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
            onCreate(db)
        }
    }

    companion object {
        private const val DATABASE_NAME = "jotter.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NOTES = "notes"
        private const val KEY_ID = "_id"
        private const val KEY_DATE = "date"
        private const val KEY_TEXT = "text"
        private const val KEY_CREATED = "created"
    }
}
