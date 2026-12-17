package com.balu.policymate.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "policymate_session";

    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_AGENT_ID = "agent_id";
    private static final String KEY_AGENT_NAME = "agent_name";
    private static final String KEY_AGENT_EMAIL = "agent_email";

    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        editor = preferences.edit();
    }

    public void createSession(
            long agentId,
            String agentName,
            String agentEmail
    ) {

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_AGENT_ID, agentId);
        editor.putString(KEY_AGENT_NAME, agentName);
        editor.putString(KEY_AGENT_EMAIL, agentEmail);

        editor.apply();
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(
                KEY_IS_LOGGED_IN,
                false
        );
    }

    public long getAgentId() {
        return preferences.getLong(
                KEY_AGENT_ID,
                -1
        );
    }

    public String getAgentName() {
        return preferences.getString(
                KEY_AGENT_NAME,
                ""
        );
    }

    public String getAgentEmail() {
        return preferences.getString(
                KEY_AGENT_EMAIL,
                ""
        );
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}