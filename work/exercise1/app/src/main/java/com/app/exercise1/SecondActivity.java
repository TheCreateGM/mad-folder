package com.app.exercise1;

import android.os.Bundle;
import android.content.Intent;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;
import android.widget.EditText;

public class SecondActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_second);

        EditText etName = findViewById(R.id.PetName);
        EditText etAge = findViewById(R.id.PetAge);
        EditText etHobby = findViewById(R.id.PetHobby);

        Button btnDisplay = findViewById(R.id.btnDisplay);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnExit = findViewById(R.id.btnExit);

        btnDisplay.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String age = etAge.getText().toString();
            String hobby = etHobby.getText().toString();

            Intent intent = new Intent(SecondActivity.this, DisplayActivity.class);
            intent.putExtra("name", name);
            intent.putExtra("age", age);
            intent.putExtra("hobby", hobby);
            startActivity(intent);
        });

        btnBack.setOnClickListener(v -> {
            finish();
        });

        btnExit.setOnClickListener(v -> {
            finishAffinity();
        });
    }
}