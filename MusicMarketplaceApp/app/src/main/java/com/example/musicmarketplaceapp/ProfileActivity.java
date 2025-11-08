package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.appbar.MaterialToolbar;
public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS = "profile_prefs";
    private static final String KEY_AVATAR_URI = "avatar_uri";

    private DBHelper db;
    private User currentUser;
    private SessionManager sessionManager;

    private ImageView imgAvatar;
    private TextView tvName, tvEmail, tvUsername;

    private TextInputLayout tilNewName, tilNewUsername, tilNewPassword;
    private TextInputEditText etNewName, etNewUsername, etNewPassword;

    private LinearLayout rowActionsName, rowActionsUsername, rowActionsPassword;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imgAvatar.setImageURI(uri);
                    saveAvatarUri(uri);
                    toast("Photo updated");
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeUtils.applySavedTheme(this);
        setContentView(R.layout.activity_profile);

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
        sessionManager = new SessionManager(this);

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId != -1) currentUser = db.getUserById(userId);

        // bind views
        imgAvatar   = findViewById(R.id.imgAvatar);
        tvName      = findViewById(R.id.tvProfileName);
        tvEmail     = findViewById(R.id.tvProfileEmail);
        tvUsername  = findViewById(R.id.tvProfileUsername);

        tilNewName      = findViewById(R.id.tilNewName);
        tilNewUsername  = findViewById(R.id.tilNewUsername);
        tilNewPassword  = findViewById(R.id.tilNewPassword);

        etNewName       = findViewById(R.id.etNewName);
        etNewUsername   = findViewById(R.id.etNewUsername);
        etNewPassword   = findViewById(R.id.etNewPassword);

        rowActionsName      = findViewById(R.id.rowActionsName);
        rowActionsUsername  = findViewById(R.id.rowActionsUsername);
        rowActionsPassword  = findViewById(R.id.rowActionsPassword);

        Button btnChangePhoto    = findViewById(R.id.btnChangePhoto);
        Button btnEditName       = findViewById(R.id.btnEditName);
        Button btnEditUsername   = findViewById(R.id.btnEditUsername);
        Button btnEditPassword   = findViewById(R.id.btnEditPassword);

        Button btnCancelName     = findViewById(R.id.btnCancelName);
        Button btnCancelUsername = findViewById(R.id.btnCancelUsername);
        Button btnCancelPassword = findViewById(R.id.btnCancelPassword);

        Button btnSaveName       = findViewById(R.id.btnSaveName);
        Button btnSaveUsername   = findViewById(R.id.btnSaveUsername);
        Button btnSavePassword   = findViewById(R.id.btnSavePassword);
        Button btnLogout         = findViewById(R.id.btnLogout);

        // load current user into labels
        if (currentUser != null) {
            tvName.setText("Name: " + safe(currentUser.getName()));
            tvEmail.setText("Email: " + safe(currentUser.getEmail()));
            tvUsername.setText("Username: " + safe(currentUser.getUsername()));
        }

        // avatar
        String savedUri = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_AVATAR_URI, null);
        if (savedUri != null) imgAvatar.setImageURI(Uri.parse(savedUri));
        btnChangePhoto.setOnClickListener(v -> pickImage.launch("image/*"));

        // --- Edit toggles ---
        btnEditName.setOnClickListener(v -> {
            showGroup(tilNewName, rowActionsName);
            if (currentUser != null) etNewName.setText(currentUser.getName());
        });
        btnEditUsername.setOnClickListener(v -> {
            showGroup(tilNewUsername, rowActionsUsername);
            if (currentUser != null) etNewUsername.setText(currentUser.getUsername());
        });
        btnEditPassword.setOnClickListener(v -> {
            showGroup(tilNewPassword, rowActionsPassword);
            etNewPassword.setText("");
        });

        // --- Cancel actions ---
        btnCancelName.setOnClickListener(v -> hideGroup(tilNewName, rowActionsName));
        btnCancelUsername.setOnClickListener(v -> hideGroup(tilNewUsername, rowActionsUsername));
        btnCancelPassword.setOnClickListener(v -> hideGroup(tilNewPassword, rowActionsPassword));

        // --- Save actions ---
        btnSaveName.setOnClickListener(v -> {
            String newName = textOf(etNewName);
            if (newName.isEmpty()) { toast("Enter a name"); return; }
            if (currentUser == null) { toast("No user loaded"); return; }

            boolean ok = db.updateUserName(currentUser.getId(), newName);
            if (ok) {
                currentUser = db.getUserById(currentUser.getId()); // refresh from DB
                tvName.setText("Name: " + safe(currentUser.getName()));
                hideGroup(tilNewName, rowActionsName);
                toast("Name updated");
            } else {
                toast("Failed to update name");
            }
        });

        btnSaveUsername.setOnClickListener(v -> {
            String newUsername = textOf(etNewUsername);
            if (newUsername.isEmpty()) { toast("Enter a username"); return; }
            if (currentUser == null) { toast("No user loaded"); return; }

            if (db.usernameExists(newUsername) && !newUsername.equals(currentUser.getUsername())) {
                toast("Username already taken");
                return;
            }

            boolean ok = db.updateUsername(currentUser.getId(), newUsername);
            if (ok) {
                currentUser = db.getUserById(currentUser.getId()); // refresh from DB
                tvUsername.setText("Username: " + safe(currentUser.getUsername()));
                hideGroup(tilNewUsername, rowActionsUsername);
                toast("Username updated");
            } else {
                toast("Failed to update username");
            }
        });

        btnSavePassword.setOnClickListener(v -> {
            String newPass = textOf(etNewPassword);
            if (newPass.length() < 6) { toast("Password must be at least 6 characters"); return; }
            if (currentUser == null) { toast("No user loaded"); return; }

            boolean ok = db.updatePassword(currentUser.getId(), newPass); // NOTE: hash in production
            if (ok) {
                hideGroup(tilNewPassword, rowActionsPassword);
                toast("Password updated");
            } else {
                toast("Failed to update password");
            }
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent i = new Intent(ProfileActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });

        // Bottom nav
        NavigationHelper.setupBottomNav(this, currentUser, R.id.nav_profile);
    }

    // ---------- helpers ----------

    private void showGroup(TextInputLayout til, LinearLayout actionsRow) {
        til.setVisibility(android.view.View.VISIBLE);
        actionsRow.setVisibility(android.view.View.VISIBLE);
    }

    private void hideGroup(TextInputLayout til, LinearLayout actionsRow) {
        til.setVisibility(android.view.View.GONE);
        actionsRow.setVisibility(android.view.View.GONE);
    }

    private String textOf(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private String safe(String s) { return s == null ? "-" : s; }

    private void toast(String msg) {
        Toast.makeText(ProfileActivity.this, msg, Toast.LENGTH_SHORT).show();
    }

    private void saveAvatarUri(Uri uri) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        sp.edit().putString(KEY_AVATAR_URI, uri.toString()).apply();
    }
}
