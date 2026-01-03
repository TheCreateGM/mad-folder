package com.example.androidstuff // Or your actual package name

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.androidstuff.databinding.ActivityMainBinding

// Note: We change from ComponentActivity to AppCompatActivity for better compatibility
class MainActivity : AppCompatActivity() {

    // 1. Declare a variable for the binding class.
    // The class name is generated from your XML file name (activity_main.xml -> ActivityMainBinding)
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This line is optional but good to keep. It allows your app to draw behind the system bars.
        // enableEdgeToEdge() // You can keep or remove this. For simplicity, let's comment it out.

        // 2. Inflate the layout using the binding class and get the root view
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root

        // 3. Set the content view of the activity to be the root view of the layout
        setContentView(view)

        // 4. Set up the click listeners for the buttons
        // You can now access all views with an ID from your XML via the 'binding' variable
        binding.btnAddExpense.setOnClickListener {
            // Create an Intent to launch ExpenseEntryActivity
            val intent = Intent(this, ExpenseEntryActivity::class.java)
            startActivity(intent)
        }

        binding.btnViewReports.setOnClickListener {
            // Create an Intent to launch ExpenseReportActivity
            val intent = Intent(this, ExpenseReportActivity::class.java)
            startActivity(intent)
        }
    }
}