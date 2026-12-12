package com.bombombakery.app.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.ui.MotionSupport
import com.bombombakery.app.core.ui.showCapsule
import com.bombombakery.app.core.util.enableWarmEdgeToEdge
import com.bombombakery.app.databinding.ActivityMainBinding
import com.bombombakery.app.ui.dashboard.DashboardFragment
import com.bombombakery.app.ui.inventory.InventoryFragment
import com.bombombakery.app.ui.login.LoginActivity
import com.bombombakery.app.ui.orders.OrdersFragment
import com.bombombakery.app.ui.products.ProductsFragment
import com.bombombakery.app.ui.reports.ReportsFragment
import com.bombombakery.app.ui.settings.AccountActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val app by lazy { application as BombomApp }
    private var currentTabId: Int = R.id.nav_dashboard

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableWarmEdgeToEdge()

        if (!app.tokenManager.isLoggedIn()) {
            redirectToLogin()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyMainInsets()

        binding.tvHeaderRole.text = if (app.tokenManager.isSuperadmin()) "SUPERADMIN" else "ADMIN"
        MotionSupport.attachTactilePress(binding.btnAccount, binding.btnNotification)

        binding.btnAccount.setOnClickListener {
            startActivity(Intent(this, AccountActivity::class.java))
        }
        binding.btnNotification.setOnClickListener {
            showCapsule("Shift aktif: pantau pesanan menunggu & stok menipis.")
            selectTab(R.id.nav_inventory)
        }

        lifecycleScope.launch {
            app.tokenManager.sessionExpired.collect {
                redirectToLogin()
            }
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val (fragment, title) = when (item.itemId) {
                R.id.nav_dashboard -> DashboardFragment() to "Dashboard Operasional"
                R.id.nav_orders -> OrdersFragment() to "Antrean Pesanan"
                R.id.nav_inventory -> InventoryFragment() to "Inventaris & Stok"
                R.id.nav_products -> ProductsFragment() to "Katalog & Harga"
                R.id.nav_reports -> ReportsFragment() to "Laporan & Pengeluaran"
                else -> return@setOnItemSelectedListener false
            }
            binding.tvHeaderSubtitle.text = title
            val animate = item.itemId != currentTabId && !MotionSupport.isReduceMotion(this)
            currentTabId = item.itemId
            switchFragment(fragment, animate)
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_dashboard
        }
    }

    fun selectTab(itemId: Int) {
        binding.bottomNav.selectedItemId = itemId
    }

    private fun applyMainInsets() {
        val headerBaseTop = binding.topHeaderBar.paddingTop
        val navBaseBottom = binding.floatingNavContainer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            binding.topHeaderBar.setPadding(
                binding.topHeaderBar.paddingLeft,
                headerBaseTop + bars.top,
                binding.topHeaderBar.paddingRight,
                binding.topHeaderBar.paddingBottom,
            )
            binding.floatingNavContainer.setPadding(
                binding.floatingNavContainer.paddingLeft,
                binding.floatingNavContainer.paddingTop,
                binding.floatingNavContainer.paddingRight,
                navBaseBottom + bars.bottom,
            )
            insets
        }
        // Keep horizontal corner-clearance padding while blocking duplicate gesture-bar bottom padding
        val navHorizontalPadding = binding.bottomNav.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { view, _ ->
            view.setPadding(navHorizontalPadding, 0, navHorizontalPadding, 0)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun switchFragment(fragment: Fragment, animate: Boolean) {
        val tx = supportFragmentManager.beginTransaction()
        if (animate) {
            tx.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
        }
        tx.replace(R.id.fragmentContainer, fragment).commit()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
