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
        val dayNotesLink = view.findViewById<TextView>(R.id.dayNotesLink)
        monthTitle = view.findViewById(R.id.monthTitle)

        monthAdapter = MonthAdapter(requireContext())
        monthGrid.adapter = monthAdapter
        // tall enough for every row so the grid never scrolls
        monthGrid.layoutParams.height = resources.getDimensionPixelSize(R.dimen.day_cell) * MonthAdapter.ROWS
        monthGrid.setOnItemClickListener { _, _, position, _ ->
            val day = monthAdapter.dayAt(position)
            if (day != null) {
                viewModel.pickDate(day)
            }
        }

        view.findViewById<ImageButton>(R.id.previousMonthButton).setOnClickListener {
            showMonth(monthAdapter.month.minusMonths(1))
        }
        view.findViewById<ImageButton>(R.id.nextMonthButton).setOnClickListener {
            showMonth(monthAdapter.month.plusMonths(1))
        }
        view.findViewById<Button>(R.id.yesterdayButton).setOnClickListener {
            viewModel.pickDate(LocalDate.now().minusDays(1))
        }
        view.findViewById<Button>(R.id.todayButton).setOnClickListener {
            viewModel.pickDate(LocalDate.now())
        }
        dayNotesLink.setOnClickListener {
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
        viewModel.noteCountOnDate.observe(viewLifecycleOwner) { count ->
            dayNotesLink.isEnabled = count > 0
            dayNotesLink.text = if (count == 0) {
                getString(R.string.nothing_on_day)
            } else {
                resources.getQuantityString(R.plurals.read_notes_on_day, count, count)
            }
        }

        playCatAnimation(view.findViewById(R.id.catAnimation))
        return view
    }

    // shows a month in the grid with its name above
    private fun showMonth(month: YearMonth) {
        monthAdapter.month = month
        monthTitle.text = month.format(MONTH_TITLE_FORMAT)
        monthAdapter.notifyDataSetChanged()
    }

    // plays the handshake cat, phones older than android 9 just skip it
    private fun playCatAnimation(catAnimation: ImageView) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val animation = ImageDecoder.decodeDrawable(ImageDecoder.createSource(resources, R.raw.handshake_cat))
            catAnimation.setImageDrawable(animation)
            (animation as? AnimatedImageDrawable)?.start()
        } else {
            catAnimation.visibility = View.GONE
        }
    }

    // format for the month name above the grid
    companion object {
        private val MONTH_TITLE_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy")
    }
}
