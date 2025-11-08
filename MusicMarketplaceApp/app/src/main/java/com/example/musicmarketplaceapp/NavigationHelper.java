package com.example.musicmarketplaceapp;

import android.app.Activity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavigationHelper {

    public static void setupBottomNav(Activity activity, User currentUser, int activeMenuItemId) {
        BottomNavigationView bottom = activity.findViewById(R.id.bottomNav);
        if (bottom == null) return;

        // highlight current tab
        bottom.setSelectedItemId(activeMenuItemId);

        bottom.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Intent intent = null;

            if (id == R.id.nav_home && activeMenuItemId != R.id.nav_home) {
                intent = new Intent(activity, UserDashboardActivity.class);
            } else if (id == R.id.nav_marketplace && activeMenuItemId != R.id.nav_marketplace) {
                intent = new Intent(activity, MarketplaceActivity.class);
            } else if (id == R.id.nav_cart && activeMenuItemId != R.id.nav_cart) {
                intent = new Intent(activity, CartActivity.class);
            } else if (id == R.id.nav_profile && activeMenuItemId != R.id.nav_profile) {
                intent = new Intent(activity, ProfileActivity.class);
            }

            if (intent != null) {
                if (currentUser != null) intent.putExtra("userId", currentUser.getId());
                // avoid piling activities
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
