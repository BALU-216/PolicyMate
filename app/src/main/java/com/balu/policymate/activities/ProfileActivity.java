package com.balu.policymate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.balu.policymate.MainActivity;
import com.balu.policymate.R;
import com.balu.policymate.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvAgentId;
    private TextView tvLoginStatus;

    private MaterialButton btnSynchronization;
    private MaterialButton btnLogout;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        initializeViews();
        loadProfile();

        // -----------------------------------------
        // SYNCHRONIZATION
        // -----------------------------------------

        btnSynchronization.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ProfileActivity.this,
                    SyncStatusActivity.class
            );

            startActivity(intent);
        });

        // -----------------------------------------
        // LOGOUT
        // -----------------------------------------

        btnLogout.setOnClickListener(v -> logout());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (sessionManager != null) {
            loadProfile();
        }
    }

    // ==========================================
    // INITIALIZE VIEWS
    // ==========================================

    private void initializeViews() {

        tvProfileName = findViewById(
                R.id.tvProfileName
        );

        tvProfileEmail = findViewById(
                R.id.tvProfileEmail
        );

        tvAgentId = findViewById(
                R.id.tvAgentId
        );

        tvLoginStatus = findViewById(
                R.id.tvLoginStatus
        );

        btnSynchronization = findViewById(
                R.id.btnSynchronization
        );

        btnLogout = findViewById(
                R.id.btnLogout
        );
    }

    // ==========================================
    // LOAD PROFILE
    // ==========================================

    private void loadProfile() {

        tvProfileName.setText(
                sessionManager.getAgentName()
        );

        tvProfileEmail.setText(
                sessionManager.getAgentEmail()
        );

        tvAgentId.setText(
                "Agent ID: " + sessionManager.getAgentId()
        );

        if (sessionManager.isLoggedIn()) {

            tvLoginStatus.setText(
                    "Logged in"
            );

        } else {

            tvLoginStatus.setText(
                    "Not logged in"
            );
        }
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    private void logout() {

        // 1. Clear the current agent's login session.
        sessionManager.logout();

        // 2. Go to the REAL login/start Activity.
        //    MainActivity contains the actual login screen.
        Intent intent = new Intent(
                ProfileActivity.this,
                MainActivity.class
        );

        // 3. Remove Dashboard/Profile and all previous
        //    Activities from the back stack.
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        // 4. Start the login screen.
        startActivity(intent);

        // 5. Close ProfileActivity.
        finish();
    }
}