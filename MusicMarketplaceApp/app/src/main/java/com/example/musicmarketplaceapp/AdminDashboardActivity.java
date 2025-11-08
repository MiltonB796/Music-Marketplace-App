package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private LinearLayout layoutUsers, layoutListings;
    private DBHelper db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = new DBHelper(this);
        sessionManager = new SessionManager(this);

        layoutUsers = findViewById(R.id.layoutUsers);
        layoutListings = findViewById(R.id.layoutListings);

        Button btnRefresh = findViewById(R.id.btnRefreshAdmin);
        Button btnLogout = findViewById(R.id.btnLogoutAdmin);

        loadUsers();
        loadListings();

        btnRefresh.setOnClickListener(v -> {
            loadUsers();
            loadListings();
            Toast.makeText(this, "Dashboard refreshed ✅", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent i = new Intent(this, LoginActivity.class);
            startActivity(i);
            finish();
        });
    }

    private void loadUsers() {
        layoutUsers.removeAllViews();
        List<User> users = db.getAllUsers();

        if (users.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No users found.");
            layoutUsers.addView(empty);
            return;
        }

        for (User u : users) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(16, 16, 16, 16);
            card.setBackgroundColor(Color.parseColor("#EFEFEF"));
            card.setElevation(5);

            TextView name = new TextView(this);
            name.setText("👤 " + u.getName() + " (" + u.getRole() + ")");
            name.setTextSize(16);
            name.setTextColor(Color.BLACK);

            TextView email = new TextView(this);
            email.setText("📧 " + u.getEmail());

            Button deleteBtn = new Button(this);
            deleteBtn.setText("❌ Remove User");
            deleteBtn.setBackgroundColor(Color.RED);
            deleteBtn.setTextColor(Color.WHITE);
            deleteBtn.setOnClickListener(v -> {
                db.deleteUser(u.getId());
                Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
                loadUsers();
                loadListings();
            });

            card.addView(name);
            card.addView(email);
            card.addView(deleteBtn);
            layoutUsers.addView(card);
        }
    }

    private void loadListings() {
        layoutListings.removeAllViews();
        List<Listing> listings = db.getAllListings();

        if (listings.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No listings available.");
            layoutListings.addView(empty);
            return;
        }

        for (Listing l : listings) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(16, 16, 16, 16);
            card.setBackgroundColor(Color.parseColor("#FAFAFA"));
            card.setElevation(8);
            card.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            // ✅ Safe image handling
            ImageView imageView = new ImageView(this);
            imageView.setAdjustViewBounds(true);

            if (l.getImageUri() != null && !l.getImageUri().isEmpty()) {
                Uri imageUri = Uri.parse(l.getImageUri());
                try {
                    // Try opening the stream to test permission
                    getContentResolver().openInputStream(imageUri).close();
                    imageView.setImageURI(imageUri);
                } catch (Exception e) {
                    e.printStackTrace();
                    imageView.setImageResource(android.R.drawable.ic_menu_report_image);
                    Toast.makeText(this, "⚠️ Can't access image for listing: " + l.getTitle(), Toast.LENGTH_SHORT).show();
                }
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_report_image);
            }

            // Title
            TextView title = new TextView(this);
            title.setText("🎵 " + l.getTitle());
            title.setTextSize(18);
            title.setTextColor(Color.BLACK);

            // Description
            TextView desc = new TextView(this);
            desc.setText(l.getDescription());

            // Price
            TextView price = new TextView(this);
            price.setText("💲 " + l.getPrice());

            // Date
            TextView date = new TextView(this);
            date.setText("🕒 Posted: " + l.getDateTime());

            // Delete Button
            Button deleteBtn = new Button(this);
            deleteBtn.setText("🗑 Delete Listing");
            deleteBtn.setBackgroundColor(Color.RED);
            deleteBtn.setTextColor(Color.WHITE);
            deleteBtn.setOnClickListener(v -> {
                db.deleteListing(l.getId());
                Toast.makeText(this, "Listing deleted", Toast.LENGTH_SHORT).show();
                loadListings();
            });

            card.addView(imageView);
            card.addView(title);
            card.addView(desc);
            card.addView(price);
            card.addView(date);
            card.addView(deleteBtn);

            layoutListings.addView(card);
        }
    }

}

