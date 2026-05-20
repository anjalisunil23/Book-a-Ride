package com.example.student_db;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import java.util.Calendar;

public class HomeActivity extends AppCompatActivity {
    DrawerLayout drawerLayout;
    ImageButton btnMenu;
    EditText etPickup, etDestination, etDate, etTime;
    Spinner spinnerVehicle;
    Button btnSearchRide;
    ListView lvMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawer_layout);
        btnMenu = findViewById(R.id.btnMenu);
        etPickup = findViewById(R.id.etPickup);
        etDestination = findViewById(R.id.etDestination);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        spinnerVehicle = findViewById(R.id.spinnerVehicle);
        btnSearchRide = findViewById(R.id.btnSearchRide);
        lvMenu = findViewById(R.id.lvMenu);

        // Vehicle Spinner setup
        String[] vehicles = {"Choose vehicle", "Sedan", "SUV", "Bike", "Luxury"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vehicles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehicle.setAdapter(adapter);

        // Sidebar Menu setup
        String[] menuItems = {"Home", "Ride History", "Profile", "Payment Methods", "Settings", "Help & Support", "Logout"};
        ArrayAdapter<String> menuAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, menuItems);
        lvMenu.setAdapter(menuAdapter);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        lvMenu.setOnItemClickListener((parent, view, position, id) -> {
            String selected = menuItems[position];
            if (selected.equals("Ride History")) {
                startActivity(new Intent(HomeActivity.this, RideHistoryActivity.class));
            } else if (selected.equals("Logout")) {
                startActivity(new Intent(HomeActivity.this, SignupActivity.class));
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        // Date Picker
        etDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> 
                etDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year), 
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Time Picker
        etTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> 
                etTime.setText(hourOfDay + ":" + minute), 
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        // Search Ride button
        btnSearchRide.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BookRideActivity.class);
            intent.putExtra("pickup", etPickup.getText().toString());
            intent.putExtra("dest", etDestination.getText().toString());
            intent.putExtra("date", etDate.getText().toString());
            intent.putExtra("time", etTime.getText().toString());
            intent.putExtra("vehicle", spinnerVehicle.getSelectedItem().toString());
            startActivity(intent);
        });
    }
}
