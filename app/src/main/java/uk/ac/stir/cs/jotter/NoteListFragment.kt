package uk.ac.stir.cs.jotter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class NoteListFragment : Fragment() {

    private lateinit var viewModel: NoteViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        viewModel = ViewModelProvider(requireActivity())[NoteViewModel::class.java]
        val view = inflater.inflate(R.layout.fragment_note_list, container, false)
        val noteList = view.findViewById<ListView>(R.id.noteList)

        val adapter = NoteListAdapter(requireContext())
        noteList.adapter = adapter
        noteList.emptyView = view.findViewById(R.id.emptyText)

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.setNotes(notes)
        }
        return view
    }
}
