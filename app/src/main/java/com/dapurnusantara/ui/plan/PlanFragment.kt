package com.dapurnusantara.ui.plan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.local.model.PlannedRecipe
import com.dapurnusantara.databinding.FragmentPlanBinding
import com.dapurnusantara.databinding.ItemPlanDayBinding
import com.dapurnusantara.databinding.ItemPlanRecipeBinding
import com.dapurnusantara.ui.UiState
import com.dapurnusantara.ui.detail.DetailActivity
import com.dapurnusantara.ui.loadRecipeImage
import com.dapurnusantara.ui.shopping.ShoppingListActivity
import kotlinx.coroutines.launch
import java.util.Calendar

class PlanFragment : Fragment(R.layout.fragment_plan) {

    private var _binding: FragmentPlanBinding? = null
    private val binding get() = _binding!!
    private val dayHolders = mutableListOf<Pair<Int, ItemPlanDayBinding>>()

    private val viewModel: PlanViewModel by viewModels {
        PlanViewModel.factory(
            (requireActivity().application as DapurApplication).container.repository
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPlanBinding.bind(view)

        val days = resources.getStringArray(R.array.day_names)
        val shortDays = resources.getStringArray(R.array.day_short)
        val today = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
        val activeBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_nav_active)
        val idleBg = ContextCompat.getDrawable(requireContext(), R.drawable.bg_day_badge)
        val kunyit = ContextCompat.getColor(requireContext(), R.color.kunyit)
        val ink = ContextCompat.getColor(requireContext(), R.color.ink)

        days.forEachIndexed { index, name ->
            val dayBinding = ItemPlanDayBinding.inflate(
                LayoutInflater.from(requireContext()),
                binding.dayContainer,
                false
            )
            dayBinding.dayBadge.text = shortDays[index]
            dayBinding.dayName.text = name
            dayBinding.dayBadge.background = if (index == today) activeBg else idleBg
            dayBinding.dayBadge.setTextColor(if (index == today) kunyit else ink)
            binding.dayContainer.addView(dayBinding.root)
            dayHolders.add(index to dayBinding)
        }

        binding.shoppingButton.setOnClickListener {
            startActivity(Intent(requireContext(), ShoppingListActivity::class.java))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.plan.collect { render(it) }
                }
                launch {
                    viewModel.shoppingCount.collect { count ->
                        binding.shoppingButton.text = if (count > 0) {
                            getString(R.string.plan_shopping_count, count)
                        } else {
                            getString(R.string.plan_shopping_cta)
                        }
                    }
                }
            }
        }
    }

    private fun render(state: UiState<List<PlannedRecipe>>) {
        val items = (state as? UiState.Success)?.data.orEmpty()
        dayHolders.forEach { (day, dayBinding) ->
            dayBinding.dayRecipes.removeAllViews()
            val planned = items.filter { it.day == day }
            dayBinding.dayEmpty.isVisible = planned.isEmpty()
            dayBinding.dayEmpty.text = if (state is UiState.Error) {
                state.message
            } else {
                getString(R.string.plan_empty_day)
            }
            planned.forEach { recipe ->
                val row = ItemPlanRecipeBinding.inflate(
                    LayoutInflater.from(requireContext()),
                    dayBinding.dayRecipes,
                    false
                )
                row.planName.text = recipe.nama
                row.planCategory.text = recipe.kategori.orEmpty()
                row.planImage.loadRecipeImage(recipe.imageUrl, recipe.imageLocal)
                row.root.setOnClickListener {
                    startActivity(DetailActivity.intent(requireContext(), recipe.id))
                }
                row.removePlan.setOnClickListener {
                    viewModel.remove(recipe.id, day)
                }
                dayBinding.dayRecipes.addView(row.root)
            }
        }
    }

    override fun onDestroyView() {
        dayHolders.clear()
        _binding = null
        super.onDestroyView()
    }
}
