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
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class NoteListFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val view = inflater.inflate(R.layout.fragment_note_list, container, false)
        val searchInput = view.findViewById<EditText>(R.id.searchInput)
        val onlyThisDay = view.findViewById<CheckBox>(R.id.onlyThisDay)
        val noteList = view.findViewById<ListView>(R.id.noteList)
        val emptyText = view.findViewById<TextView>(R.id.emptyText)

        val adapter = NoteListAdapter(requireContext())
        noteList.adapter = adapter
        noteList.emptyView = emptyText
        noteList.setOnItemClickListener { _, _, position, _ ->
            showNoteDialog(adapter.getItem(position))
        }

        searchInput.doAfterTextChanged {
            viewModel.filter(searchInput.text.toString(), onlyThisDay.isChecked)
        }
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard(searchInput)
            }
            false
        }
        onlyThisDay.setOnCheckedChangeListener { _, checked ->
            viewModel.filter(searchInput.text.toString(), checked)
        }

        viewModel.date.observe(viewLifecycleOwner) { date ->
            onlyThisDay.text = getString(R.string.only_day, date.format(SHORT_DATE))
        }
        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.setNotes(notes)
            val filtering = searchInput.text.isNotBlank() || onlyThisDay.isChecked
            emptyText.setText(if (filtering) R.string.no_matches else R.string.no_notes)
        }
        return view
    }

    private fun showNoteDialog(note: Note) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_note, null)
        val noteInput = dialogView.findViewById<EditText>(R.id.editNoteInput)
        noteInput.setText(note.text)

        AlertDialog.Builder(requireContext())
            .setTitle(note.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)))
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val text = noteInput.text.toString().trim()
                if (text.isNotEmpty()) {
                    viewModel.updateNote(note, text)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .setNeutralButton(R.string.delete) { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun hideKeyboard(input: View) {
        input.clearFocus()
        val keyboard = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        keyboard.hideSoftInputFromWindow(input.windowToken, 0)
    }

    companion object {
        private val SHORT_DATE = DateTimeFormatter.ofPattern("d MMM")
    }
}
