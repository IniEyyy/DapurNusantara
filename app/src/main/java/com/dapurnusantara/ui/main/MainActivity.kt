package com.dapurnusantara.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dapurnusantara.DapurApplication
import com.dapurnusantara.databinding.ActivityMainBinding
import com.dapurnusantara.ui.detail.DetailActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.factory((application as DapurApplication).container.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
}
