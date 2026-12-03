package com.example.lab5

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.lab5.databinding.ActivityMainBinding
import com.example.lab5.ui.HtmlUiState
import com.example.lab5.ui.HtmlViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: HtmlViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loadButton.setOnClickListener {
            viewModel.load(binding.urlInput.text?.toString().orEmpty())
        }

        // Подписка на StateFlow с учётом жизненного цикла
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(state) }
            }
        }
    }

    private fun render(state: HtmlUiState) {
        // Индикатор видим только в Loading
        binding.progressBar.visibility =
            if (state is HtmlUiState.Loading) View.VISIBLE else View.GONE
        binding.loadButton.isEnabled = state !is HtmlUiState.Loading
        binding.urlInput.isEnabled = state !is HtmlUiState.Loading

        when (state) {
            is HtmlUiState.Idle -> {
                binding.htmlText.text = getString(R.string.idle_hint)
            }
            is HtmlUiState.Loading -> {
            }
            is HtmlUiState.Success -> {
                binding.htmlText.text = state.html
                binding.scrollView.scrollTo(0, 0)
            }
            is HtmlUiState.Error -> {
                binding.htmlText.text = state.message
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
            }
        }
    }
}