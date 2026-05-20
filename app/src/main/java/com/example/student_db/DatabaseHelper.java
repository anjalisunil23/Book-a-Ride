package com.example.student_db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log; // Import for debugging

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper"; // Tag for Logcat messages

    public static final String DATABASE_NAME = "BookARide.db";
    // *** Increment DATABASE_VERSION to 3 to trigger onUpgrade ***
    public static final int DATABASE_VERSION = 3;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "full_name"; // Actual column name "full_name"
    public static final String COL_USER_EMAIL = "email";     // Actual column name "email"
    public static final String COL_USER_PASS = "password";   // Actual column name "password"
    public static final String COL_USER_PHONE = "phone";     // Actual column name "phone"
    public static final String COL_USER_ROLE = "role";       // *** NEW: Column for user role (e.g., "User", "Driver") ***

    // Rides table
    public static final String TABLE_RIDES = "rides";
    public static final String COL_RIDE_ID = "id";
    public static final String COL_RIDE_PICKUP = "pickup";
    public static final String COL_RIDE_DEST = "destination";
    public static final String COL_RIDE_DATE = "date";
    public static final String COL_RIDE_TIME = "time";
    public static final String COL_RIDE_VEHICLE = "vehicle_type";
    public static final String COL_RIDE_FARE = "fare";
    public static final String COL_RIDE_STATUS = "status"; // Upcoming, Completed

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: Creating tables...");

        // Create Users Table: Ensure column names match the constants exactly
        String createUserTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_EMAIL + " TEXT UNIQUE, " + // Enforcing uniqueness for email
                COL_USER_PASS + " TEXT, " +
                COL_USER_PHONE + " TEXT, " +
                COL_USER_ROLE + " TEXT DEFAULT 'User')"; // *** Added Role column with default 'User' ***

        // Create Rides Table
        String createRideTable = "CREATE TABLE " + TABLE_RIDES + " (" +
                COL_RIDE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_RIDE_PICKUP + " TEXT, " +
                COL_RIDE_DEST + " TEXT, " +
                COL_RIDE_DATE + " TEXT, " +
                COL_RIDE_TIME + " TEXT, " +
                COL_RIDE_VEHICLE + " TEXT, " +
                COL_RIDE_FARE + " TEXT, " +
                COL_RIDE_STATUS + " TEXT DEFAULT 'Upcoming')"; // *** Default status ***

        db.execSQL(createUserTable);
        db.execSQL(createRideTable);
        Log.d(TAG, "onCreate: Tables created successfully.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "onUpgrade: Upgrading database from version " + oldVersion + " to " + newVersion);
        // Drop tables and recreate them on upgrade
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIDES);
        onCreate(db);
        Log.d(TAG, "onUpgrade: Tables dropped and recreated.");
    }

    // Method to check if an email already exists
    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COL_USER_EMAIL + " FROM " + TABLE_USERS + " WHERE " + COL_USER_EMAIL + "=?", new String[]{email});
            boolean exists = cursor.getCount() > 0;
            Log.d(TAG, "checkEmailExists for '" + email + "': " + exists);
            return exists;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Insert new user into the database
    // *** Modified to accept and save role ***
    public boolean insertUser(String name, String email, String password, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name);
        values.put(COL_USER_EMAIL, email);
        values.put(COL_USER_PASS, password);
        values.put(COL_USER_PHONE, phone);
        values.put(COL_USER_ROLE, role); // Save the role

        Log.d(TAG, "insertUser: Attempting to insert user with email: " + email + ", Role: " + role);
        long result = db.insert(TABLE_USERS, null, values);
        if (result == -1) {
            Log.e(TAG, "insertUser: Failed to insert user for email: " + email + ". Likely unique constraint violation or other DB error.");
        } else {
            Log.d(TAG, "insertUser: User inserted successfully with row ID: " + result);
        }
        return result != -1;
    }

    // Insert new ride
    public boolean insertRide(String pickup, String destination, String date, String time, String vehicleType, String fare, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_RIDE_PICKUP, pickup);
        cv.put(COL_RIDE_DEST, destination);
        cv.put(COL_RIDE_DATE, date);
        cv.put(COL_RIDE_TIME, time);
        cv.put(COL_RIDE_VEHICLE, vehicleType);
        cv.put(COL_RIDE_FARE, fare);
        cv.put(COL_RIDE_STATUS, status);
        long result = db.insert(TABLE_RIDES, null, cv);
        Log.d(TAG, "insertRide: result = " + result);
        return result != -1;
    }

    // Check user login credentials
    public boolean checkUserLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_EMAIL + "=? AND " + COL_USER_PASS + "=?", new String[]{email, password});
            boolean exists = cursor.getCount() > 0;
            Log.d(TAG, "checkUserLogin for '" + email + "': " + exists);
            return exists;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // *** NEW: Get user's full name by email ***
    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String userName = "User"; // Default value
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COL_USER_NAME + " FROM " + TABLE_USERS + " WHERE " + COL_USER_EMAIL + "=?", new String[]{email});
            if (cursor.moveToFirst()) {
                userName = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME));
            }
            Log.d(TAG, "getUserName for '" + email + "': " + userName);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return userName;
    }

    // *** NEW: Get user's role by email ***
    public String getUserRole(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String userRole = "User"; // Default value
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT " + COL_USER_ROLE + " FROM " + TABLE_USERS + " WHERE " + COL_USER_EMAIL + "=?", new String[]{email});
            if (cursor.moveToFirst()) {
                userRole = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE));
            }
            Log.d(TAG, "getUserRole for '" + email + "': " + userRole);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return userRole;
    }

    // CRUD: Get all rides (can filter by status if needed)
    public Cursor getAllRides() {
        SQLiteDatabase db = this.getReadableDatabase();
        // You might want to filter by status later, e.g., WHERE status = 'Upcoming'
        return db.rawQuery("SELECT * FROM " + TABLE_RIDES + " ORDER BY " + COL_RIDE_ID + " DESC", null);
    }

    // CRUD: Get a specific ride by ID
    public Cursor getRideById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_RIDES + " WHERE " + COL_RIDE_ID + "=?", new String[]{String.valueOf(id)});
        if (cursor != null) {
            cursor.moveToFirst();
        }
        return cursor;
    }

    // CRUD: Update ride status
    public boolean updateRideStatus(int rideId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_RIDE_STATUS, status);

        int rowsAffected = db.update(TABLE_RIDES, values, COL_RIDE_ID + "=?", new String[]{String.valueOf(rideId)});
        Log.d(TAG, "updateRideStatus: Ride ID " + rideId + " updated to status '" + status + "'. Rows affected: " + rowsAffected);
        return rowsAffected > 0;
    }

    // CRUD: Delete a ride
    public boolean deleteRide(int rideId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_RIDES, COL_RIDE_ID + "=?", new String[]{String.valueOf(rideId)});
        Log.d(TAG, "deleteRide: Ride ID " + rideId + " deleted. Rows affected: " + rowsAffected);
        return rowsAffected > 0;
    }
}}