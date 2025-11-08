package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent i = getIntent();
        String role = i.getStringExtra("role");
        int userId = i.getIntExtra("userId", -1);
        String name = i.getStringExtra("name");

        // 🧠 Decide which dashboard to open
        if ("admin".equalsIgnoreCase(role)) {
            Intent adminIntent = new Intent(this, AdminDashboardActivity.class);
            adminIntent.putExtra("name", name);
            startActivity(adminIntent);
        } else {
            Intent userIntent = new Intent(this, UserDashboardActivity.class);
            userIntent.putExtra("userId", userId);
            userIntent.putExtra("name", name);
            startActivity(userIntent);
        }

        finish(); // prevent returning to router
    }
}
