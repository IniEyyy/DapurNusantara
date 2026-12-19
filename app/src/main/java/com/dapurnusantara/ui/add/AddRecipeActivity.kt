package com.dapurnusantara.ui.add

import android.net.Uri
import android.os.Bundle
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.R
import com.dapurnusantara.data.ManualRecipeDraft
import com.dapurnusantara.databinding.ActivityAddRecipeBinding
import com.dapurnusantara.ui.detail.DetailActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddRecipeBinding
    private var pickedImageUri: Uri? = null

    private val viewModel: AddRecipeViewModel by viewModels {
        AddRecipeViewModel.factory((application as DapurApplication).container.repository)
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        pickedImageUri = uri
        binding.photoPreview.load(uri)
        binding.photoPreview.isVisible = true
        binding.photoHint.isVisible = false
        binding.removePhoto.isVisible = true
        binding.pickPhoto.text = getString(R.string.add_recipe_change_photo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyInsets()

        binding.backButton.setOnClickListener { finish() }
        binding.pickPhoto.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.removePhoto.setOnClickListener {
            pickedImageUri = null
            binding.photoPreview.isVisible = false
            binding.photoHint.isVisible = true
            binding.removePhoto.isVisible = false
            binding.pickPhoto.text = getString(R.string.add_recipe_pick_photo)
        }
        binding.saveButton.setOnClickListener { save() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state -> render(state) }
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

    private fun render(state: AddRecipeViewModel.SaveState) {
        val saving = state is AddRecipeViewModel.SaveState.Saving
        binding.saveButton.isEnabled = !saving
        binding.saveButton.text = getString(
            if (saving) R.string.add_recipe_saving else R.string.add_recipe_save
        )
        binding.saveProgress.isVisible = saving

        when (state) {
            is AddRecipeViewModel.SaveState.Saved -> {
                viewModel.consume()
                startActivity(DetailActivity.intent(this, state.recipeId))
                finish()
            }
            is AddRecipeViewModel.SaveState.Failed -> {
                viewModel.consume()
                Snackbar.make(
                    binding.root,
                    state.message?.takeIf { it.isNotBlank() }
                        ?: getString(R.string.add_recipe_save_error),
                    Snackbar.LENGTH_LONG
                ).show()
            }
            else -> Unit
        }
    }

    private fun save() {
        val name = binding.nameInput.text.toString().trim()
        if (name.isEmpty()) {
            binding.nameInput.requestFocus()
            Snackbar.make(binding.root, R.string.add_recipe_error_name, Snackbar.LENGTH_SHORT)
                .show()
            return
        }

        val ingredientLines = binding.ingredientsInput.text.toString().lines()
        if (ingredientLines.none { it.isNotBlank() }) {
            binding.ingredientsInput.requestFocus()
            Snackbar.make(
                binding.root, R.string.add_recipe_error_ingredients, Snackbar.LENGTH_SHORT
            ).show()
            return
        }

        val steps = binding.stepsInput.text.toString().lines()
        if (steps.none { it.isNotBlank() }) {
            binding.stepsInput.requestFocus()
            Snackbar.make(binding.root, R.string.add_recipe_error_steps, Snackbar.LENGTH_SHORT)
                .show()
            return
        }

        val kategori = when (binding.categoryChips.checkedChipId) {
            R.id.chipAyam -> "Ayam"
            R.id.chipSapi -> "Sapi"
            R.id.chipSeafood -> "Seafood"
            R.id.chipSayur -> "Sayur"
            R.id.chipDessert -> "Dessert"
            else -> "Lainnya"
        }

        lifecycleScope.launch {
            val imageLocal = pickedImageUri?.let { persistImage(it) }
            viewModel.save(
                ManualRecipeDraft(
                    nama = name,
                    kategori = kategori,
                    ingredientLines = ingredientLines,
                    instructions = steps,
                    imageLocal = imageLocal
                )
            )
        }
    }

    private suspend fun persistImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(filesDir, "recipe_images").apply { mkdirs() }
            val extension = contentResolver.getType(uri)
                ?.substringAfterLast('/')
                ?.takeIf { it.isNotBlank() }
                ?: "jpg"
            val file = File(dir, "${UUID.randomUUID()}.$extension")
            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Foto tidak bisa dibaca")
            file.absolutePath
        }.getOrNull()
    }
}
