package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;

public class MyListingsActivity extends AppCompatActivity {

    private DBHelper db;
    private User currentUser;
    private LinearLayout layoutMyListings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);

        setContentView(R.layout.activity_my_listings);

        // Top app bar theme toggle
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
        layoutMyListings = findViewById(R.id.layoutMyListings);

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        currentUser = db.getUserById(userId);
        NavigationHelper.setupBottomNav(this, currentUser, R.id.nav_home);

        loadUserListings();
    }

    private void loadUserListings() {
        List<Listing> listings = db.getListingsByUserId(currentUser.getId());
        layoutMyListings.removeAllViews();

        if (listings.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("📭 You haven’t added any listings yet.");
            empty.setTextSize(18);
            empty.setPadding(20, 50, 20, 50);
            empty.setGravity(Gravity.CENTER);
            layoutMyListings.addView(empty);
            return;
        }

        for (Listing item : listings) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(25, 25, 25, 25);
            card.setBackgroundColor(Color.WHITE);
            card.setElevation(10f);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 40);
            card.setLayoutParams(params);

            // Image
            ImageView iv = new ImageView(this);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 300));

            if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
                safeLoadImage(iv, item.getImageUri());
            } else {
                iv.setImageResource(android.R.drawable.ic_menu_report_image);
            }

            // Title
            TextView tvTitle = new TextView(this);
            tvTitle.setText(item.getTitle());
            tvTitle.setTextSize(18);
            tvTitle.setTextColor(Color.BLACK);
            tvTitle.setPadding(0, 10, 0, 0);

            // Price
            TextView tvPrice = new TextView(this);
            tvPrice.setText("💰 $" + item.getPrice());
            tvPrice.setTextColor(Color.parseColor("#2E7D32"));
            tvPrice.setTextSize(16);

            // Date (placeholder)
            TextView tvDate = new TextView(this);
            tvDate.setText("🕓 Listed recently");
            tvDate.setTextColor(Color.GRAY);
            tvDate.setTextSize(14);

            // Single “Edit” button (full width)
            Button btnEdit = new Button(this);
            btnEdit.setText("✏️ Edit Listing");
            btnEdit.setTextColor(Color.WHITE);
            btnEdit.setBackgroundColor(Color.parseColor("#6750A4")); // purple_500 vibe
            LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            editLp.setMargins(0, 12, 0, 0);
            btnEdit.setLayoutParams(editLp);
            btnEdit.setOnClickListener(v -> {
                Intent i = new Intent(MyListingsActivity.this, EditListingActivity.class);
                i.putExtra("userId", currentUser.getId());
                i.putExtra("listingId", item.getId());
                startActivity(i);
            });

            // Add to card
            card.addView(iv);
            card.addView(tvTitle);
            card.addView(tvPrice);
            card.addView(tvDate);
            card.addView(btnEdit);

            layoutMyListings.addView(card);
        }
    }

    /**
     * Safely loads a bitmap into an ImageView from a URI string.
     */
    private void safeLoadImage(ImageView target, String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            String scheme = uri.getScheme();
            if ("content".equalsIgnoreCase(scheme) || "file".equalsIgnoreCase(scheme)) {
                try (InputStream is = getContentResolver().openInputStream(uri)) {
                    if (is != null) {
                        Bitmap bmp = BitmapFactory.decodeStream(is);
                        if (bmp != null) {
                            target.setImageBitmap(bmp);
                            return;
                        }
                    }
                }
            } else {
                target.setImageURI(uri);
                return;
            }
        } catch (SecurityException | FileNotFoundException ignored) {
        } catch (Exception ignored) {
        }
        target.setImageResource(android.R.drawable.ic_menu_report_image);
    }
}
