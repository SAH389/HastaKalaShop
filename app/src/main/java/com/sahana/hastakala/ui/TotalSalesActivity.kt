package com.sahana.hastakala.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sahana.hastakala.data.SaleEntity
import com.sahana.hastakala.databinding.ActivityTotalSalesBinding
import com.sahana.hastakala.databinding.ItemSaleBinding
import com.sahana.hastakala.utils.DateUtils
import com.sahana.hastakala.viewmodel.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

class TotalSalesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTotalSalesBinding
    private val viewModel: SaleViewModel by viewModels()
    private lateinit var adapter: TotalSalesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTotalSalesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackTotalSales.setOnClickListener { finish() }
        setupRecyclerView()
        setupFilterButtons()
        loadToday() // default
    }

    private fun setupRecyclerView() {
        adapter = TotalSalesAdapter()
        binding.recyclerTotalSales.layoutManager = LinearLayoutManager(this)
        binding.recyclerTotalSales.adapter = adapter
    }

    private fun loadToday() {
        highlightButton("today")
        observeSales(DateUtils.getStartOfDay(), DateUtils.getEndOfDay())
    }

    private fun loadWeek() {
        highlightButton("week")
        observeSales(DateUtils.getStartOfWeek(), DateUtils.getEndOfDay())
    }

    private fun loadMonth() {
        highlightButton("month")
        observeSales(DateUtils.getStartOfMonth(), DateUtils.getEndOfDay())
    }

    private fun loadAllTime() {
        highlightButton("all")
        // From year 2000 to year 2100
        val start = 946684800000L // Jan 1, 2000
        val end = 4102444800000L  // Jan 1, 2100
        observeSales(start, end)
    }

    private fun observeSales(start: Long, end: Long) {
        viewModel.getSalesByRange(start, end).observe(this) { sales ->
            val list = sales ?: emptyList()
            adapter.submitList(list)
            binding.tvTotalSalesCount.text = "${list.size} sales"
        }
        viewModel.getTotalIncome(start, end).observe(this) { total ->
            val amount = total ?: 0.0
            binding.tvTotalSalesIncome.text = "₹ ${"%.2f".format(amount)}"
        }
    }

    private fun setupFilterButtons() {
        binding.btnTodayTS.setOnClickListener { loadToday() }
        binding.btnWeekTS.setOnClickListener { loadWeek() }
        binding.btnMonthTS.setOnClickListener { loadMonth() }
    }

    private fun highlightButton(selected: String) {
        val active = ColorStateList.valueOf(Color.parseColor("#6B4C9A"))
        val inactive = ColorStateList.valueOf(Color.parseColor("#CBD5E1"))
        binding.btnTodayTS.backgroundTintList = if (selected == "today") active else inactive
        binding.btnWeekTS.backgroundTintList = if (selected == "week") active else inactive
        binding.btnMonthTS.backgroundTintList = if (selected == "month") active else inactive
    }

    inner class TotalSalesAdapter :
        RecyclerView.Adapter<TotalSalesAdapter.ViewHolder>() {

        private var list = listOf<SaleEntity>()

        fun submitList(newList: List<SaleEntity>) {
            list = newList
            notifyDataSetChanged()
        }

        inner class ViewHolder(val b: ItemSaleBinding) :
            RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemSaleBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val sale = list[position]
            with(holder.b) {
                tvItemName.text = sale.itemName
                tvColorName.text = sale.colorOrDesign + " • " + sale.quantity + " qty"
                tvAmount.text = "₹" + sale.totalAmount.toInt()
                tvItemIcon.text = getEmoji(sale.itemName)
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                tvDate.text = sdf.format(Date(sale.saleDate))
            }
        }

        override fun getItemCount() = list.size

        private fun getEmoji(itemName: String): String {
            return when (itemName) {
                "Fiber Bag" -> "🛍️"
                "Keychain" -> "🔑"
                "Basket" -> "🧺"
                "Clay Pot" -> "🏺"
                "Beads" -> "📿"
                else -> "🎀"
            }
        }
    }
}