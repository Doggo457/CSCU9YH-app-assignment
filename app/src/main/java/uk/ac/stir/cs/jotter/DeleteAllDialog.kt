package uk.ac.stir.cs.jotter

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider

class DeleteAllDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        return AlertDialog.Builder(requireContext())
            .setMessage(R.string.delete_all_question)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteAllNotes() }
            .setNegativeButton(R.string.cancel, null)
            .create()
    }
}
