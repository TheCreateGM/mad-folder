package com.app.q2

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity



class SecondActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val tvOutput = findViewById<TextView>(R.id.tvOutput)

        val tOutput = intent.getStringExtra("message")
        tvOutput.text = tOutput
    }
}