package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsernameOrEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterRedirect;
    private CheckBox cbShowPassword;
    private DBHelper db;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DBHelper(this);
        sessionManager = new SessionManager(this);

        // ✅ Auto-login if session exists
        if (sessionManager.isLoggedIn()) {
            int savedUserId = sessionManager.getUserId();
            User user = db.getUserById(savedUserId);
            if (user != null) {
                navigateToDashboard(user);
                return;
            }
        }

        etUsernameOrEmail = findViewById(R.id.etUsernameOrEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterRedirect = findViewById(R.id.tvRegisterRedirect);
        cbShowPassword = findViewById(R.id.cbShowPasswordLogin);

        // ✅ Toggle password visibility
        cbShowPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        // ✅ Login button
        btnLogin.setOnClickListener(v -> {
            String usernameOrEmail = etUsernameOrEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (usernameOrEmail.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = db.authenticate(usernameOrEmail, password);
            if (user != null) {
                sessionManager.saveSession(user.getId(), user.getEmail(), user.getRole());
                Toast.makeText(this, "Welcome, " + user.getName(), Toast.LENGTH_SHORT).show();
                navigateToDashboard(user);
            } else {
                Toast.makeText(this, "Invalid login credentials ❌", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Go to registration
        tvRegisterRedirect.setOnClickListener(v -> {
            Intent i = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(i);
        });
    }

    private void navigateToDashboard(User user) {
        Intent intent;
        if ("admin".equalsIgnoreCase(user.getRole())) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, UserDashboardActivity.class);
        }
        intent.putExtra("userId", user.getId());
        startActivity(intent);
        finish();
    }
}
