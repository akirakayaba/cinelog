package com.example.cinelog.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.cinelog.R
import com.example.cinelog.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tabs: List<Pair<TextView, () -> Fragment>>
    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        tabs = listOf(
            binding.tabWatchlist to { WatchlistHostFragment() },
            binding.tabTrending to { MovieGridFragment.newInstance("TRENDING") },
            binding.tabBrowse to { MovieGridFragment.newInstance("BROWSE") },
            binding.tabLatest to { MovieGridFragment.newInstance("LATEST") },
            binding.tabSettings to { SettingsFragment() }
        )

        tabs.forEachIndexed { index, pair ->
            pair.first.setOnClickListener { showTab(index) }
        }

        if (savedInstanceState == null) {
            showTab(0)
        } else {
            selectedIndex = savedInstanceState.getInt(KEY_TAB, 0)
            highlight(selectedIndex)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, selectedIndex)
    }

    private fun showTab(index: Int) {
        selectedIndex = index
        // Leave any open detail screen when switching tabs
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, tabs[index].second())
            .commit()
        highlight(index)
    }

    private fun highlight(index: Int) {
        tabs.forEachIndexed { i, pair ->
            if (i == index) pair.first.setBackgroundResource(R.drawable.bg_tab_on)
            else pair.first.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    companion object {
        private const val KEY_TAB = "selected_tab"
    }
}
