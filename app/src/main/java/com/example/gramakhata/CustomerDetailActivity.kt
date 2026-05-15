package com.example.gramakhata

import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class CustomerDetailActivity : AppCompatActivity() {

    lateinit var customerNameText: TextView
    lateinit var givenText: TextView
    lateinit var paidText: TextView
    lateinit var balanceText: TextView
    lateinit var addCreditBtn: Button
    lateinit var addPaymentBtn: Button
    lateinit var shareBtn: Button
    lateinit var historyListView: ListView

    lateinit var prefs: SharedPreferences

    var totalGiven = 0
    var totalPaid = 0
    var customerName = ""

    val historyList = ArrayList<String>()
    lateinit var historyAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_detail)

        customerNameText = findViewById(R.id.customerNameText)
        givenText = findViewById(R.id.givenText)
        paidText = findViewById(R.id.paidText)
        balanceText = findViewById(R.id.balanceText)
        addCreditBtn = findViewById(R.id.addCreditBtn)
        addPaymentBtn = findViewById(R.id.addPaymentBtn)
        shareBtn = findViewById(R.id.shareBtn)
        historyListView = findViewById(R.id.historyListView)

        prefs = getSharedPreferences("KhataData", MODE_PRIVATE)

        customerName = intent.getStringExtra("name") ?: "Customer"
        customerNameText.text = customerName

        historyAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            historyList
        )

        historyListView.adapter = historyAdapter

        loadData()
        updateUI()

        addCreditBtn.setOnClickListener { showAmountDialog(true) }
        addPaymentBtn.setOnClickListener { showAmountDialog(false) }

        shareBtn.setOnClickListener {
            shareStatement()
        }
    }

    private fun showAmountDialog(isCredit: Boolean) {

        val editText = EditText(this)
        editText.hint = "Enter Amount"
        editText.inputType = InputType.TYPE_CLASS_NUMBER

        AlertDialog.Builder(this)
            .setTitle(if (isCredit) "Add Credit" else "Add Payment")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->

                val text = editText.text.toString()

                if (text.isNotEmpty()) {

                    val amount = text.toInt()

                    // 🕒 Get current date & time
                    val currentTime = SimpleDateFormat(
                        "dd MMM yyyy, hh:mm a",
                        Locale.getDefault()
                    ).format(Date())

                    if (isCredit) {
                        totalGiven += amount
                        historyList.add("$currentTime — Credit ₹$amount")
                    } else {
                        totalPaid += amount
                        historyList.add("$currentTime — Payment ₹$amount")
                    }

                    saveData()
                    historyAdapter.notifyDataSetChanged()
                    updateUI()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun shareStatement() {

        val balance = totalGiven - totalPaid

        val message = """
Hello $customerName,

Your account summary:

Total Given: ₹$totalGiven
Total Paid: ₹$totalPaid
Balance Due: ₹$balance

History:
${historyList.joinToString("\n")}
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, message)

        startActivity(Intent.createChooser(intent, "Send via"))
    }

    private fun updateUI() {

        val balance = totalGiven - totalPaid

        givenText.text = "Total Given: ₹$totalGiven"
        paidText.text = "Total Paid: ₹$totalPaid"
        balanceText.text = "Balance: ₹$balance"
    }

    private fun saveData() {
        prefs.edit()
            .putInt("${customerName}_given", totalGiven)
            .putInt("${customerName}_paid", totalPaid)
            .putString("${customerName}_history", historyList.joinToString("|"))
            .apply()
    }

    private fun loadData() {

        totalGiven = prefs.getInt("${customerName}_given", 0)
        totalPaid = prefs.getInt("${customerName}_paid", 0)

        val saved = prefs.getString("${customerName}_history", "")

        if (!saved.isNullOrEmpty()) {
            historyList.clear()
            historyList.addAll(saved.split("|"))
        }
    }
}