package uk.ac.stir.cs.jotter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

// gives the pager the right screen for each tab
class PageAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    // how many tabs there are
    override fun getItemCount(): Int = TAB_TITLES.size

    // makes the screen for a tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            DATE_TAB -> PickDateFragment()
            WRITE_TAB -> WriteNoteFragment()
            else -> NoteListFragment()
        }
    }

    // tab positions and names in order
    companion object {
        const val DATE_TAB = 0
        const val WRITE_TAB = 1
        const val NOTES_TAB = 2
        val TAB_TITLES = arrayOf(R.string.tab_date, R.string.tab_write, R.string.tab_notes)
    }
}
