package com.bombombakery.app.ui.reports

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.CapsuleNotifier
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.ui.showCapsule
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.core.util.UiState
import com.bombombakery.app.core.util.simpleVmFactory
import com.bombombakery.app.data.repository.ReportRepository
import com.bombombakery.app.databinding.DialogAddExpenseBinding
import com.bombombakery.app.databinding.FragmentReportsBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

class ReportsFragment : Fragment() {

    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { requireActivity().application as BombomApp }
    private val isSuperadmin by lazy { app.tokenManager.isSuperadmin() }

    private val viewModel: ReportsViewModel by viewModels {
        simpleVmFactory { ReportsViewModel(ReportRepository(app.apiClient), isSuperadmin) }
    }

    private val channelAdapter = ChannelSalesAdapter()
    private val expenseAdapter = ExpenseAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (isSuperadmin) {
            binding.chipGroupSection.visibility = View.VISIBLE
            binding.cardAdminRestricted.visibility = View.GONE
            showSalesTab(true)
        } else {
            binding.chipGroupSection.visibility = View.GONE
            binding.cardAdminRestricted.visibility = View.VISIBLE
            showSalesTab(false)
        }

        binding.chipGroupSection.setOnCheckedStateChangeListener { _, checkedIds ->
            if (!isSuperadmin) return@setOnCheckedStateChangeListener
            showSalesTab(checkedIds.firstOrNull() != R.id.chipTabExpenses)
        }

        binding.rvChannelSales.layoutManager = LinearLayoutManager(requireContext())
        binding.rvChannelSales.adapter = channelAdapter

        binding.rvExpenses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvExpenses.adapter = expenseAdapter

        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

        binding.chipGroupPeriod.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipToday -> viewModel.setDaysRange(0)
                R.id.chip30Days -> viewModel.setDaysRange(29)
                else -> viewModel.setDaysRange(6)
            }
        }

        MotionSupport.attachTactilePress(binding.btnExportExcel, binding.btnAddExpense)
        binding.btnExportExcel.setOnClickListener {
            binding.btnExportExcel.isEnabled = false
            binding.btnExportExcel.text = "Menyiapkan file Excel..."
            val exportDir = File(requireContext().cacheDir, "exports")
            viewModel.exportExcel(exportDir)
        }

        binding.btnAddExpense.setOnClickListener { showAddExpenseSheet() }

        observeStates()
    }

    private fun showSalesTab(showSales: Boolean) {
        binding.layoutSuperadminSummary.visibility = if (showSales && isSuperadmin) View.VISIBLE else View.GONE
        binding.layoutExpensesSection.visibility = if (showSales && isSuperadmin) View.GONE else View.VISIBLE
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.swipeRefresh.isRefreshing = true
                        binding.tvErrorBanner.visibility = View.GONE
                    }
                    is UiState.Success -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.GONE

                        val summary = state.data.summary
                        if (summary != null) {
                            binding.tvTotalSales.text = Formatters.rupiah(summary.totalSales)
                            binding.tvCompletedOrders.text = "${summary.completedOrdersCount} pesanan selesai"
                            binding.tvTotalExpenses.text = Formatters.rupiah(summary.totalExpenses)
                            binding.tvPeriodRange.text = "${summary.period.from} s.d. ${summary.period.to}"

                            channelAdapter.submitList(summary.salesByChannel)
                            binding.tvTopVariants.text = summary.topVariants.mapIndexed { idx, v ->
                                "${idx + 1}. ${v.productName} (${v.variantName}) — ${v.totalQuantity} pcs (${Formatters.rupiah(v.totalSales)})"
                            }.joinToString("\n").ifEmpty { "Belum ada penjualan selesai pada periode ini." }
                        }

                        expenseAdapter.submitList(state.data.expenses)
                        binding.tvEmptyExpenses.visibility =
                            if (state.data.expenses.isEmpty()) View.VISIBLE else View.GONE
                    }
                    is UiState.Error -> {
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvErrorBanner.visibility = View.VISIBLE
                        binding.tvErrorBanner.text = state.message
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.feedback.collect { msg ->
                if (msg != null) {
                    resetExportButton()
                    showCapsule(msg)
                    viewModel.clearFeedback()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.exportedFile.collect { file ->
                if (file != null) {
                    viewModel.clearExportedFile()
                    val savedToDownloads = withContext(Dispatchers.IO) {
                        saveToDownloadsIfSupported(requireContext(), file)
                    }
                    resetExportButton()
                    if (savedToDownloads) {
                        showCapsule("Laporan disimpan di Downloads (${file.name}).")
                    }
                    shareExcelFile(file)
                }
            }
        }
    }

    private fun resetExportButton() {
        binding.btnExportExcel.isEnabled = true
        binding.btnExportExcel.text = "Unduh Laporan Excel (.xlsx)"
    }

    private fun saveToDownloadsIfSupported(ctx: Context, file: File): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return runCatching {
            val resolver = ctx.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, file.name)
                put(
                    MediaStore.Downloads.MIME_TYPE,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                )
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
            } ?: return false
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        }.getOrDefault(false)
    }

    private fun shareExcelFile(file: File) {
        val ctx = requireContext()
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Simpan atau Bagikan Laporan Excel"))
    }

    private fun showAddExpenseSheet() {
        val ctx = requireContext()
        val dialog = BottomSheetDialog(ctx)
        val b = DialogAddExpenseBinding.inflate(LayoutInflater.from(ctx))
        dialog.setContentView(b.root)

        b.etExpenseDate.setText(LocalDate.now().toString())

        b.btnSave.setOnClickListener {
            val category = b.etCategory.text?.toString()?.trim().orEmpty()
            val desc = b.etDescription.text?.toString()?.trim().orEmpty()
            val amount = b.etAmount.text?.toString()?.trim()?.toIntOrNull()
            val date = b.etExpenseDate.text?.toString()?.trim().orEmpty()

            if (category.isEmpty() || desc.isEmpty() || amount == null || amount <= 0 || date.isEmpty()) {
                CapsuleNotifier.show(dialog.window, ctx, "Lengkapi kategori, deskripsi, nominal, dan tanggal.", isError = true)
                return@setOnClickListener
            }
            viewModel.createExpense(category, desc, amount, date)
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
