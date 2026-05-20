package com.example.student_db;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Image 1: Loading Screen (Splash)
        // Transitions to Signup screen after 3 seconds
        new Handler().postDelayed(() -> {
            startActivity(new Intent(MainActivity.this, SignupActivity.class));
            finish();
        }, 3000);
    }
}
