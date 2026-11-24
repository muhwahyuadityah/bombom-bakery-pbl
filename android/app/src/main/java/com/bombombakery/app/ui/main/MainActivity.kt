package com.bombombakery.app.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bombombakery.app.BombomApp
import com.bombombakery.app.R
import com.bombombakery.app.core.util.applySystemBarInsets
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!app.tokenManager.isLoggedIn()) {
            redirectToLogin()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarInsets(applyBottom = false)

        binding.tvHeaderRole.text = if (app.tokenManager.isSuperadmin()) "SUPERADMIN" else "ADMIN"
        binding.btnAccount.setOnClickListener {
            startActivity(Intent(this, AccountActivity::class.java))
        }

        lifecycleScope.launch {
            app.tokenManager.sessionExpired.collect {
                redirectToLogin()
            }
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val (fragment, title) = when (item.itemId) {
                R.id.nav_dashboard -> DashboardFragment() to "Dashboard"
                R.id.nav_orders -> OrdersFragment() to "Pesanan"
                R.id.nav_inventory -> InventoryFragment() to "Stok"
                R.id.nav_products -> ProductsFragment() to "Produk"
                R.id.nav_reports -> ReportsFragment() to "Keuangan & Laporan"
                else -> return@setOnItemSelectedListener false
            }
            binding.tvHeaderSubtitle.text = title
            switchFragment(fragment)
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_dashboard
        }
    }

    fun selectTab(itemId: Int) {
        binding.bottomNav.selectedItemId = itemId
    }

    private fun switchFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
