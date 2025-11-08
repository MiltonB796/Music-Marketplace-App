package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class ListingDetailActivity extends AppCompatActivity {

    private DBHelper db;
    private User currentUser;
    private Listing listing;
    private User seller;

    private ImageView ivListingImage;
    private TextView tvListingTitle, tvListingCategory, tvListingPrice, tvListingDescription, tvSeller;
    private Button btnAddToCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);

        setContentView(R.layout.activity_listing_detail);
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
        int listingId = getIntent().getIntExtra("listingId", -1);

        if (userId == -1 || listingId == -1) {
            Toast.makeText(this, "Error loading details.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUser = db.getUserById(userId);
        listing = db.getListingById(listingId);
        if (listing == null) {
            Toast.makeText(this, "Listing not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        seller = db.getUserById(listing.getUserId());

        NavigationHelper.setupBottomNav(this, currentUser, R.id.nav_marketplace);

        bindViews();
        populateUI();
        setupActions();
    }

    private void bindViews() {
        ivListingImage = findViewById(R.id.ivListingImage);
        tvListingTitle = findViewById(R.id.tvListingTitle);
        tvListingCategory = findViewById(R.id.tvListingCategory);
        tvListingPrice = findViewById(R.id.tvListingPrice);
        tvListingDescription = findViewById(R.id.tvListingDescription);
        tvSeller = findViewById(R.id.tvSeller);
        btnAddToCart = findViewById(R.id.btnAddToCart);
    }

    private void populateUI() {
        // Text
        tvListingTitle.setText(safe(listing.getTitle(), "Untitled"));
        tvListingCategory.setText("📂 " + (listing.getCategory() != null ? listing.getCategory() : "Uncategorized"));
        tvListingPrice.setText("💰 $" + listing.getPrice());
        tvListingDescription.setText(listing.getDescription() != null && !listing.getDescription().trim().isEmpty()
                ? listing.getDescription()
                : "No description provided.");
        tvSeller.setText("👤 Seller: " + (seller != null ? safe(seller.getUsername(), "Unknown") : "Unknown"));

        // Image (safe loader to avoid SecurityException on content:// URIs)
        String imageUri = listing.getImageUri();
        if (imageUri != null && !imageUri.isEmpty()) {
            if (!safeLoadImage(ivListingImage, imageUri)) {
                ivListingImage.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            ivListingImage.setImageResource(android.R.drawable.ic_menu_report_image);
        }
    }

    private void setupActions() {
        btnAddToCart.setOnClickListener(v -> {
            boolean added = db.addToCart(currentUser.getId(), listing.getId());
            Toast.makeText(this, added ? "✅ Added to cart!" : "⚠️ Already in cart.", Toast.LENGTH_SHORT).show();
        });

        // Optional: tap seller name to email (if you store seller email)
        tvSeller.setOnClickListener(v -> {
            if (seller != null && seller.getEmail() != null && !seller.getEmail().isEmpty()) {
                Intent email = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + seller.getEmail()));
                email.putExtra(Intent.EXTRA_SUBJECT, "Inquiry about: " + safe(listing.getTitle(), "your listing"));
                startActivity(Intent.createChooser(email, "Contact seller"));
            }
        });
    }

    private String safe(String s, String fallback) {
        return (s == null || s.trim().isEmpty()) ? fallback : s;
    }

    /**
     * Tries to load an image from a URI string using ContentResolver first,
     * which avoids crashes when the URI is a non-exported content provider.
     * @return true if loaded, false otherwise.
     */
    private boolean safeLoadImage(ImageView target, String uriString) {
        try {
            Uri uri = Uri.parse(uriString);
            String scheme = uri.getScheme();
            if ("content".equalsIgnoreCase(scheme) || "file".equalsIgnoreCase(scheme)) {
                try (InputStream is = getContentResolver().openInputStream(uri)) {
                    if (is != null) {
                        Bitmap bmp = BitmapFactory.decodeStream(is);
                        if (bmp != null) {
                            target.setImageBitmap(bmp);
                            return true;
                        }
                    }
                }
                return false;
            } else {
                // For http(s) or others, let ImageView attempt it
                target.setImageURI(uri);
                return true;
            }
        } catch (SecurityException | FileNotFoundException e) {
            // Lost permission or provider not exported
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
