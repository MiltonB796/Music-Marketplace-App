package com.example.musicmarketplaceapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etUsername, etEmail, etPassword, etConfirm;
    CheckBox cbShowPassword, cbShowConfirm;
    TextView tvUppercase, tvLowercase, tvSpecial, tvLength;
    Button btnRegister, btnToLogin;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DBHelper(this);

        etName = findViewById(R.id.etName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        cbShowPassword = findViewById(R.id.cbShowPassword);
        cbShowConfirm = findViewById(R.id.cbShowConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        btnToLogin = findViewById(R.id.btnToLogin);

        tvUppercase = findViewById(R.id.tvUppercase);
        tvLowercase = findViewById(R.id.tvLowercase);
        tvSpecial = findViewById(R.id.tvSpecial);
        tvLength = findViewById(R.id.tvLength);

        // ✅ Toggle password visibility
        cbShowPassword.setOnCheckedChangeListener((buttonView, isChecked) ->
                etPassword.setTransformationMethod(isChecked ?
                        HideReturnsTransformationMethod.getInstance() :
                        PasswordTransformationMethod.getInstance()));

        cbShowConfirm.setOnCheckedChangeListener((buttonView, isChecked) ->
                etConfirm.setTransformationMethod(isChecked ?
                        HideReturnsTransformationMethod.getInstance() :
                        PasswordTransformationMethod.getInstance()));

        // ✅ Live password validation
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordHints(s.toString());
            }
        });

        btnRegister.setOnClickListener(v -> registerUser());
        btnToLogin.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );
    }

    private void updatePasswordHints(String password) {
        tvUppercase.setTextColor(password.matches(".*[A-Z].*") ? 0xFF4CAF50 : 0xFFF44336);
        tvLowercase.setTextColor(password.matches(".*[a-z].*") ? 0xFF4CAF50 : 0xFFF44336);
        tvSpecial.setTextColor(password.matches(".*[@#$%^&+=!].*") ? 0xFF4CAF50 : 0xFFF44336);
        tvLength.setTextColor(password.length() >= 6 ? 0xFF4CAF50 : 0xFFF44336);
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (name.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@")) {
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Password rule: 1 uppercase, 1 lowercase, 1 special, 6+ chars
        if (!password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[@#$%^&+=!]).{6,}$")) {
            Toast.makeText(this, "Password does not meet all requirements", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Role logic
        String role = email.endsWith("@musicapp.com") ? "admin" : "user";

        boolean success = db.registerUser(name, username, email, password, role);
        if (success) {
            Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Username or email already exists!", Toast.LENGTH_SHORT).show();
        }
    }
}
