package com.bombombakery.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bombombakery.app.BombomApp
import com.bombombakery.app.BuildConfig
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.applySystemBarInsets
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.repository.AuthRepository
import com.bombombakery.app.databinding.ActivityLoginBinding
import com.bombombakery.app.ui.main.MainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val app by lazy { application as BombomApp }

    private val viewModel: LoginViewModel by viewModels {
        simpleVmFactory { LoginViewModel(AuthRepository(app.apiClient, app.tokenManager)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (app.tokenManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        binding.btnLogin.setOnClickListener {
            viewModel.login(
                email = binding.etEmail.text?.toString().orEmpty(),
                password = binding.etPassword.text?.toString().orEmpty(),
            )
        }

        if (BuildConfig.DEBUG) {
            binding.btnServerConfig.visibility = View.VISIBLE
            binding.btnServerConfig.setOnClickListener { showDebugUrlDialog() }
        }

        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    null -> Unit
                    is UiState.Loading -> {
                        binding.btnLogin.isEnabled = false
                        binding.progressLogin.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        navigateToMain()
                    }
                    is UiState.Error -> {
                        binding.btnLogin.isEnabled = true
                        binding.progressLogin.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = state.message
                    }
                }
            }
        }
    }

    private fun showDebugUrlDialog() {
        val input = EditText(this).apply {
            setText(app.tokenManager.getBaseUrl())
            hint = "http://192.168.1.10:8000/api/"
        }
        AlertDialog.Builder(this)
            .setTitle("URL API Server (Debug)")
            .setMessage("Emulator: http://10.0.2.2:8000/api/\nHP Fisik (Wi-Fi): http://IP-LAPTOP:8000/api/")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                app.tokenManager.setDebugBaseUrl(input.text.toString())
                Toast.makeText(this, "URL disimpan: ${app.tokenManager.getBaseUrl()}", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Reset") { _, _ ->
                app.tokenManager.setDebugBaseUrl("")
                Toast.makeText(this, "Reset ke default", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
