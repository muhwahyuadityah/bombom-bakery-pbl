package com.bombombakery.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.bombombakery.app.BombomApp
import com.bombombakery.app.BuildConfig
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.ui.showCapsule
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.applySystemBarInsets
import com.bombombakery.app.core.util.enableWarmEdgeToEdge
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.repository.AuthRepository
import com.bombombakery.app.databinding.ActivityLoginBinding
import com.bombombakery.app.ui.main.MainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val app by lazy { application as BombomApp }

    private val viewModel: LoginViewModel by viewModels {
        simpleVmFactory { LoginViewModel(AuthRepository(app.apiClient, app.tokenManager)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableWarmEdgeToEdge()

        if (app.tokenManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        MotionSupport.attachTactilePress(binding.btnLogin, binding.btnForgotPassword)

        binding.btnLogin.setOnClickListener {
            viewModel.login(
                email = binding.etEmail.text?.toString().orEmpty(),
                password = binding.etPassword.text?.toString().orEmpty(),
            )
        }

        binding.btnForgotPassword.setOnClickListener {
            val prefill = binding.etEmail.text?.toString().orEmpty().trim()
            if (prefill.isNotEmpty()) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Reset Kata Sandi")
                    .setMessage("Kirim link reset kata sandi Firebase ke $prefill?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Kirim") { _, _ -> viewModel.sendPasswordReset(prefill) }
                    .show()
            } else {
                showCapsule("Isi email akun terlebih dahulu untuk reset kata sandi.", isError = true)
            }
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
                    is UiState.Success -> navigateToMain()
                    is UiState.Error -> {
                        binding.btnLogin.isEnabled = true
                        binding.progressLogin.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = state.message
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.resetFeedback.collect { result ->
                if (result != null) {
                    result
                        .onSuccess { showCapsule(it) }
                        .onFailure { showCapsule(it.message ?: "Gagal mengirim email reset.", isError = true) }
                    viewModel.clearResetFeedback()
                }
            }
        }
    }

    private fun showDebugUrlDialog() {
        val input = EditText(this).apply {
            setText(app.tokenManager.getBaseUrl())
            hint = "http://192.168.1.10:8000/api/"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("URL API Server (Debug)")
            .setMessage("Emulator: http://10.0.2.2:8000/api/\nHP Fisik (Wi-Fi): http://IP-LAPTOP:8000/api/")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                app.tokenManager.setDebugBaseUrl(input.text.toString())
                showCapsule("URL disimpan: ${app.tokenManager.getBaseUrl()}")
            }
            .setNeutralButton("Reset") { _, _ ->
                app.tokenManager.setDebugBaseUrl("")
                showCapsule("URL direset ke default.")
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
