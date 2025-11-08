package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
public class UserDashboardActivity extends AppCompatActivity {

    private DBHelper db;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);

        setContentView(R.layout.activity_user_dashboard);
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        if (toolbar != null) {
            toolbar.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_toggle_theme) {
                    ThemeUtils.toggleTheme(this);
                    ThemeUtils.syncToggleIcon(this, toolbar, R.drawable.ic_moon, R.drawable.ic_sun);
                    return true;
                }
                return false;
            });
            ThemeUtils.syncToggleIcon(this, toolbar, R.drawable.ic_moon, R.drawable.ic_sun);
        }

        db = new DBHelper(this);

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        currentUser = db.getUserById(userId);
        NavigationHelper.setupBottomNav(this, currentUser, R.id.nav_home);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvListingsCount = findViewById(R.id.tvListingsCount);
        TextView tvCartCount = findViewById(R.id.tvCartCount);
        Button btnViewMarketplace = findViewById(R.id.btnViewMarketplace);
        Button btnAddListing = findViewById(R.id.btnAddListing);
        LinearLayout listingsCard = findViewById(R.id.listingsCard); // clickable card for My Listings

        tvWelcome.setText("Welcome, " + currentUser.getName() + " 👋");
        tvListingsCount.setText(String.valueOf(db.getListingsByUserId(userId).size()));
        tvCartCount.setText(String.valueOf(db.getCartItems(userId).size()));

        // 🛒 Open Marketplace
        btnViewMarketplace.setOnClickListener(v -> {
            Intent i = new Intent(this, MarketplaceActivity.class);
            i.putExtra("userId", currentUser.getId());
            startActivity(i);
        });

        // ➕ Add new listing
        btnAddListing.setOnClickListener(v -> {
            Intent i = new Intent(this, AddListingActivity.class);
            i.putExtra("userId", currentUser.getId());
            startActivity(i);
        });

        // 📂 Open My Listings page
        listingsCard.setOnClickListener(v -> {
            Intent i = new Intent(this, MyListingsActivity.class);
            i.putExtra("userId", currentUser.getId());
            startActivity(i);
        });
    }
}
