package com.app.exercise1;

import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class DisplayActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_display);

        TextView tvDisplay = findViewById(R.id.tvDisplay);
        String name = getIntent().getStringExtra("name");
        String age = getIntent().getStringExtra("age");
        String hobby = getIntent().getStringExtra("hobby");
        tvDisplay.setText("Name: " + name + "\nAge: " + age + "\nHobby: " + hobby);
    }
}