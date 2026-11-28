package uk.ac.stir.cs.jotter

import android.content.ContentValues
import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

// saves and loads notes with sqlite
class NoteDatabase(context: Context) {

    private val helper = DatabaseHelper(context)

    // saves a new note
    fun addNote(date: LocalDate, text: String): Long {
        val values = ContentValues()
        values.put(KEY_DATE, date.toString())
        values.put(KEY_TEXT, text)
        values.put(KEY_CREATED, System.currentTimeMillis())
        return helper.writableDatabase.insert(TABLE_NOTES, null, values)
    }

    // changes a note's text
    fun updateNote(id: Long, text: String) {
        val values = ContentValues()
        values.put(KEY_TEXT, text)
        helper.writableDatabase.update(TABLE_NOTES, values, "$KEY_ID = ?", arrayOf(id.toString()))
    }

    // deletes one note
    fun deleteNote(id: Long) {
        helper.writableDatabase.delete(TABLE_NOTES, "$KEY_ID = ?", arrayOf(id.toString()))
    }

    // deletes every note
    fun deleteAllNotes() {
        helper.writableDatabase.delete(TABLE_NOTES, null, null)
    }

    // gets notes with the search text in them, newest first, optionally just one day
    fun findNotes(search: String, dateFilter: LocalDate?): List<Note> {
        // so % and _ get searched for like normal characters
        val escaped = search.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        var where = "$KEY_TEXT LIKE ? ESCAPE '\\'"
        val args = mutableListOf("%$escaped%")
        if (dateFilter != null) {
            where += " AND $KEY_DATE = ?"
            args.add(dateFilter.toString())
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

    // every day that has at least one note
    fun daysWithNotes(): Set<LocalDate> {
        val days = mutableSetOf<LocalDate>()
        helper.readableDatabase.query(
            true, TABLE_NOTES, arrayOf(KEY_DATE), null, null, null, null, null, null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                days.add(LocalDate.parse(cursor.getString(0)))
            }
        }
        return days
    }

    // how many notes are on a day
    fun countNotesOn(date: LocalDate): Int {
        return DatabaseUtils.queryNumEntries(
            helper.readableDatabase, TABLE_NOTES, "$KEY_DATE = ?", arrayOf(date.toString())
        ).toInt()
    }

    // closes the database
    fun close() {
        helper.close()
    }

    // makes the table the first time the app runs
    private class DatabaseHelper(context: Context) :
        SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

        // creates the notes table
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE $TABLE_NOTES (" +
                    "$KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$KEY_DATE TEXT NOT NULL, " +
                    "$KEY_TEXT TEXT NOT NULL, " +
                    "$KEY_CREATED INTEGER NOT NULL)"
            )
        }

        // starts the table again if its layout ever changes
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
            onCreate(db)
        }
    }

    // table and column names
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
