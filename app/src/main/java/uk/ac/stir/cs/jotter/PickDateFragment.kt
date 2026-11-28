package uk.ac.stir.cs.jotter

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

// first tab, pick a day on the calendar
class PickDateFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var monthAdapter: MonthAdapter
    private lateinit var monthTitle: TextView

    // sets up the calendar, the day text and the yesterday and today buttons
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val view = inflater.inflate(R.layout.fragment_pick_date, container, false)
        val monthGrid = view.findViewById<GridView>(R.id.monthGrid)
        val dayInfo = view.findViewById<TextView>(R.id.dayInfo)
        monthTitle = view.findViewById(R.id.monthTitle)

        monthAdapter = MonthAdapter(requireContext())
        monthGrid.adapter = monthAdapter
        // tall enough for the weekday letters and 6 weeks
        monthGrid.layoutParams.height = resources.getDimensionPixelSize(R.dimen.day_cell) * 7
        monthGrid.setOnItemClickListener { _, _, position, _ ->
            val day = monthAdapter.dayAt(position)
            if (day != null) {
                viewModel.pickDate(day)
            }
        }

        view.findViewById<ImageButton>(R.id.previousMonth).setOnClickListener {
            showMonth(monthAdapter.month.minusMonths(1))
        }
        view.findViewById<ImageButton>(R.id.nextMonth).setOnClickListener {
            showMonth(monthAdapter.month.plusMonths(1))
        }
        view.findViewById<Button>(R.id.yesterdayButton).setOnClickListener {
            viewModel.pickDate(LocalDate.now().minusDays(1))
        }
        view.findViewById<Button>(R.id.todayButton).setOnClickListener {
            viewModel.pickDate(LocalDate.now())
        }
        dayInfo.setOnClickListener {
            viewModel.openNotesForPickedDay()
        }

        viewModel.date.observe(viewLifecycleOwner) { date ->
            monthAdapter.pickedDate = date
            showMonth(YearMonth.from(date))
        }
        viewModel.daysWithNotes.observe(viewLifecycleOwner) { days ->
            monthAdapter.daysWithNotes = days
            monthAdapter.notifyDataSetChanged()
        }
        // the day text can only be tapped when there's something to read
        viewModel.notesOnDate.observe(viewLifecycleOwner) { count ->
            dayInfo.isEnabled = count > 0
            dayInfo.text = if (count == 0) {
                getString(R.string.nothing_on_day)
            } else {
                resources.getQuantityString(R.plurals.read_notes_on_day, count, count)
            }
        }

        showCatGif(view.findViewById(R.id.catGif))
        return view
    }

    // shows a month in the grid with its name above
    private fun showMonth(month: YearMonth) {
        monthAdapter.month = month
        monthTitle.text = month.format(MONTH_TITLE)
        monthAdapter.notifyDataSetChanged()
    }

    // plays the handshake cat under the calendar, older phones than android 9 just skip it
    private fun showCatGif(catGif: ImageView) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val gif = ImageDecoder.decodeDrawable(ImageDecoder.createSource(resources, R.raw.handshake_cat))
            catGif.setImageDrawable(gif)
            (gif as? AnimatedImageDrawable)?.start()
        } else {
            catGif.visibility = View.GONE
        }
    }

    // format for the month name above the grid
    companion object {
        private val MONTH_TITLE = DateTimeFormatter.ofPattern("MMMM yyyy")
    }
}
