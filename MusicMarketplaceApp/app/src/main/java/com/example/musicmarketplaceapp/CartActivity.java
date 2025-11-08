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
import com.google.android.material.appbar.MaterialToolbar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private DBHelper db;
    private User currentUser;
    private LinearLayout layoutCart;
    private TextView tvCartTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);

        setContentView(R.layout.activity_cart);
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
        layoutCart = findViewById(R.id.layoutCart);
        tvCartTotal = findViewById(R.id.tvCartTotal);

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        currentUser = db.getUserById(userId);
        NavigationHelper.setupBottomNav(this, currentUser, R.id.nav_cart);

        loadCartItems();

        Button btnCheckout = findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            // NEW: delete the listings themselves (removes for everyone)
            List<Listing> items = db.getCartItems(currentUser.getId());
            for (Listing item : items) {
                db.deleteListing(item.getId()); // cascades out of all carts
            }
            // (Optional) Clear this user's cart in case anything remains
            db.clearCart(currentUser.getId());

            Toast.makeText(CartActivity.this, "✅ Checkout successful!", Toast.LENGTH_LONG).show();
            layoutCart.removeAllViews();
            tvCartTotal.setText("Total: $0.00");
        });
    }

    private void loadCartItems() {
        layoutCart.removeAllViews();
        List<Listing> cartItems = db.getCartItems(currentUser.getId());
        double total = 0.0;

        if (cartItems.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("🛒 Your cart is empty.");
            empty.setTextSize(18);
            empty.setPadding(16, 30, 16, 30);
            layoutCart.addView(empty);
            tvCartTotal.setText("Total: $0.00");
            return;
        }

        for (Listing item : cartItems) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(20, 20, 20, 20);
            card.setBackgroundColor(Color.WHITE);
            card.setElevation(8);

            ImageView imageView = new ImageView(this);
            imageView.setAdjustViewBounds(true);
            if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
                imageView.setImageURI(Uri.parse(item.getImageUri()));
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_report_image);
            }

            TextView title = new TextView(this);
            title.setText(item.getTitle());
            title.setTextSize(18);
            title.setTextColor(Color.BLACK);
            title.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView price = new TextView(this);
            price.setText(String.format("💲 %.2f", item.getPrice()));
            price.setTextColor(Color.parseColor("#2E7D32"));
            price.setTextSize(16);

            Button btnRemove = new Button(this);
            btnRemove.setText("🗑 Remove");
            btnRemove.setBackgroundColor(Color.parseColor("#D32F2F"));
            btnRemove.setTextColor(Color.WHITE);
            btnRemove.setOnClickListener(v -> {
                db.removeFromCart(currentUser.getId(), item.getId());
                Toast.makeText(CartActivity.this, "Removed from cart.", Toast.LENGTH_SHORT).show();
                loadCartItems();
            });

            card.addView(imageView);
            card.addView(title);
            card.addView(price);
            card.addView(btnRemove);

            layoutCart.addView(card);

            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 2));
            divider.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            layoutCart.addView(divider);

            total += item.getPrice();
        }

        tvCartTotal.setText(String.format("Total: 💲%.2f", total));
    }
}
