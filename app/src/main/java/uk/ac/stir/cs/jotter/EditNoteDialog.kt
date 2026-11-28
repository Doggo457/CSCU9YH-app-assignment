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

// popup to edit or delete a note, stays open if the phone rotates
class EditNoteDialog : DialogFragment() {

    private lateinit var viewModel: NoteViewModel
    private lateinit var note: Note
    private lateinit var noteInput: EditText

    // builds the popup with the note's text in it
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val args = requireArguments()
        note = Note(
            args.getLong(ARG_ID),
            LocalDate.parse(args.getString(ARG_DATE)),
            args.getString(ARG_TEXT) ?: ""
        )

        val view = layoutInflater.inflate(R.layout.dialog_edit_note, null)
        noteInput = view.findViewById(R.id.editNoteInput)
        // only fill it in the first time so a rotate keeps your changes
        if (savedInstanceState == null) {
            noteInput.setText(note.text)
        }

        return AlertDialog.Builder(requireContext())
            .setTitle(note.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)))
            .setView(view)
            .setPositiveButton(R.string.save, null)
            .setNegativeButton(R.string.cancel, null)
            .setNeutralButton(R.string.delete) { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show()
            }
            .create()
    }

    // save is set up here so an empty note keeps the popup open instead of closing it
    override fun onStart() {
        super.onStart()
        val popup = dialog as AlertDialog
        popup.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val text = noteInput.text.toString().trim()
            if (text.isEmpty()) {
                noteInput.error = getString(R.string.empty_note)
            } else {
                viewModel.updateNote(note, text)
                dismiss()
            }
        }
    }

    // names for the note's details passed into the popup
    companion object {
        private const val ARG_ID = "id"
        private const val ARG_DATE = "date"
        private const val ARG_TEXT = "text"

        // makes the popup for a note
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
