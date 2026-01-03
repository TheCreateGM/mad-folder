package com.app.pt2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Expense Report Screen Activity
 * Uses TableLayout to display expense list
 * Uses GridLayout to show category summary
 */
class ExpenseReportActivity : AppCompatActivity() {
    
    private lateinit var btnFilterDate: Button
    private lateinit var btnFilterCategory: Button
    private lateinit var tvFoodAmount: TextView
    private lateinit var tvTransportAmount: TextView
    private lateinit var tvEntertainmentAmount: TextView
    private lateinit var tvUtilitiesAmount: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_expense_report)
        
        // Initialize views
        btnFilterDate = findViewById(R.id.btnFilterDate)
        btnFilterCategory = findViewById(R.id.btnFilterCategory)
        tvFoodAmount = findViewById(R.id.tvFoodAmount)
        tvTransportAmount = findViewById(R.id.tvTransportAmount)
        tvEntertainmentAmount = findViewById(R.id.tvEntertainmentAmount)
        tvUtilitiesAmount = findViewById(R.id.tvUtilitiesAmount)
        
        // Load sample data
        loadCategorySummary()
        
        // Setup filter buttons
        btnFilterDate.setOnClickListener {
            Toast.makeText(this, "Filter by Date clicked", Toast.LENGTH_SHORT).show()
            // In a real app, show date picker dialog and filter expenses
        }
        
        btnFilterCategory.setOnClickListener {
            Toast.makeText(this, "Filter by Category clicked", Toast.LENGTH_SHORT).show()
            // In a real app, show category selection dialog and filter expenses
        }
    }
    
    private fun loadCategorySummary() {
        // Sample data - in a real app, calculate from database
        tvFoodAmount.text = "$15.50"
        tvTransportAmount.text = "$5.00"
        tvEntertainmentAmount.text = "$12.00"
        tvUtilitiesAmount.text = "$0.00"
    }
}
