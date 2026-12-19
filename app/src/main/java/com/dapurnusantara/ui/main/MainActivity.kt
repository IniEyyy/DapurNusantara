package com.dapurnusantara.ui.main

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.databinding.ActivityMainBinding
import com.dapurnusantara.ui.detail.DetailActivity
import com.dapurnusantara.ui.favorites.FavoritesFragment
import com.dapurnusantara.ui.plan.PlanFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import kotlin.math.max

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedTab = 0

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.factory((application as DapurApplication).container.repository)
    }

    private val navIcons by lazy {
        listOf(
            binding.navHomeIcon,
            binding.navSearchIcon,
            binding.navPlanIcon,
            binding.navFavoritesIcon
        )
    }
    private val navLabels by lazy {
        listOf(
            binding.navHomeLabel,
            binding.navSearchLabel,
            binding.navPlanLabel,
            binding.navFavoritesLabel
        )
    }
    private val navItems by lazy {
        listOf(binding.navHome, binding.navSearch, binding.navPlan, binding.navFavorites)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyInsets()
        setupNavigation()

        val savedTab = savedInstanceState?.getInt(KEY_TAB, 0) ?: 0
        selectedTab = savedTab
        if (savedInstanceState == null) {
            navigateTo(savedTab)
        } else {
            updateNav()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (selectedTab != 0) navigateTo(0) else finish()
            }
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.messages.collect { message ->
                        Snackbar.make(binding.root, getString(message), Snackbar.LENGTH_LONG).show()
                    }
                }
                launch {
                    viewModel.openRecipe.collect { id ->
                        startActivity(DetailActivity.intent(this@MainActivity, id))
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, selectedTab)
    }

    fun openSearch(kategori: String? = null) {
        if (kategori != null) viewModel.onKategoriChange(kategori)
        navigateTo(TAB_SEARCH)
    }

    fun openPlan() = navigateTo(TAB_PLAN)

    private fun applyInsets() {
        val density = resources.displayMetrics.density
        val baseNavPadding = (8 * density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.fragmentContainer) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = bars.top)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.navBar) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(bottom = baseNavPadding + max(bars.bottom, ime.bottom))
            insets
        }
    }

    private fun setupNavigation() {
        navItems.forEachIndexed { index, item ->
            item.setOnClickListener { navigateTo(index) }
        }
    }

    private fun navigateTo(index: Int) {
        selectedTab = index
        val fragment = when (index) {
            TAB_SEARCH -> SearchFragment()
            TAB_PLAN -> PlanFragment()
            TAB_FAVORITES -> FavoritesFragment()
            else -> HomeFragment()
        }
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragmentContainer, fragment, "tab$index")
        }
        updateNav()
    }

    private fun updateNav() {
        val activeIcon = ContextCompat.getColor(this, R.color.kunyit)
        val inactiveColor = ContextCompat.getColor(this, R.color.ink_soft)
        val activeBg = ContextCompat.getDrawable(this, R.drawable.bg_nav_active)
        navItems.forEachIndexed { index, item ->
            val active = index == selectedTab
            item.background = if (active) activeBg else null
            item.isSelected = active
            ImageViewCompat.setImageTintList(
                navIcons[index],
                ColorStateList.valueOf(if (active) activeIcon else inactiveColor)
            )
            navLabels[index].setTextColor(if (active) activeIcon else inactiveColor)
        }
    }

    private companion object {
        const val KEY_TAB = "selected_tab"
        const val TAB_HOME = 0
        const val TAB_SEARCH = 1
        const val TAB_PLAN = 2
        const val TAB_FAVORITES = 3
    }
}
