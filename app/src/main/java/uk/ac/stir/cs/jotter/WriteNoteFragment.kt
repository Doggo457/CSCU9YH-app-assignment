package uk.ac.stir.cs.jotter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// second tab, write a note for the picked day
class WriteNoteFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel

    // shows the date and sets up the counter, clear and save
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val view = inflater.inflate(R.layout.fragment_write_note, container, false)
        val dateTitle = view.findViewById<TextView>(R.id.dateTitle)
        val noteInput = view.findViewById<EditText>(R.id.noteInput)
        val charCountText = view.findViewById<TextView>(R.id.charCountText)
        val maxLength = resources.getInteger(R.integer.max_note_length)

        viewModel.date.observe(viewLifecycleOwner) { date ->
            dateTitle.text = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL))
        }

        charCountText.text = getString(R.string.char_count, 0, maxLength)
        noteInput.doAfterTextChanged { text ->
            charCountText.text = getString(R.string.char_count, text?.length ?: 0, maxLength)
        }

        view.findViewById<Button>(R.id.clearButton).setOnClickListener {
            noteInput.text.clear()
        }
        view.findViewById<Button>(R.id.saveButton).setOnClickListener {
            val text = noteInput.text.toString().trim()
            if (text.isEmpty()) {
                noteInput.error = getString(R.string.empty_note)
            } else {
                viewModel.addNote(text)
                noteInput.text.clear()
                Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
            }
        }
        return view
    }
}
