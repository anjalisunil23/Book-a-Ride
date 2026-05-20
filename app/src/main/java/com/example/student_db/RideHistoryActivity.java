package com.example.student_db;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class RideHistoryActivity extends AppCompatActivity {
    ListView lvRideHistory;
    ImageButton btnBack;
    DatabaseHelper db;
    ArrayList<Ride> rideList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_history);

        db = new DatabaseHelper(this);
        lvRideHistory = findViewById(R.id.lvRideHistory);
        btnBack = findViewById(R.id.btnHistoryBack);
        rideList = new ArrayList<>();

        btnBack.setOnClickListener(v -> finish());

        loadRides();
    }

    private void loadRides() {
        Cursor cursor = db.getAllRides();
        if (cursor.moveToFirst()) {
            do {
                rideList.add(new Ride(
                        cursor.getString(1), // Pickup
                        cursor.getString(2), // Dest
                        cursor.getString(3), // Date
                        cursor.getString(4), // Time
                        cursor.getString(6)  // Fare
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        lvRideHistory.setAdapter(new RideAdapter());
    }

    class Ride {
        String pickup, dest, date, time, fare;
        Ride(String p, String d, String dt, String t, String f) {
            this.pickup = p; this.dest = d; this.date = dt; this.time = t; this.fare = f;
        }
    }

    class RideAdapter extends BaseAdapter {
        @Override
        public int getCount() { return rideList.size(); }
        @Override
        public Object getItem(int position) { return rideList.get(position); }
        @Override
        public long getItemId(int position) { return position; }
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(RideHistoryActivity.this).inflate(R.layout.item_ride, parent, false);
            }
            Ride ride = rideList.get(position);
            ((TextView)convertView.findViewById(R.id.tvHistPickup)).setText(ride.pickup);
            ((TextView)convertView.findViewById(R.id.tvHistDest)).setText(ride.dest);
            ((TextView)convertView.findViewById(R.id.tvHistDateTime)).setText(ride.date + ", " + ride.time);
            ((TextView)convertView.findViewById(R.id.tvHistFare)).setText(ride.fare);
            return convertView;
        }
    }
}
