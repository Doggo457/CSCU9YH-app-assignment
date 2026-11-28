package uk.ac.stir.cs.jotter

import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class EditNoteDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val args = requireArguments()
        val note = Note(
            args.getLong(ARG_ID),
            LocalDate.parse(args.getString(ARG_DATE)),
            args.getString(ARG_TEXT) ?: ""
        )

        val view = layoutInflater.inflate(R.layout.dialog_edit_note, null)
        val noteInput = view.findViewById<EditText>(R.id.editNoteInput)
        if (savedInstanceState == null) {
            noteInput.setText(note.text)
        }

        return AlertDialog.Builder(requireContext())
            .setTitle(note.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)))
            .setView(view)
            .setPositiveButton(R.string.save) { _, _ ->
                val text = noteInput.text.toString().trim()
                if (text.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.empty_note, Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.updateNote(note, text)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .setNeutralButton(R.string.delete) { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show()
            }
            .create()
    }

    companion object {
        private const val ARG_ID = "id"
        private const val ARG_DATE = "date"
        private const val ARG_TEXT = "text"

        fun newInstance(note: Note): EditNoteDialog {
            val dialog = EditNoteDialog()
            val args = Bundle()
            args.putLong(ARG_ID, note.id)
            args.putString(ARG_DATE, note.date.toString())
            args.putString(ARG_TEXT, note.text)
            dialog.arguments = args
            return dialog
        }
    }
}
