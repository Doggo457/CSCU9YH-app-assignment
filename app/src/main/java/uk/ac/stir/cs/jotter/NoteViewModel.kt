package uk.ac.stir.cs.jotter

import android.app.Application
import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import java.time.LocalDate
import java.util.concurrent.Executors

class NoteViewModel(application: Application, savedState: SavedStateHandle) :
    AndroidViewModel(application) {

    private val database = NoteDatabase(application)
    private val background = Executors.newSingleThreadExecutor()

    private val _date = savedState.getLiveData("date", LocalDate.now())
    val date: LiveData<LocalDate> get() = _date

    private val _notes = MutableLiveData<List<Note>>(emptyList())
    val notes: LiveData<List<Note>> get() = _notes

    private val _notesOnDate = MutableLiveData(0)
    val notesOnDate: LiveData<Int> get() = _notesOnDate

    private var search = ""
    private var onlyThisDay = false

    init {
        refresh()
    }

    fun pickDate(newDate: LocalDate) {
        if (newDate != _date.value) {
            _date.value = newDate
            refresh()
        }
    }

    fun addNote(text: String) {
        val day = selectedDate()
        runAndRefresh { database.addNote(day, text) }
    }

    fun updateNote(note: Note, text: String) {
        runAndRefresh { database.updateNote(note.id, text) }
    }

    fun deleteNote(note: Note) {
        runAndRefresh { database.deleteNote(note.id) }
    }

    fun deleteAllNotes() {
        runAndRefresh { database.deleteAllNotes() }
    }

    fun filter(searchText: String, onlySelectedDay: Boolean) {
        search = searchText.trim()
        onlyThisDay = onlySelectedDay
        refresh()
    }

    private fun refresh() {
        runAndRefresh { }
    }

    // database work runs off the UI thread, postValue hands the results back
    private fun runAndRefresh(change: () -> Unit) {
        val day = selectedDate()
        val searchText = search
        val dayOnly = onlyThisDay
        background.execute {
            try {
                change()
                _notes.postValue(database.findNotes(searchText, if (dayOnly) day else null))
                _notesOnDate.postValue(database.countNotesOn(day))
            } catch (e: SQLiteException) {
                Log.e("NoteViewModel", "database problem", e)
            }
        }
    }

    private fun selectedDate(): LocalDate = _date.value ?: LocalDate.now()

    override fun onCleared() {
        background.execute { database.close() }
        background.shutdown()
    }
}
