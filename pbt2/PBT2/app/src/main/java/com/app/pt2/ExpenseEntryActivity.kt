package com.app.pt2

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Expense Entry Screen Activity
 * Uses LinearLayout to arrange form fields vertically
 */
class ExpenseEntryActivity : AppCompatActivity() {
    
    private lateinit var etAmount: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var etDate: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnSave: Button
    
    private val calendar = Calendar.getInstance()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_expense_entry)
        
        // Initialize views
        etAmount = findViewById(R.id.etAmount)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        etDate = findViewById(R.id.etDate)
        etDescription = findViewById(R.id.etDescription)
        btnSave = findViewById(R.id.btnSave)
        
        // Setup category spinner
        setupCategorySpinner()
        
        // Setup date picker
        setupDatePicker()
        
        // Setup save button
        btnSave.setOnClickListener {
            saveExpense()
        }
    }
    
    private fun setupCategorySpinner() {
        val categories = arrayOf(
            getString(R.string.category_food),
            getString(R.string.category_transport),
            getString(R.string.category_entertainment),
            getString(R.string.category_utilities),
            getString(R.string.category_other)
        )
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter
    }
    
    private fun setupDatePicker() {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        etDate.setText(dateFormat.format(calendar.time))
        
        etDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    etDate.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }
    }
    
    private fun saveExpense() {
        val amount = etAmount.text.toString()
        val category = spinnerCategory.selectedItem.toString()
        val date = etDate.text.toString()
        val description = etDescription.text.toString()
        
        // Validate input
        if (amount.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (description.isEmpty()) {
            Toast.makeText(this, "Please enter a description", Toast.LENGTH_SHORT).show()
            return
        }
        
        // In a real app, save to database here
        Toast.makeText(
            this,
            "Expense saved: $$amount - $category",
            Toast.LENGTH_LONG
        ).show()
        
        // Clear form
        etAmount.text.clear()
        etDescription.text.clear()
        spinnerCategory.setSelection(0)
        
        // Return to home
        finish()
    }
}
