package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MarketplaceActivity extends AppCompatActivity {

    private DBHelper db;
    private LinearLayout layoutMarketplace;
    private User currentUser;
    private EditText etSearch;
    private Spinner spnCategory, spnSort;
    private List<Listing> allListings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);

        setContentView(R.layout.activity_marketplace);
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
        layoutMarketplace = findViewById(R.id.layoutMarketplace);
        etSearch = findViewById(R.id.etSearch);
        spnCategory = findViewById(R.id.spnCategory);
        spnSort = findViewById(R.id.spnSort);

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        currentUser = db.getUserById(userId);
        NavigationHelper.setupBottomNav(this, currentUser, R.id.nav_marketplace);

        setupFilters();
        loadAllListings();

        // 🔍 Live search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllListings();
    }

    // 🧩 Category and Sort setup
    private void setupFilters() {
        String[] categories = {"All Categories", "CDs", "Vinyl", "Instruments", "Accessories"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spnCategory.setAdapter(catAdapter);
        spnCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { applyFilters(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        String[] sortOptions = {"Default", "Price: Low → High", "Price: High → Low", "Newest", "Oldest"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sortOptions);
        spnSort.setAdapter(sortAdapter);
        spnSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { applyFilters(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadAllListings() {
        allListings = db.getAllListings();
        applyFilters();
    }

    // 🔍 Apply filters and sorting
    private void applyFilters() {
        if (allListings == null) return;

        String query = etSearch.getText().toString().trim().toLowerCase();
        String category = spnCategory.getSelectedItem().toString();
        String sortOption = spnSort.getSelectedItem().toString();

        List<Listing> filtered = new java.util.ArrayList<>(allListings);

        // 🔎 Search filter
        if (!query.isEmpty()) {
            filtered.removeIf(l -> {
                String title = l.getTitle() != null ? l.getTitle().toLowerCase() : "";
                String desc = l.getDescription() != null ? l.getDescription().toLowerCase() : "";
                return !(title.contains(query) || desc.contains(query));
            });
        }

        // 📂 Category filter
        if (!category.equals("All Categories")) {
            filtered.removeIf(l -> l.getCategory() == null || !l.getCategory().equalsIgnoreCase(category));
        }

        // 📅 Sorting
        switch (sortOption) {
            case "Price: Low → High":
                Collections.sort(filtered, Comparator.comparingDouble(Listing::getPrice));
                break;
            case "Price: High → Low":
                Collections.sort(filtered, (a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                break;
            case "Newest":
                Collections.sort(filtered, (a, b) -> b.getDateTime().compareTo(a.getDateTime()));
                break;
            case "Oldest":
                Collections.sort(filtered, Comparator.comparing(Listing::getDateTime));
                break;
            default:
                // keep DB order
                break;
        }

        displayListings(filtered);
    }

    // 🧱 Display listings
    private void displayListings(List<Listing> listings) {
        layoutMarketplace.removeAllViews();

        if (listings.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("📭 No listings found.");
            empty.setTextSize(18);
            empty.setPadding(20, 50, 20, 50);
            empty.setGravity(Gravity.CENTER);
            layoutMarketplace.addView(empty);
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

            ImageView ivImage = new ImageView(this);
            ivImage.setAdjustViewBounds(true);
            ivImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivImage.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 400));

            // ✅ Safe image load (no crash on revoked Google Photos URI)
            if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
                safeLoadImage(ivImage, item.getImageUri());
            } else {
                ivImage.setImageResource(android.R.drawable.ic_menu_report_image);
            }

            TextView tvTitle = new TextView(this);
            tvTitle.setText(item.getTitle());
            tvTitle.setTextSize(20);
            tvTitle.setTextColor(Color.BLACK);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvCategory = new TextView(this);
            tvCategory.setText("📂 " + (item.getCategory() != null ? item.getCategory() : "Uncategorized"));
            tvCategory.setTextColor(Color.GRAY);

            TextView tvPrice = new TextView(this);
            tvPrice.setText("💰 $" + item.getPrice());
            tvPrice.setTextSize(17);
            tvPrice.setTextColor(Color.parseColor("#2E7D32"));

            Button btnViewListing = new Button(this);
            btnViewListing.setText("👁 View Listing");
            btnViewListing.setBackgroundColor(Color.parseColor("#2E7D32"));
            btnViewListing.setTextColor(Color.WHITE);
            btnViewListing.setOnClickListener(v -> openListingDetail(item));

            // Tap anywhere → open detail
            card.setOnClickListener(v -> openListingDetail(item));

            card.addView(ivImage);
            card.addView(tvTitle);
            card.addView(tvCategory);
            card.addView(tvPrice);
            card.addView(btnViewListing);

            layoutMarketplace.addView(card);
        }
    }

    // 🎯 Opens detail page
    private void openListingDetail(Listing item) {
        Intent intent = new Intent(MarketplaceActivity.this, ListingDetailActivity.class);
        intent.putExtra("userId", currentUser.getId());
        intent.putExtra("listingId", item.getId());
        startActivity(intent);
    }

    /**
     * Safely loads a bitmap into an ImageView from a URI string.
     * - Tries ContentResolver.openInputStream() (works for content:// and file:// when permitted)
     * - Catches SecurityException/FileNotFoundException and falls back to a placeholder instead of crashing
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
                // If stream null or decode failed, fall through to placeholder
            } else {
                // For other schemes, try the default behavior (won't crash the app)
                target.setImageURI(uri);
                return;
            }
        } catch (SecurityException | FileNotFoundException se) {
            // Permission denied or missing file — ignore and show placeholder
        } catch (Exception e) {
            // Any other decode error — ignore and show placeholder
        }
        target.setImageResource(android.R.drawable.ic_menu_report_image);
    }
}
