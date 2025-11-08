package com.example.musicmarketplaceapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class EditListingActivity extends AppCompatActivity {

    private DBHelper db;
    private Listing currentListing;
    private int userId;

    private EditText etTitle, etDesc, etPrice;
    private ImageView ivPreview;
    private Button btnSave, btnDelete, btnChooseImage;
    private Spinner spCategory;

    private Uri selectedImageUri;

    private static final int PICK_IMAGE_REQUEST = 101;

    // Simple in-code category list (no arrays.xml needed)
    private static final String[] CATEGORY_OPTIONS = new String[]{
            "CDs", "Vinyl", "Instruments", "Accessories"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);
        setContentView(R.layout.activity_edit_listing);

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
        userId = getIntent().getIntExtra("userId", -1);
        int listingId = getIntent().getIntExtra("listingId", -1);

        for (Listing l : db.getListingsByUserId(userId)) {
            if (l.getId() == listingId) {
                currentListing = l;
                break;
            }
        }

        if (currentListing == null) {
            Toast.makeText(this, "Listing not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etTitle       = findViewById(R.id.etEditTitle);
        etDesc        = findViewById(R.id.etEditDesc);
        etPrice       = findViewById(R.id.etEditPrice);
        ivPreview     = findViewById(R.id.ivEditImage);
        btnChooseImage= findViewById(R.id.btnChooseImage);
        btnSave       = findViewById(R.id.btnSaveEdit);
        btnDelete     = findViewById(R.id.btnDeleteListing);
        spCategory    = findViewById(R.id.spCategory);

        // Fill fields
        etTitle.setText(currentListing.getTitle());
        etDesc.setText(currentListing.getDescription());
        etPrice.setText(String.valueOf(currentListing.getPrice()));

        // Setup category dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CATEGORY_OPTIONS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        // Pre-select current category if present
        String curCat = currentListing.getCategory();
        if (curCat != null) {
            int idx = -1;
            for (int i = 0; i < CATEGORY_OPTIONS.length; i++) {
                if (curCat.equalsIgnoreCase(CATEGORY_OPTIONS[i])) {
                    idx = i; break;
                }
            }
            if (idx >= 0) spCategory.setSelection(idx);
        }

        // Show current image (if any)
        if (currentListing.getImageUri() != null && !currentListing.getImageUri().isEmpty()) {
            ivPreview.setImageURI(Uri.parse(currentListing.getImageUri()));
        }

        // Let image view work as a picker as well
        ivPreview.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            startActivityForResult(pickIntent, PICK_IMAGE_REQUEST);
        });

        // Optional explicit button to choose image
        btnChooseImage.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            startActivityForResult(pickIntent, PICK_IMAGE_REQUEST);
        });

        btnSave.setOnClickListener(v -> saveChanges());

        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete listing")
                        .setMessage("Are you sure you want to delete this listing?")
                        .setPositiveButton("Delete", (d, w) -> {
                            db.deleteListing(currentListing.getId());
                            Toast.makeText(this, "Listing deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    private void saveChanges() {
        String newTitle    = etTitle.getText().toString().trim();
        String newDesc     = etDesc.getText().toString().trim();
        String newPriceStr = etPrice.getText().toString().trim();

        if (newTitle.isEmpty() || newPriceStr.isEmpty()) {
            Toast.makeText(this, "Title and price are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        double newPrice;
        try {
            newPrice = Double.parseDouble(newPriceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid price.", Toast.LENGTH_SHORT).show();
            return;
        }

        String imageUriStr = selectedImageUri != null
                ? selectedImageUri.toString()
                : currentListing.getImageUri();

        String selectedCategory = (String) spCategory.getSelectedItem();

        boolean ok = db.updateListing(
                currentListing.getId(),
                newTitle,
                newDesc,
                newPrice,
                imageUriStr,
                selectedCategory
        );

        if (ok) {
            Toast.makeText(this, "Listing updated!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error updating listing.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            ivPreview.setImageURI(selectedImageUri);
        }
    }
}
