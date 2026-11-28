package uk.ac.stir.cs.jotter

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

// the only activity, holds the toolbar and the three tabs
class MainActivity : AppCompatActivity() {

    // sets up the toolbar, tabs and pages
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)
        val viewPager = findViewById<ViewPager2>(R.id.pager)
        viewPager.adapter = PageAdapter(this)

        // keep all 3 tabs attached, a detached list misses changes made on other tabs
        viewPager.offscreenPageLimit = 2

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = getString(PageAdapter.TAB_TITLES[position])
        }.attach()

        // the date tab can ask to jump to the notes tab
        val viewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        viewModel.notesTabRequested.observe(this) { open ->
            if (open) {
                viewPager.currentItem = PageAdapter.NOTES_TAB
                viewModel.notesTabOpened()
            }
        }

        // padding so the status bar, nav bar, camera cut-out and keyboard don't cover anything
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, 0)
            viewPager.setPadding(0, 0, 0, maxOf(bars.bottom, keyboard.bottom))
            insets
        }
    }

    // adds the menu to the toolbar
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // runs when something in the menu is tapped
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.deleteAll) {
            DeleteAllDialog().show(supportFragmentManager, "deleteAll")
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
