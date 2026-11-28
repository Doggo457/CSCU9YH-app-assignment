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

// shared by all three tabs, holds the picked date and the notes
class NoteViewModel(application: Application, savedState: SavedStateHandle) :
    AndroidViewModel(application) {

    private val database = NoteDatabase(application)
    private val background = Executors.newSingleThreadExecutor()

    // kept in savedState so it's still there if android kills the app
    private val _date = savedState.getLiveData("date", LocalDate.now())
    val date: LiveData<LocalDate> get() = _date

    private val _notes = MutableLiveData<List<Note>>(emptyList())
    val notes: LiveData<List<Note>> get() = _notes

    private val _notesOnDate = MutableLiveData(0)
    val notesOnDate: LiveData<Int> get() = _notesOnDate

    private val _daysWithNotes = MutableLiveData<Set<LocalDate>>(emptySet())
    val daysWithNotes: LiveData<Set<LocalDate>> get() = _daysWithNotes

    private val _searchText = MutableLiveData("")
    val searchText: LiveData<String> get() = _searchText

    private val _onlyPickedDay = MutableLiveData(false)
    val onlyPickedDay: LiveData<Boolean> get() = _onlyPickedDay

    private val _openNotesTab = MutableLiveData(false)
    val openNotesTab: LiveData<Boolean> get() = _openNotesTab

    // load the notes straight away
    init {
        refresh()
    }

    // changes the picked day
    fun pickDate(newDate: LocalDate) {
        if (newDate != _date.value) {
            _date.value = newDate
            refresh()
        }
    }

    // saves a note for the picked day
    fun addNote(text: String) {
        val day = selectedDate()
        runAndRefresh { database.addNote(day, text) }
    }

    // saves changes to a note
    fun updateNote(note: Note, text: String) {
        runAndRefresh { database.updateNote(note.id, text) }
    }

    // deletes one note
    fun deleteNote(note: Note) {
        runAndRefresh { database.deleteNote(note.id) }
    }

    // deletes everything
    fun deleteAllNotes() {
        runAndRefresh { database.deleteAllNotes() }
    }

    // changes what the notes list is searching for
    fun changeSearch(text: String) {
        if (text != _searchText.value) {
            _searchText.value = text
            refresh()
        }
    }

    // turns the only this day box on or off
    fun showOnlyPickedDay(only: Boolean) {
        if (only != _onlyPickedDay.value) {
            _onlyPickedDay.value = only
            refresh()
        }
    }

    // jumps to the notes tab showing just the picked day's notes
    fun openNotesForPickedDay() {
        _searchText.value = ""
        _onlyPickedDay.value = true
        _openNotesTab.value = true
        refresh()
    }

    // the notes tab is showing now
    fun notesTabOpened() {
        _openNotesTab.value = false
    }

    // reloads the notes
    private fun refresh() {
        runAndRefresh { }
    }

    // does the database work in the background then reloads the list
    private fun runAndRefresh(change: () -> Unit) {
        val day = selectedDate()
        val search = _searchText.value?.trim() ?: ""
        val dayOnly = _onlyPickedDay.value == true
        background.execute {
            try {
                change()
                _notes.postValue(database.findNotes(search, if (dayOnly) day else null))
                _notesOnDate.postValue(database.countNotesOn(day))
                _daysWithNotes.postValue(database.daysWithNotes())
            } catch (e: SQLiteException) {
                Log.e("NoteViewModel", "database problem", e)
            }
        }
    }

    // the picked day, or today if there isn't one
    private fun selectedDate(): LocalDate = _date.value ?: LocalDate.now()

    // closes the database once the app's done with it
    override fun onCleared() {
        background.execute { database.close() }
        background.shutdown()
    }
}
