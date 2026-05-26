package com.sahana.hastakala.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.sahana.hastakala.R
import com.sahana.hastakala.data.SaleEntity
import com.sahana.hastakala.databinding.ActivityIncomeLogBinding
import com.sahana.hastakala.databinding.ItemSaleBinding
import com.sahana.hastakala.utils.DateUtils
import com.sahana.hastakala.viewmodel.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

class IncomeLogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIncomeLogBinding
    private val viewModel: SaleViewModel by viewModels()
    private lateinit var adapter: SaleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIncomeLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackIncome.setOnClickListener { finish() }
        setupRecyclerView()
        setupFilterButtons()
        setupWhatsAppButton()
        loadToday()
    }

    // ── RecyclerView ───────────────────────────────────────────────────────
    private fun setupRecyclerView() {
        adapter = SaleAdapter()
        binding.recyclerSales.layoutManager = LinearLayoutManager(this)
        binding.recyclerSales.adapter = adapter

        // Swipe to delete
        val swipeHandler = object : androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback(
            0, androidx.recyclerview.widget.ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.adapterPosition
                val sale = adapter.getSaleAt(position)
                viewModel.deleteSale(sale)

                Snackbar.make(
                    binding.recyclerSales,
                    "Sale deleted!",
                    Snackbar.LENGTH_LONG
                ).setAction("UNDO") {
                    viewModel.insertSale(sale)
                }.show()
            }
        }
        androidx.recyclerview.widget.ItemTouchHelper(swipeHandler)
            .attachToRecyclerView(binding.recyclerSales)
    }

    // ── Edit Dialog ────────────────────────────────────────────────────────
    private fun showEditDialog(sale: SaleEntity) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_edit_sale, null)

        val etItem = dialogView.findViewById<EditText>(R.id.etEditItem)
        val etColor = dialogView.findViewById<EditText>(R.id.etEditColor)
        val etQty = dialogView.findViewById<EditText>(R.id.etEditQuantity)
        val etPrice = dialogView.findViewById<EditText>(R.id.etEditPrice)

        etItem.setText(sale.itemName)
        etColor.setText(sale.colorOrDesign)
        etQty.setText(sale.quantity.toString())
        etPrice.setText(sale.pricePerUnit.toString())

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Save Changes") { _, _ ->
                val newItem = etItem.text.toString().trim()
                val newColor = etColor.text.toString().trim()
                val newQty = etQty.text.toString().trim().toIntOrNull() ?: 1
                val newPrice = etPrice.text.toString().trim().toDoubleOrNull() ?: 0.0

                if (newItem.isEmpty() || newColor.isEmpty()) {
                    Toast.makeText(this,
                        "Fill all fields!",
                        Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val updatedSale = sale.copy(
                    itemName = newItem,
                    colorOrDesign = newColor,
                    quantity = newQty,
                    pricePerUnit = newPrice,
                    totalAmount = newPrice * newQty
                )
                viewModel.updateSale(updatedSale)
                Toast.makeText(this,
                    "Sale updated!",
                    Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ── WhatsApp ───────────────────────────────────────────────────────────
    private fun setupWhatsAppButton() {
        binding.btnWhatsApp.setOnClickListener {
            showWhatsAppDialog()
        }
    }

    private fun showWhatsAppDialog() {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_whatsapp, null)

        val etPhone = dialogView.findViewById<EditText>(R.id.etPhone)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val etItems = dialogView.findViewById<EditText>(R.id.etItems)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Send on WhatsApp") { _, _ ->
                val phone = etPhone.text.toString().trim()
                val name = etName.text.toString().trim()
                val amount = etAmount.text.toString().trim()
                val items = etItems.text.toString().trim()

                if (phone.isEmpty()) {
                    Toast.makeText(this,
                        "Enter phone number!",
                        Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                sendWhatsAppReminder(phone, name, amount, items)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun sendWhatsAppReminder(
        phone: String,
        name: String,
        amount: String,
        items: String
    ) {
        val customerName = if (name.isEmpty()) "Customer" else name
        val amountText = if (amount.isEmpty()) "" else "Amount Pending: Rs.$amount"
        val itemsText = if (items.isEmpty()) "" else "Items: $items"

        val message = "Hello $customerName!\n\n" +
                "Reminder from Hasta-Kala Shop.\n" +
                "$itemsText\n" +
                "$amountText\n\n" +
                "Please pay soon.\n" +
                "Thank you!"

        try {
            val formattedPhone = if (phone.startsWith("+")) {
                phone.replace(" ", "")
            } else {
                "+91${phone.replace(" ", "")}"
            }
            val uri = Uri.parse(
                "https://api.whatsapp.com/send?phone=$formattedPhone" +
                        "&text=${Uri.encode(message)}"
            )
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: Exception) {
            Toast.makeText(this,
                "WhatsApp not installed!",
                Toast.LENGTH_SHORT).show()
        }
    }

    // ── Filters ────────────────────────────────────────────────────────────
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

    private fun observeSales(start: Long, end: Long) {
        viewModel.getSalesByRange(start, end).observe(this) { sales ->
            adapter.submitList(sales ?: emptyList())
        }
        viewModel.getTotalIncome(start, end).observe(this) { total ->
            val amount = total ?: 0.0
            binding.tvTotalIncome.text = "₹ ${"%.2f".format(amount)}"
        }
    }

    private fun setupFilterButtons() {
        binding.btnToday.setOnClickListener { loadToday() }
        binding.btnWeek.setOnClickListener { loadWeek() }
        binding.btnMonth.setOnClickListener { loadMonth() }
    }

    private fun loadAllTime() {
        highlightButton("all")
        val start = 946684800000L
        val end = 4102444800000L
        observeSales(start, end)
    }

    private fun highlightButton(selected: String) {
        val active = ColorStateList.valueOf(Color.parseColor("#1B3A6B"))
        val inactive = ColorStateList.valueOf(Color.parseColor("#CBD5E1"))
        binding.btnToday.backgroundTintList = if (selected == "today") active else inactive
        binding.btnWeek.backgroundTintList = if (selected == "week") active else inactive
        binding.btnMonth.backgroundTintList = if (selected == "month") active else inactive
    }

    // ── Adapter ────────────────────────────────────────────────────────────
    inner class SaleAdapter : RecyclerView.Adapter<SaleAdapter.SaleViewHolder>() {

        private var list = listOf<SaleEntity>()

        fun getSaleAt(position: Int): SaleEntity = list[position]

        fun submitList(newList: List<SaleEntity>) {
            list = newList
            notifyDataSetChanged()
        }

        inner class SaleViewHolder(val b: ItemSaleBinding) :
            RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaleViewHolder {
            val b = ItemSaleBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return SaleViewHolder(b)
        }

        override fun onBindViewHolder(holder: SaleViewHolder, position: Int) {
            val sale = list[position]
            with(holder.b) {
                tvItemName.text = sale.itemName
                tvColorName.text = sale.colorOrDesign + " • " + sale.quantity + " qty"
                tvAmount.text = "₹" + sale.totalAmount.toInt()
                tvItemIcon.text = getEmoji(sale.itemName)
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                tvDate.text = sdf.format(Date(sale.saleDate))

                // Tap to edit
                root.setOnClickListener {
                    showEditDialog(sale)
                }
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