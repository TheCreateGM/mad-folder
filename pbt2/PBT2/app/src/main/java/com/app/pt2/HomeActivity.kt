package com.app.pt2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Home Screen Activity
 * Uses FrameLayout to overlay expense summary on a background image
 */
class HomeActivity : AppCompatActivity() {
    
    private lateinit var tvTotalAmount: TextView
    private lateinit var btnAddExpense: Button
    private lateinit var btnViewReport: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        
        // Initialize views
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        btnAddExpense = findViewById(R.id.btnAddExpense)
        btnViewReport = findViewById(R.id.btnViewReport)
        
        // Set sample total amount
        tvTotalAmount.text = "$32.50"
        
        // Set click listeners for navigation
        btnAddExpense.setOnClickListener {
            val intent = Intent(this, ExpenseEntryActivity::class.java)
            startActivity(intent)
        }
        
        btnViewReport.setOnClickListener {
            val intent = Intent(this, ExpenseReportActivity::class.java)
            startActivity(intent)
        }
    }
}
