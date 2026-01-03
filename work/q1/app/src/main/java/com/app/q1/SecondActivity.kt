package com.app.q1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView

class SecondActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val tvMessage = findViewById<TextView>(R.id.tvMessage)

        val message = intent.getStringExtra("message")
        tvMessage.text = message
    }
}