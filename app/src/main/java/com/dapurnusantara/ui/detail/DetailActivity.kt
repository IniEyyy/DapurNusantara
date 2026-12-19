package com.dapurnusantara.ui.detail

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.RecipeDetail
import com.dapurnusantara.data.local.entity.RecipeEntity
import com.dapurnusantara.databinding.ActivityDetailBinding
import com.dapurnusantara.databinding.ItemIngredientBinding
import com.dapurnusantara.databinding.ItemStepBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.loadRecipeImage
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val recipeId: String by lazy { intent.getStringExtra(EXTRA_ID).orEmpty() }
    private val dayNames by lazy { resources.getStringArray(R.array.day_names) }

    private val viewModel: DetailViewModel by viewModels {
        DetailViewModel.factory(
            (application as DapurApplication).container.repository,
            recipeId
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (recipeId.isBlank()) {
            finish()
            return
        }

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsets()

        binding.backButton.setOnClickListener { finish() }
        binding.favoriteButton.setOnClickListener { viewModel.toggleFavorite() }
        binding.planButton.setOnClickListener { showPlanDialog() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { render(it) }
                }
                launch {
                    viewModel.planDays.collect { days -> renderPlanDays(days) }
                }
            }
        }
    }

    private fun applyInsets() {
        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.statusSpacer.layoutParams = binding.statusSpacer.layoutParams.apply {
                height = bars.top
            }
            binding.content.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    private fun render(state: UiState<RecipeDetail>) {
        binding.progress.isVisible = state is UiState.Loading
        binding.content.isVisible = state is UiState.Success

        when (state) {
            is UiState.Success -> bind(state.data)
            is UiState.Empty -> Snackbar.make(
                binding.root, R.string.detail_not_found, Snackbar.LENGTH_LONG
            ).show()
            is UiState.Error -> Snackbar.make(
                binding.root, state.message, Snackbar.LENGTH_LONG
            ).show()
            UiState.Loading -> Unit
        }
    }

    private fun bind(detail: RecipeDetail) {
        val recipe = detail.recipe
        binding.recipeImage.loadRecipeImage(recipe.imageUrl, recipe.imageLocal)
        binding.title.text = recipe.nama

        binding.categoryTag.isVisible = !recipe.kategori.isNullOrBlank()
        binding.categoryTag.text = recipe.kategori.orEmpty().uppercase(Locale.ROOT)

        binding.areaTag.isVisible = !recipe.area.isNullOrBlank()
        binding.areaTag.text = recipe.area.orEmpty().uppercase(Locale.ROOT)

        binding.sourceTag.text = getString(
            when (recipe.source) {
                "seed" -> R.string.detail_source_seed
                "manual" -> R.string.detail_source_manual
                else -> R.string.detail_source_api
            }
        )

        val credit = recipe.photoCredit?.trim().orEmpty()
        binding.photoCredit.isVisible = credit.isNotBlank()
        binding.photoCredit.text = getString(R.string.detail_photo_credit, credit)

        bindMeta(recipe)

        val favoriteColor = ContextCompat.getColor(
            this,
            if (detail.isFavorite) R.color.cabai else R.color.ink
        )
        binding.favoriteButton.setImageResource(
            if (detail.isFavorite) R.drawable.ic_heart else R.drawable.ic_heart_outline
        )
        binding.favoriteButton.imageTintList = ColorStateList.valueOf(favoriteColor)
        binding.favoriteButton.contentDescription = getString(
            if (detail.isFavorite) R.string.remove_favorite else R.string.add_favorite
        )

        binding.ingredientsCount.text = getString(
            R.string.detail_ingredient_count,
            detail.ingredients.size
        )
        binding.ingredientContainer.removeAllViews()
        detail.ingredients.forEach { line ->
            val row = ItemIngredientBinding.inflate(
                layoutInflater,
                binding.ingredientContainer,
                false
            )
            row.ingredientName.text = line.nama.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
            }
            row.ingredientMeasure.text = line.measure.orEmpty()
            row.ingredientMeasure.isVisible = !line.measure.isNullOrBlank()
            binding.ingredientContainer.addView(row.root)
        }

        binding.stepContainer.removeAllViews()
        val steps = parseSteps(recipe.instruksi)
        steps.forEachIndexed { index, step ->
            val row = ItemStepBinding.inflate(
                LayoutInflater.from(this),
                binding.stepContainer,
                false
            )
            row.stepNumber.text = String.format(Locale.ROOT, "%02d", index + 1)
            row.stepText.text = step
            binding.stepContainer.addView(row.root)
        }
    }

    private fun bindMeta(recipe: RecipeEntity) {
        val totalMinutes = listOfNotNull(recipe.prepTimeMinutes, recipe.cookTimeMinutes)
            .takeIf { it.isNotEmpty() }
            ?.sum()
        binding.timeBox.isVisible = totalMinutes != null
        if (totalMinutes != null) {
            binding.timeValue.text = formatDuration(totalMinutes)
        }

        binding.servingsBox.isVisible = recipe.servings != null
        if (recipe.servings != null) {
            binding.servingsValue.text = getString(R.string.detail_servings, recipe.servings)
        }

        val difficulty = recipe.difficulty?.trim().orEmpty()
        binding.levelBox.isVisible = difficulty.isNotBlank()
        if (difficulty.isNotBlank()) {
            binding.levelValue.text = difficultyLabel(difficulty)
        }

        binding.ratingBox.isVisible = recipe.rating != null
        if (recipe.rating != null) {
            binding.ratingValue.text = String.format(Locale.ROOT, "%.1f", recipe.rating)
        }

        binding.metaRow.isVisible = totalMinutes != null || recipe.servings != null ||
            difficulty.isNotBlank() || recipe.rating != null
    }

    private fun formatDuration(minutes: Int): String {
        val hours = minutes / 60
        val rest = minutes % 60
        val parts = listOfNotNull(
            if (hours > 0) getString(R.string.detail_hours, hours) else null,
            if (rest > 0) getString(R.string.detail_minutes, rest) else null
        )
        return parts.ifEmpty { listOf(getString(R.string.detail_minutes, minutes)) }
            .joinToString(" ")
    }

    private fun difficultyLabel(raw: String): String = when (raw.lowercase(Locale.ROOT)) {
        "easy" -> getString(R.string.detail_difficulty_easy)
        "medium" -> getString(R.string.detail_difficulty_medium)
        "hard" -> getString(R.string.detail_difficulty_hard)
        else -> raw.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
        }
    }

    private fun parseSteps(raw: String): List<String> {
        val lines = raw.replace("\r\n", "\n")
            .replace('\r', '\n')
            .split('\n')
            .map { it.trim().replace(Regex("^\\d+[.)]\\s*"), "").trim() }
            .filter { it.isNotEmpty() }
        return lines.ifEmpty { listOf(raw.trim()) }
    }

    private fun renderPlanDays(days: List<Int>) {
        binding.scheduledText.isVisible = days.isNotEmpty()
        if (days.isNotEmpty()) {
            val names = days.filter { it in dayNames.indices }.map { dayNames[it] }
            binding.scheduledText.text = getString(
                R.string.detail_plan_scheduled,
                names.joinToString(", ")
            )
        }
    }

    private fun showPlanDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.detail_plan_title)
            .setItems(dayNames) { _, which ->
                viewModel.addToPlan(which)
                Snackbar.make(
                    binding.root,
                    getString(R.string.plan_added, dayNames[which]),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    companion object {
        private const val EXTRA_ID = "recipe_id"

        fun intent(context: Context, recipeId: String): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_ID, recipeId)
    }
}
