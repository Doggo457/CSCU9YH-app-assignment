package uk.ac.stir.cs.jotter

import android.app.Application
import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.Executors

// shared by all three tabs, holds the picked date and the notes
class NoteViewModel(application: Application, savedState: SavedStateHandle) :
    AndroidViewModel(application) {

    private val database = NoteDatabase(application)
    private val databaseThread = Executors.newSingleThreadExecutor()

    // kept in savedState so it's still there if android kills the app
    private val _date = savedState.getLiveData("date", LocalDate.now())
    val date: LiveData<LocalDate> get() = _date

    // the month the calendar is showing, kept here so it survives a rotate
    private val _shownMonth = MutableLiveData(YearMonth.from(pickedDate()))
    val shownMonth: LiveData<YearMonth> get() = _shownMonth

    private val _notes = MutableLiveData<List<Note>>(emptyList())
    val notes: LiveData<List<Note>> get() = _notes

    private val _noteCountOnDate = MutableLiveData(0)
    val noteCountOnDate: LiveData<Int> get() = _noteCountOnDate

    private val _daysWithNotes = MutableLiveData<Set<LocalDate>>(emptySet())
    val daysWithNotes: LiveData<Set<LocalDate>> get() = _daysWithNotes

    private val _searchText = MutableLiveData("")
    val searchText: LiveData<String> get() = _searchText

    private val _onlyPickedDay = MutableLiveData(false)
    val onlyPickedDay: LiveData<Boolean> get() = _onlyPickedDay

    private val _notesTabRequested = MutableLiveData(false)
    val notesTabRequested: LiveData<Boolean> get() = _notesTabRequested

    // load the notes straight away
    init {
        refresh()
    }

    // changes the picked day and moves the calendar to its month
    fun pickDate(newDate: LocalDate) {
        _shownMonth.value = YearMonth.from(newDate)
        if (newDate != _date.value) {
            _date.value = newDate
            refresh()
        }
    }

    // moves the calendar to another month without picking a day
    fun showMonth(month: YearMonth) {
        _shownMonth.value = month
    }

    // saves a note for the picked day
    fun addNote(text: String) {
        val date = pickedDate()
        refresh { database.addNote(date, text) }
    }

    // saves changes to a note
    fun updateNote(note: Note, text: String) {
        refresh { database.updateNote(note.id, text) }
    }

    // deletes one note
    fun deleteNote(note: Note) {
        refresh { database.deleteNote(note.id) }
    }

    // deletes everything
    fun deleteAllNotes() {
        refresh { database.deleteAllNotes() }
    }

    // changes what the notes list is searching for
    fun changeSearch(text: String) {
        if (text != _searchText.value) {
            _searchText.value = text
            refresh()
        }
    }

    // filters the notes list to just the picked day, or shows every day again
    fun showOnlyPickedDay(show: Boolean) {
        if (show != _onlyPickedDay.value) {
            _onlyPickedDay.value = show
            refresh()
        }
    }

    // jumps to the notes tab showing just the picked day's notes
    fun openNotesForPickedDay() {
        _searchText.value = ""
        _onlyPickedDay.value = true
        _notesTabRequested.value = true
        refresh()
    }

    // the notes tab is showing now
    fun notesTabOpened() {
        _notesTabRequested.value = false
    }

    // does any database change in the background, then reloads the list, the day count and the dots
    private fun refresh(change: () -> Unit = {}) {
        // take copies now, the background job runs later
        val date = pickedDate()
        val search = _searchText.value?.trim() ?: ""
        val dateFilter = if (_onlyPickedDay.value == true) date else null
        databaseThread.execute {
            try {
                change()
                _notes.postValue(database.findNotes(search, dateFilter))
                _noteCountOnDate.postValue(database.countNotesOn(date))
                _daysWithNotes.postValue(database.daysWithNotes())
            } catch (e: SQLiteException) {
                Log.e("NoteViewModel", "database problem", e)
            }
        }
    }

    // the picked day, or today if there isn't one
    private fun pickedDate(): LocalDate = _date.value ?: LocalDate.now()

    // closes the database once the app's done with it
    override fun onCleared() {
        databaseThread.execute { database.close() }
        databaseThread.shutdown()
    }
}
