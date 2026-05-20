package com.example.student_db;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BookRideActivity extends AppCompatActivity {
    EditText etPickup, etDest, etDate, etTime, etVehicle;
    TextView tvFare;
    Button btnConfirm, btnCancel;
    ImageButton btnBack;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_ride);

        db = new DatabaseHelper(this);
        etPickup = findViewById(R.id.etBookPickup);
        etDest = findViewById(R.id.etBookDest);
        etDate = findViewById(R.id.etBookDate);
        etTime = findViewById(R.id.etBookTime);
        etVehicle = findViewById(R.id.etBookVehicle);
        tvFare = findViewById(R.id.tvFare);
        btnConfirm = findViewById(R.id.btnConfirmRide);
        btnCancel = findViewById(R.id.btnCancel);
        btnBack = findViewById(R.id.btnBack);

        // Get data from Intent
        Intent intent = getIntent();
        etPickup.setText(intent.getStringExtra("pickup"));
        etDest.setText(intent.getStringExtra("dest"));
        etDate.setText(intent.getStringExtra("date"));
        etTime.setText(intent.getStringExtra("time"));
        etVehicle.setText(intent.getStringExtra("vehicle"));

        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        btnConfirm.setOnClickListener(v -> {
            boolean isInserted = db.insertRide(
                    etPickup.getText().toString(),
                    etDest.getText().toString(),
                    etDate.getText().toString(),
                    etTime.getText().toString(),
                    etVehicle.getText().toString(),
                    tvFare.getText().toString(),
                    "Completed"
            );

            if (isInserted) {
                Toast.makeText(this, "Ride Confirmed!", Toast.LENGTH_LONG).show();
                Intent hIntent = new Intent(BookRideActivity.this, RideHistoryActivity.class);
                startActivity(hIntent);
                finish();
            } else {
                Toast.makeText(this, "Booking Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
