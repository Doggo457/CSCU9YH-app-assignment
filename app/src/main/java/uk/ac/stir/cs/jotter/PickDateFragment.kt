package uk.ac.stir.cs.jotter

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.time.LocalDate

// first tab, pick a day
class PickDateFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel

    // sets up the date picker and the yesterday and today buttons
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val view = inflater.inflate(R.layout.fragment_pick_date, container, false)
        val datePicker = view.findViewById<DatePicker>(R.id.datePicker)
        val dayInfo = view.findViewById<TextView>(R.id.dayInfo)

        datePicker.setOnDateChangedListener { _, year, month, day ->
            viewModel.pickDate(LocalDate.of(year, month + 1, day))
        }
        view.findViewById<Button>(R.id.yesterdayButton).setOnClickListener {
            viewModel.pickDate(LocalDate.now().minusDays(1))
        }
        view.findViewById<Button>(R.id.todayButton).setOnClickListener {
            viewModel.pickDate(LocalDate.now())
        }

        viewModel.date.observe(viewLifecycleOwner) { date ->
            // only move the picker if it's on a different day, otherwise it loops forever
            val shown = LocalDate.of(datePicker.year, datePicker.month + 1, datePicker.dayOfMonth)
            if (shown != date) {
                datePicker.updateDate(date.year, date.monthValue - 1, date.dayOfMonth)
            }
        }
        viewModel.notesOnDate.observe(viewLifecycleOwner) { count ->
            dayInfo.text = if (count == 0) {
                getString(R.string.nothing_on_day)
            } else {
                resources.getQuantityString(R.plurals.notes_on_day, count, count)
            }
        }

        showCatGif(view.findViewById(R.id.catGif))
        return view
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
}
