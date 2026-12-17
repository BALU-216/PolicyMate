package com.balu.policymate.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.repositories.SyncQueueRepository;
import com.balu.policymate.sync.FullSyncManager;
import com.google.android.material.button.MaterialButton;

public class SyncStatusActivity
        extends AppCompatActivity {

    private TextView tvLastSync;
    private TextView tvPendingChanges;
    private TextView tvSyncStatus;

    private MaterialButton btnSyncNow;

    private SyncQueueRepository syncQueueRepository;

    private boolean syncInProgress = false;

    private static final String PREF_NAME =
            "policymate_sync";

    private static final String KEY_LAST_SYNC =
            "last_sync";

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_sync_status
        );

        initializeViews();

        syncQueueRepository =
                new SyncQueueRepository(
                        this
                );

        loadStatus();

        btnSyncNow.setOnClickListener(
                v -> startFullSync()
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (syncQueueRepository != null) {

            loadStatus();
        }
    }

    private void initializeViews() {

        tvLastSync =
                findViewById(
                        R.id.tvLastSync
                );

        tvPendingChanges =
                findViewById(
                        R.id.tvPendingChanges
                );

        tvSyncStatus =
                findViewById(
                        R.id.tvSyncStatus
                );

        btnSyncNow =
                findViewById(
                        R.id.btnSyncNow
                );
    }

    private void loadStatus() {

        int pending =
                syncQueueRepository
                        .getPendingCount();

        tvPendingChanges.setText(
                "Pending Changes: " +
                        pending
        );

        String lastSync =
                getSharedPreferences(
                        PREF_NAME,
                        MODE_PRIVATE
                ).getString(
                        KEY_LAST_SYNC,
                        "Never"
                );

        tvLastSync.setText(
                "Last Sync: " +
                        lastSync
        );

        if (!syncInProgress) {

            tvSyncStatus.setText(
                    "Status: Ready"
            );

            btnSyncNow.setEnabled(
                    true
            );
        }
    }

    private void startFullSync() {

        if (syncInProgress) {
            return;
        }

        syncInProgress = true;

        btnSyncNow.setEnabled(
                false
        );

        tvSyncStatus.setText(
                "Status: Synchronizing..."
        );

        FullSyncManager manager =
                new FullSyncManager(
                        this
                );

        manager.startFullSync(
                new FullSyncManager.SyncCallback() {

                    @Override
                    public void onSuccess() {

                        syncInProgress =
                                false;

                        String syncTime =
                                new java.text.SimpleDateFormat(
                                        "yyyy-MM-dd HH:mm:ss",
                                        java.util.Locale.getDefault()
                                ).format(
                                        new java.util.Date()
                                );

                        getSharedPreferences(
                                PREF_NAME,
                                MODE_PRIVATE
                        )
                                .edit()
                                .putString(
                                        KEY_LAST_SYNC,
                                        syncTime
                                )
                                .apply();

                        btnSyncNow.setEnabled(
                                true
                        );

                        tvSyncStatus.setText(
                                "Status: Synchronization Complete"
                        );

                        loadStatus();

                        Toast.makeText(
                                SyncStatusActivity.this,
                                "Synchronization completed successfully.",
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    @Override
                    public void onFailure(
                            String message
                    ) {

                        syncInProgress =
                                false;

                        btnSyncNow.setEnabled(
                                true
                        );

                        tvSyncStatus.setText(
                                "Status: Synchronization Failed"
                        );

                        Toast.makeText(
                                SyncStatusActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}