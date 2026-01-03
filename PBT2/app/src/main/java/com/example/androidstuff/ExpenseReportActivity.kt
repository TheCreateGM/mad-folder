package com.example.androidstuff // Your package name

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.androidstuff.databinding.ActivityExpenseReportBinding // Import the binding class

class ExpenseReportActivity : AppCompatActivity() {

    // Declare a variable for the binding class
    private lateinit var binding: ActivityExpenseReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This is the new edge-to-edge boilerplate, leave it as is.
        // enableEdgeToEdge() // You can uncomment this if you want to try edge-to-edge display

        // Inflate the layout using View Binding
        binding = ActivityExpenseReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The boilerplate code for handling insets now uses the binding's root view
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // For this screen, we are just displaying data, so no other logic
        // like button listeners is needed in onCreate.
    }
}