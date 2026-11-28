package uk.ac.stir.cs.jotter

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.time.format.DateTimeFormatter

// third tab, shows the saved notes
class NoteListFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel

    // sets up the list, the search box and the only picked day box
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val view = inflater.inflate(R.layout.fragment_note_list, container, false)
        val searchInput = view.findViewById<EditText>(R.id.searchInput)
        val onlyPickedDayBox = view.findViewById<CheckBox>(R.id.onlyPickedDayBox)
        val noteList = view.findViewById<ListView>(R.id.noteList)
        val emptyText = view.findViewById<TextView>(R.id.emptyText)

        val adapter = NoteListAdapter(requireContext())
        noteList.adapter = adapter
        noteList.emptyView = emptyText
        noteList.setOnItemClickListener { _, _, position, _ ->
            EditNoteDialog.newInstance(adapter.getItem(position)).show(parentFragmentManager, "edit")
        }

        searchInput.doAfterTextChanged {
            viewModel.changeSearch(searchInput.text.toString())
        }
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard(searchInput)
            }
            false
        }
        onlyPickedDayBox.setOnCheckedChangeListener { _, checked ->
            viewModel.showOnlyPickedDay(checked)
        }

        // keep the boxes in step when the date tab opens a day's notes
        viewModel.searchText.observe(viewLifecycleOwner) { text ->
            if (searchInput.text.toString() != text) {
                searchInput.setText(text)
            }
        }
        viewModel.onlyPickedDay.observe(viewLifecycleOwner) { only ->
            onlyPickedDayBox.isChecked = only
        }

        viewModel.date.observe(viewLifecycleOwner) { date ->
            onlyPickedDayBox.text = getString(R.string.only_day, date.format(SHORT_DATE_FORMAT))
        }
        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.setNotes(notes)
            val filtering = searchInput.text.isNotBlank() || onlyPickedDayBox.isChecked
            emptyText.setText(if (filtering) R.string.no_matches else R.string.no_notes)
        }
        return view
    }

    // hides the keyboard after a search
    private fun hideKeyboard(input: View) {
        input.clearFocus()
        val keyboard = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        keyboard.hideSoftInputFromWindow(input.windowToken, 0)
    }

    // date format for the checkbox
    companion object {
        private val SHORT_DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM")
    }
}
