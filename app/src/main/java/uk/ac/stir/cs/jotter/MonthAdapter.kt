package uk.ac.stir.cs.jotter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

// fills the calendar grid with a row of weekday letters then six weeks of days
class MonthAdapter(private val context: Context) : BaseAdapter() {

    var month: YearMonth = YearMonth.now()
    var pickedDate: LocalDate = LocalDate.now()
    var daysWithNotes: Set<LocalDate> = emptySet()

    private val firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek

    // a row of weekday letters plus 6 weeks of days
    override fun getCount() = ROWS * DAYS_IN_WEEK

    // the day in a cell
    override fun getItem(position: Int) = dayAt(position)

    // just the cell's position
    override fun getItemId(position: Int) = position.toLong()

    // some cells can't be tapped
    override fun areAllItemsEnabled() = false

    // only real days can be tapped
    override fun isEnabled(position: Int) = dayAt(position) != null

    // the date in a cell, or null for the weekday letters and the gaps around the month
    fun dayAt(position: Int): LocalDate? {
        val cellAfterLetters = position - DAYS_IN_WEEK
        val gapsBefore = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + DAYS_IN_WEEK) % DAYS_IN_WEEK
        val dayNumber = cellAfterLetters - gapsBefore + 1
        return if (dayNumber in 1..month.lengthOfMonth()) month.atDay(dayNumber) else null
    }

    // fills in one cell
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_day, parent, false)
        if (view.tag == null) {
            view.tag = CellViews(view)
        }
        val cell = view.tag as CellViews
        val day = dayAt(position)

        cell.dayText.background = null
        cell.dayText.contentDescription = null
        cell.dayText.setTextColor(color(R.color.ink))
        cell.noteDot.visibility = View.INVISIBLE

        if (position < DAYS_IN_WEEK) {
            val weekday = firstDayOfWeek.plus(position.toLong())
            cell.dayText.text = weekday.getDisplayName(TextStyle.NARROW, Locale.getDefault())
            cell.dayText.setTextColor(color(R.color.ink_faded))
        } else if (day == null) {
            cell.dayText.text = ""
        } else {
            cell.dayText.text = day.dayOfMonth.toString()
            // screen readers say the full date rather than just the number
            cell.dayText.contentDescription = if (day in daysWithNotes) {
                context.getString(R.string.day_with_notes, day.format(FULL_DATE_FORMAT))
            } else {
                day.format(FULL_DATE_FORMAT)
            }
            if (day == pickedDate) {
                cell.dayText.setBackgroundResource(R.drawable.picked_day)
                cell.dayText.setTextColor(color(R.color.paper))
            } else if (day == LocalDate.now()) {
                cell.dayText.setTextColor(color(R.color.accent))
            }
            if (day in daysWithNotes) {
                cell.noteDot.visibility = View.VISIBLE
            }
        }
        return view
    }

    // looks up a colour
    private fun color(id: Int) = ContextCompat.getColor(context, id)

    // keeps a cell's views so they're only looked up once
    private class CellViews(view: View) {
        val dayText: TextView = view.findViewById(R.id.dayText)
        val noteDot: View = view.findViewById(R.id.noteDot)
    }

    // grid size, the first row is the weekday letters
    companion object {
        const val DAYS_IN_WEEK = 7
        const val ROWS = 7
        private val FULL_DATE_FORMAT = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
    }
}
