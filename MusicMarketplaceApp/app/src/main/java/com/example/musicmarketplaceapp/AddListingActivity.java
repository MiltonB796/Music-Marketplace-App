package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class AddListingActivity extends AppCompatActivity {

    private EditText etTitle, etDesc, etPrice;
    private Spinner spnCategory;
    private ImageView ivImage;
    private Uri imageUri;
    private DBHelper db;
    private User currentUser;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            imageUri = uri;
                            ivImage.setImageURI(uri);

                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                Toast.makeText(this, "⚠️ Image permission not persisted.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_listing);

        db = new DBHelper(this);
        int userId = getIntent().getIntExtra("userId", -1);
        if (userId != -1) {
            currentUser = db.getUserById(userId);
        } else {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etTitle = findViewById(R.id.etTitle);
        etDesc = findViewById(R.id.etDesc);
        etPrice = findViewById(R.id.etPrice);
        ivImage = findViewById(R.id.ivImage);
        spnCategory = findViewById(R.id.spnCategory);
        Button btnSubmit = findViewById(R.id.btnSubmitListing);

        // 🎸 Populate category dropdown
        String[] categories = {"CDs", "Vinyl", "Instruments", "Accessories"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spnCategory.setAdapter(catAdapter);

        // 🖼️ Select image
        ivImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            imagePicker.launch("image/*");
        });

        // ✅ Submit listing
        btnSubmit.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String priceText = etPrice.getText().toString().trim();
            String category = spnCategory.getSelectedItem().toString();

            if (title.isEmpty() || priceText.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price format.", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.addListing(
                    currentUser.getId(),
                    title,
                    desc,
                    price,
                    imageUri != null ? imageUri.toString() : null,
                    category
            );

            if (success) {
                Toast.makeText(this, "✅ Listing added successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AddListingActivity.this, UserDashboardActivity.class);
                intent.putExtra("userId", currentUser.getId());
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "❌ Failed to add listing.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
