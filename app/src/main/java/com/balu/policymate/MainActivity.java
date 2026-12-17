
package com.balu.policymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.activities.DashboardActivity;
import com.balu.policymate.activities.RegisterActivity;
import com.balu.policymate.services.AuthService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private View welcomePanel;
    private View loginPanel;

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    private MaterialButton btnShowLogin;
    private MaterialButton btnWelcomeRegister;
    private MaterialButton btnLogin;

    private TextView tvRegister;
    private TextView btnBackToWelcome;

    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authService = new AuthService(this);

        if (authService.isLoggedIn()) {
            openDashboard();
            return;
        }

        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        welcomePanel = findViewById(R.id.welcomePanel);
        loginPanel = findViewById(R.id.loginPanel);

        btnShowLogin = findViewById(R.id.btnShowLogin);
        btnWelcomeRegister = findViewById(R.id.btnWelcomeRegister);
        btnLogin = findViewById(R.id.btnLogin);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        tvRegister = findViewById(R.id.tvRegister);
        btnBackToWelcome = findViewById(R.id.btnBackToWelcome);
    }

    private void setupListeners() {
        btnShowLogin.setOnClickListener(v -> showLogin());

        btnWelcomeRegister.setOnClickListener(
                v -> openRegister()
        );

        btnLogin.setOnClickListener(v -> loginAgent());

        tvRegister.setOnClickListener(v -> openRegister());

        btnBackToWelcome.setOnClickListener(v -> showWelcome());
    }

    private void showLogin() {
        welcomePanel.setVisibility(View.GONE);
        loginPanel.setVisibility(View.VISIBLE);
    }

    private void showWelcome() {
        loginPanel.setVisibility(View.GONE);
        welcomePanel.setVisibility(View.VISIBLE);
    }

    private void openRegister() {
        Intent intent = new Intent(
                MainActivity.this,
                RegisterActivity.class
        );
        startActivity(intent);
    }

    private void loginAgent() {
        String email = getText(etEmail);
        String password = getText(etPassword);

        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        boolean loginSuccessful =
                authService.loginAgent(email, password);

        if (loginSuccessful) {
            Toast.makeText(
                    this,
                    "Login successful",
                    Toast.LENGTH_SHORT
            ).show();

            openDashboard();
        } else {
            Toast.makeText(
                    this,
                    "Invalid email or password",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }

    private void openDashboard() {
        Intent intent = new Intent(
                MainActivity.this,
                DashboardActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (loginPanel != null
                && loginPanel.getVisibility() == View.VISIBLE) {
            showWelcome();
        } else {
            super.onBackPressed();
        }
    }
}
