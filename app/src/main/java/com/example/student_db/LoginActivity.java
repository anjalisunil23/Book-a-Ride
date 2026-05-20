package com.example.student_db;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast; // Import for Toast messages
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText; // For your input fields
// No need for TextInputLayout import here, just TextInputEditText

public class LoginActivity extends AppCompatActivity {

    // Declare UI components
    TextInputEditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister; // Already exists
    DatabaseHelper db; // Declare DatabaseHelper instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize DatabaseHelper
        db = new DatabaseHelper(this); // Crucial: Initialize your database helper

        // Initialize UI components by finding their IDs from activity_login.xml
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Set OnClickListener for the "Sign up" link
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });

        // Set OnClickListener for the Login Button
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get user input and trim whitespace
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                // Basic input validation
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                } else {
                    // Call the checkUserLogin method from your DatabaseHelper
                    boolean isValidLogin = db.checkUserLogin(email, password);

                    if (isValidLogin) {
                        Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        // Navigate to your HomeActivity or main screen
                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish(); // Finish LoginActivity to prevent going back to it with the back button
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}