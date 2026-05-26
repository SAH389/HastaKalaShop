package com.sahana.hastakala.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import com.sahana.hastakala.R
import com.sahana.hastakala.databinding.FragmentDashboardBinding
import com.sahana.hastakala.viewmodel.SaleViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: FragmentDashboardBinding
    private val viewModel: SaleViewModel by viewModels()

    private var salesSummary = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCharts()
        observeData()
        binding.btnBackDashboard.setOnClickListener { finish() }
        binding.btnGetInsight.setOnClickListener { getAiInsight() }
    }

    private fun setupCharts() {
        val textColor = ContextCompat.getColor(this, R.color.text_primary)
        
        binding.pieChart.apply {
            description.isEnabled = false
            isRotationEnabled = true
            legend.isEnabled = true
            legend.textColor = textColor
            setEntryLabelColor(textColor)
            setEntryLabelTextSize(12f)
            setHoleColor(Color.TRANSPARENT)
        }
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled = true
            legend.textColor = textColor
            xAxis.granularity = 1f
            xAxis.textColor = textColor
            axisLeft.textColor = textColor
            axisRight.isEnabled = false
        }
    }

    private fun observeData() {
        val textColor = ContextCompat.getColor(this, R.color.text_primary)
        
        viewModel.bestSellers.observe(this) { list ->
            if (list.isNullOrEmpty()) {
                salesSummary = ""
                binding.pieChart.clear()
                binding.barChart.clear()
                binding.tvAiInsight.text = "Add some sales to see insights!"
                return@observe
            }

            // Build sales summary for offline logic
            val summary = StringBuilder("My sales data: ")
            list.forEach { result ->
                summary.append("${result.itemName} in ${result.colorOrDesign}: ${result.totalQty} sold. ")
            }
            salesSummary = summary.toString()

            // PIE CHART
            val pieEntries = mutableListOf<PieEntry>()
            val itemMap = mutableMapOf<String, Int>()
            list.forEach { result ->
                itemMap[result.itemName] =
                    (itemMap[result.itemName] ?: 0) + result.totalQty
            }
            itemMap.forEach { (item, qty) ->
                pieEntries.add(PieEntry(qty.toFloat(), item))
            }
            val pieDataSet = PieDataSet(pieEntries, "Products").apply {
                colors = ColorTemplate.MATERIAL_COLORS.toList()
                valueTextSize = 14f
                valueTextColor = textColor
            }
            binding.pieChart.data = PieData(pieDataSet)
            binding.pieChart.invalidate()

            // BAR CHART
            val barEntries = mutableListOf<BarEntry>()
            val colorMap = mutableMapOf<String, Int>()
            list.forEach { result ->
                colorMap[result.colorOrDesign] =
                    (colorMap[result.colorOrDesign] ?: 0) + result.totalQty
            }
            colorMap.entries.forEachIndexed { index, entry ->
                barEntries.add(BarEntry(index.toFloat(), entry.value.toFloat()))
            }
            val barDataSet = BarDataSet(barEntries, "Colors").apply {
                colors = ColorTemplate.COLORFUL_COLORS.toList()
                valueTextSize = 12f
                valueTextColor = textColor
            }
            binding.barChart.data = BarData(barDataSet)
            binding.barChart.invalidate()
        }
    }

    private fun getAiInsight() {
        if (salesSummary.isEmpty()) {
            binding.tvAiInsight.text = "⚠️ No sales data yet! Add some sales first."
            return
        }

        // Show loading simulation
        binding.progressAi.visibility = View.VISIBLE
        binding.btnGetInsight.isEnabled = false
        binding.tvAiInsight.text = "🤖 Analyzing your sales..."

        lifecycleScope.launch {
            // Simulate AI processing delay (1.5 seconds)
            delay(1500)
            
            val insight = generateLocalInsight()
            
            withContext(Dispatchers.Main) {
                binding.tvAiInsight.text = "💡 $insight"
                binding.progressAi.visibility = View.GONE
                binding.btnGetInsight.isEnabled = true
            }
        }
    }

    private fun generateLocalInsight(): String {
        val list = viewModel.bestSellers.value
        if (list.isNullOrEmpty()) return "Keep adding sales to get personalized insights!"

        // Find the top seller
        val top = list.maxByOrNull { it.totalQty } ?: return "You're off to a great start! Keep selling."
        
        // Find the most popular color
        val colorCounts = list.groupBy { it.colorOrDesign }
            .mapValues { it.value.sumOf { s -> s.totalQty } }
        val topColor = colorCounts.maxByOrNull { it.value }?.key
        
        val suggestions = mutableListOf<String>()
        suggestions.add("Your ${top.itemName} is currently your #1 product with ${top.totalQty} units sold. Consider increasing your inventory!")
        
        if (topColor != null) {
            suggestions.add("Customers seem to prefer the $topColor design. Try adding more items in this color scheme to increase profit.")
        }
        
        suggestions.add("Insight: Demand for ${top.itemName} is high. Expansion in this category might attract even more customers.")
        suggestions.add("Tip: Your ${top.itemName} (${top.colorOrDesign}) is trending. A small promotion could boost sales even further.")

        return suggestions.random()
    }
}