package com.balu.policymate.repositories;

import android.content.Context;
import android.content.SharedPreferences;

public class SyncStatusRepository {

    private static final String PREF_NAME =
            "policymate_sync_status";

    private static final String KEY_LAST_SYNC =
            "last_sync_time";

    private final SharedPreferences preferences;

    public SyncStatusRepository(Context context) {

        preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    public void saveLastSyncTime(
            String syncTime
    ) {

        preferences.edit()
                .putString(
                        KEY_LAST_SYNC,
                        syncTime
                )
                .apply();
    }

    public String getLastSyncTime() {

        return preferences.getString(
                KEY_LAST_SYNC,
                "Never"
        );
    }

    public boolean hasSyncedBefore() {

        String lastSync =
                preferences.getString(
                        KEY_LAST_SYNC,
                        ""
                );

        return lastSync != null
                && !lastSync.isEmpty();
    }

    public void clearLastSyncTime() {

        preferences.edit()
                .remove(KEY_LAST_SYNC)
                .apply();
    }
}