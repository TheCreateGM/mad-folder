package com.example.androidstuff // Your package name

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.androidstuff.databinding.ActivityExpenseEntryBinding // Import the binding class

class ExpenseEntryActivity : AppCompatActivity() {

    // Declare a variable for the binding class
    private lateinit var binding: ActivityExpenseEntryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This is the new edge-to-edge boilerplate, leave it as is.
        // enableEdgeToEdge() // You can uncomment this if you want to try edge-to-edge display

        // Inflate the layout using View Binding
        binding = ActivityExpenseEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The boilerplate code for handling insets now uses the binding's root view
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Add the listener for your save button using the binding object
        binding.btnSaveExpense.setOnClickListener {
            // In a real app, you would save the data here.
            // For this demo, we'll just show a message.
            Toast.makeText(this, "Expense Saved!", Toast.LENGTH_SHORT).show()

            // Go back to the previous screen
            finish()
        }
    }
}