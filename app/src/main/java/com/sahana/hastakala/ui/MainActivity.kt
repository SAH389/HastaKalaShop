package com.sahana.hastakala.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.sahana.hastakala.databinding.ActivityMainBinding
import com.sahana.hastakala.utils.DateUtils
import com.sahana.hastakala.viewmodel.SaleViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: SaleViewModel by viewModels()
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load dark mode preference
        prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean("dark_mode", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateDarkModeIcon(isDarkMode)
        setupObservers()
        setupClickListeners()
    }

    private fun updateDarkModeIcon(isDarkMode: Boolean) {
        binding.btnDarkMode.text = if (isDarkMode) "☀️" else "🌙"
    }

    private fun setupObservers() {
        // Today's earnings
        val start = DateUtils.getStartOfDay()
        val end = DateUtils.getEndOfDay()

        viewModel.getTotalIncome(start, end).observe(this) { total ->
            val amount = total ?: 0.0
            binding.tvTodayEarnings.text = "₹ %.2f".format(amount)
        }

        // Today's sales count
        viewModel.getSalesByRange(start, end).observe(this) { sales ->
            val count = sales?.size ?: 0
            binding.tvTodaySalesCount.text = "$count sales today"

            if (count > 10) {
                binding.cardStockAlert.visibility = android.view.View.VISIBLE
                binding.tvStockAlert.text = "🔥 High sales today! Make sure stock is ready."
            }
        }

        // Best seller
        viewModel.bestSellers.observe(this) { list ->
            if (!list.isNullOrEmpty()) {
                val best = list[0]
                binding.tvBestSeller.text = "${best.itemName} — ${best.colorOrDesign}"
                binding.tvBestSellerCount.text = "Sold ${best.totalQty} units total"
            } else {
                binding.tvBestSeller.text = "No sales yet"
                binding.tvBestSellerCount.text = ""
            }
        }
    }

    private fun setupClickListeners() {
        // Dark Mode Toggle
        binding.btnDarkMode.setOnClickListener {
            val isDarkMode = prefs.getBoolean("dark_mode", false)
            val newMode = !isDarkMode
            prefs.edit().putBoolean("dark_mode", newMode).apply()

            if (newMode) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            // Recreate activity to apply theme
            recreate()
        }

        // New Sale
        binding.cardNewSale.setOnClickListener {
            startActivity(Intent(this, NewSaleActivity::class.java))
        }

        // Dashboard
        binding.cardDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        // Income Log
        binding.cardIncomeLog.setOnClickListener {
            startActivity(Intent(this, IncomeLogActivity::class.java))
        }

        // Total Sales
        binding.cardTotalSales.setOnClickListener {
            startActivity(Intent(this, TotalSalesActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        setupObservers()
    }
}