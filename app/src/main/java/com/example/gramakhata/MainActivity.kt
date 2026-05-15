package com.example.gramakhata

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    lateinit var listView: ListView
    lateinit var addButton: Button
    lateinit var adapter: ArrayAdapter<String>
    lateinit var prefs: SharedPreferences

    val customerList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listView = findViewById(R.id.customerListView)
        addButton = findViewById(R.id.addCustomerBtn)

        prefs = getSharedPreferences("KhataData", MODE_PRIVATE)

        loadCustomers()

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            customerList
        )

        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val name = customerList[position]
            val intent = Intent(this, CustomerDetailActivity::class.java)
            intent.putExtra("name", name)
            startActivity(intent)
        }

        addButton.setOnClickListener {
            showAddCustomerDialog()
        }
    }

    private fun showAddCustomerDialog() {
        val editText = EditText(this)
        editText.hint = "Enter customer name"

        android.app.AlertDialog.Builder(this)
            .setTitle("Add Customer")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->

                val name = editText.text.toString().trim()

                if (name.isNotEmpty()) {
                    customerList.add(name)
                    adapter.notifyDataSetChanged()
                    saveCustomers()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveCustomers() {
        prefs.edit().putString("customers", customerList.joinToString(",")).apply()
    }

    private fun loadCustomers() {
        val saved = prefs.getString("customers", "")

        if (!saved.isNullOrEmpty()) {
            customerList.clear()
            customerList.addAll(saved.split(","))
        } else {
            customerList.add("Ravi")
        }
    }
}