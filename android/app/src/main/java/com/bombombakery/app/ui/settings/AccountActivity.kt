package com.bombombakery.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.BuildConfig
import com.bombombakery.app.core.ui.CapsuleNotifier
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.ui.showCapsule
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.applySystemBarInsets
import com.bombombakery.app.core.util.enableWarmEdgeToEdge
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.repository.AuthRepository
import com.bombombakery.app.data.repository.ReportRepository
import com.bombombakery.app.data.repository.UserRepository
import com.bombombakery.app.databinding.ActivityAccountBinding
import com.bombombakery.app.databinding.DialogAddAdminBinding
import com.bombombakery.app.ui.login.LoginActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccountBinding
    private val app by lazy { application as BombomApp }
    private val isSuperadmin by lazy { app.tokenManager.isSuperadmin() }

    private val viewModel: AccountViewModel by viewModels {
        simpleVmFactory {
            AccountViewModel(
                AuthRepository(app.apiClient, app.tokenManager),
                UserRepository(app.apiClient),
                ReportRepository(app.apiClient),
                isSuperadmin,
            )
        }
    }

    private val usersAdapter = UsersAdapter { user, isActive ->
        viewModel.toggleActive(user.id, isActive)
    }

    private val auditLogsAdapter = AuditLogsAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableWarmEdgeToEdge()
        binding = ActivityAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets()

        MotionSupport.attachTactilePress(binding.btnBack, binding.btnLogout, binding.btnAddAdmin, binding.btnRefreshAuditLogs)
        binding.btnBack.setOnClickListener { finish() }

        binding.tvRoleBadge.text = if (isSuperadmin) "SUPERADMIN (PEMILIK)" else "ADMIN OPERASIONAL"
        binding.tvName.text = app.tokenManager.getUserName()
        binding.tvEmail.text = app.tokenManager.getUserEmail()

        if (BuildConfig.DEBUG) {
            binding.cardDebugServer.visibility = View.VISIBLE
            binding.etBaseUrl.setText(app.tokenManager.getBaseUrl())
            binding.btnSaveServerUrl.setOnClickListener {
                app.tokenManager.setDebugBaseUrl(binding.etBaseUrl.text?.toString().orEmpty())
                showCapsule("URL Debug diperbarui: ${app.tokenManager.getBaseUrl()}")
            }
        }

        if (isSuperadmin) {
            binding.layoutUserManagement.visibility = View.VISIBLE
            binding.rvUsers.layoutManager = LinearLayoutManager(this)
            binding.rvUsers.adapter = usersAdapter
            binding.btnAddAdmin.setOnClickListener { showAddAdminDialog() }
            viewModel.loadUsers()

            binding.layoutAuditLogs.visibility = View.VISIBLE
            binding.rvAuditLogs.layoutManager = LinearLayoutManager(this)
            binding.rvAuditLogs.adapter = auditLogsAdapter
            binding.btnRefreshAuditLogs.setOnClickListener { viewModel.loadAuditLogs() }
            viewModel.loadAuditLogs()
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari Aplikasi?")
                .setMessage("Sesi login dan token terenkripsi akan dihapus dari perangkat.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar") { _, _ -> viewModel.logout() }
                .show()
        }

        observeStates()
    }

    private fun observeStates() {
        lifecycleScope.launch {
            viewModel.usersState.collect { state ->
                when (state) {
                    is UiState.Loading -> binding.tvUsersError.visibility = View.GONE
                    is UiState.Success -> {
                        binding.tvUsersError.visibility = View.GONE
                        usersAdapter.submitList(state.data)
                    }
                    is UiState.Error -> {
                        binding.tvUsersError.visibility = View.VISIBLE
                        binding.tvUsersError.text = state.message
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.auditLogsState.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.tvAuditLogsStatus.visibility = View.VISIBLE
                        binding.tvAuditLogsStatus.text = "Memuat log keamanan..."
                    }
                    is UiState.Success -> {
                        auditLogsAdapter.submitList(state.data)
                        if (state.data.isEmpty()) {
                            binding.tvAuditLogsStatus.visibility = View.VISIBLE
                            binding.tvAuditLogsStatus.text = "Belum ada catatan log keamanan."
                        } else {
                            binding.tvAuditLogsStatus.visibility = View.GONE
                        }
                    }
                    is UiState.Error -> {
                        binding.tvAuditLogsStatus.visibility = View.VISIBLE
                        binding.tvAuditLogsStatus.text = state.message
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.feedback.collect { msg ->
                if (msg != null) {
                    showCapsule(msg)
                    viewModel.clearFeedback()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.loggedOut.collect { done ->
                if (done) {
                    val intent = Intent(this@AccountActivity, LoginActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun showAddAdminDialog() {
        val dialog = BottomSheetDialog(this)
        val b = DialogAddAdminBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(b.root)

        b.btnSave.setOnClickListener {
            val name = b.etName.text?.toString()?.trim().orEmpty()
            val email = b.etEmail.text?.toString()?.trim().orEmpty()
            val pass = b.etPassword.text?.toString().orEmpty()

            if (name.isEmpty() || email.isEmpty() || pass.length < 8) {
                CapsuleNotifier.show(dialog.window, this, "Isi nama, email, dan password minimal 8 karakter.", isError = true)
                return@setOnClickListener
            }
            viewModel.createAdmin(name, email, pass)
            dialog.dismiss()
        }

        dialog.show()
    }
}
