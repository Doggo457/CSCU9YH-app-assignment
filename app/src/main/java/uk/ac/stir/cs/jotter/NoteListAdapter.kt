package uk.ac.stir.cs.jotter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// turns the notes into rows for the list
class NoteListAdapter(private val context: Context) : BaseAdapter() {

    private var notes = listOf<Note>()

    // swaps in a new list and redraws
    fun setNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    // how many rows
    override fun getCount() = notes.size

    // the note in a row
    override fun getItem(position: Int) = notes[position]

    // the note's database id
    override fun getItemId(position: Int) = notes[position].id

    // fills in one row
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_note, parent, false)
        if (view.tag == null) {
            view.tag = RowViews(view)
        }
        val row = view.tag as RowViews
        val note = notes[position]

        // only the first note of a day shows the date
        val sameDayAsAbove = position > 0 && notes[position - 1].date == note.date
        val monthFormat = if (note.date.year == LocalDate.now().year) MONTH_FORMAT else MONTH_YEAR_FORMAT

        row.dayText.text = if (sameDayAsAbove) "" else note.date.format(DAY_FORMAT)
        row.monthText.text = if (sameDayAsAbove) "" else note.date.format(monthFormat)
        row.noteText.text = note.text
        return view
    }

    // keeps a row's views so they're only looked up once
    private class RowViews(view: View) {
        val dayText: TextView = view.findViewById(R.id.dayText)
        val monthText: TextView = view.findViewById(R.id.monthText)
        val noteText: TextView = view.findViewById(R.id.noteText)
    }

    // date formats for the margin
    companion object {
        private val DAY_FORMAT = DateTimeFormatter.ofPattern("d")
        private val MONTH_FORMAT = DateTimeFormatter.ofPattern("MMM")
        private val MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MMM yyyy")
    }
}
