package uk.ac.stir.cs.jotter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class NoteListAdapter(private val context: Context) : BaseAdapter() {

    private var notes = listOf<Note>()

    fun setNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    override fun getCount() = notes.size

    override fun getItem(position: Int) = notes[position]

    override fun getItemId(position: Int) = notes[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_note, parent, false)
        val row = view.tag as? RowViews ?: RowViews(view).also { view.tag = it }
        val note = notes[position]

        // only the first note of a day shows the date
        val sameDayAsAbove = position > 0 && notes[position - 1].date == note.date
        val month = if (note.date.year == LocalDate.now().year) MONTH else MONTH_YEAR

        row.dayText.text = if (sameDayAsAbove) "" else note.date.format(DAY)
        row.monthText.text = if (sameDayAsAbove) "" else note.date.format(month)
        row.noteText.text = note.text
        return view
    }

    private class RowViews(view: View) {
        val dayText: TextView = view.findViewById(R.id.noteDay)
        val monthText: TextView = view.findViewById(R.id.noteMonth)
        val noteText: TextView = view.findViewById(R.id.noteText)
    }

    companion object {
        private val DAY = DateTimeFormatter.ofPattern("d")
        private val MONTH = DateTimeFormatter.ofPattern("MMM")
        private val MONTH_YEAR = DateTimeFormatter.ofPattern("MMM yyyy")
    }
}
