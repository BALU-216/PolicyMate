package com.balu.policymate.sync;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;

import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.repositories.SyncStatusRepository;
import com.balu.policymate.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FullSyncManager {

    private static final String BASE_URL =
            "http://192.168.56.1/policymate_api/";

    private final Context context;
    private final SessionManager sessionManager;
    private final PolicyMateDatabaseHelper databaseHelper;
    private final SyncStatusRepository syncStatusRepository;

    public interface SyncCallback {

        void onSuccess();

        void onFailure(String message);
    }

    public FullSyncManager(Context context) {

        this.context =
                context.getApplicationContext();

        sessionManager =
                new SessionManager(
                        this.context
                );

        databaseHelper =
                new PolicyMateDatabaseHelper(
                        this.context
                );

        syncStatusRepository =
                new SyncStatusRepository(
                        this.context
                );
    }

    public void startFullSync(
            SyncCallback callback
    ) {

        long agentId =
                sessionManager.getAgentId();

        if (agentId == -1) {

            postFailure(
                    callback,
                    "Session expired. Please login again."
            );

            return;
        }

        SyncManager syncManager =
                new SyncManager(context);

        syncManager.startSync(
                new SyncManager.SyncCallback() {

                    @Override
                    public void onSuccess() {

                        pullServerData(
                                agentId,
                                callback
                        );
                    }

                    @Override
                    public void onFailure(
                            String message
                    ) {

                        postFailure(
                                callback,
                                message
                        );
                    }
                }
        );
    }

    private void pullServerData(
            long agentId,
            SyncCallback callback
    ) {

        new Thread(() -> {

            try {

                JSONObject request =
                        new JSONObject();

                request.put(
                        "agent_id",
                        agentId
                );

                String response =
                        sendPostRequest(
                                BASE_URL +
                                        "sync_pull.php",
                                request.toString()
                        );

                JSONObject result =
                        new JSONObject(
                                response
                        );

                if (!result.optBoolean(
                        "success",
                        false
                )) {

                    postFailure(
                            callback,
                            result.optString(
                                    "message",
                                    "Server restore failed."
                            )
                    );

                    return;
                }

                JSONObject data =
                        result.getJSONObject(
                                "data"
                        );

                restoreDatabase(
                        data
                );

                String syncTime =
                        new SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                Locale.getDefault()
                        ).format(
                                new Date()
                        );

                syncStatusRepository
                        .saveLastSyncTime(
                                syncTime
                        );

                postSuccess(
                        callback
                );

            } catch (Exception e) {

                postFailure(
                        callback,
                        e.getMessage() != null
                                ? e.getMessage()
                                : "Full synchronization failed."
                );
            }

        }).start();
    }

    /*
     * IMPORTANT:
     *
     * The method now declares:
     *
     * throws Exception
     *
     * This allows JSONObject.getJSONObject()
     * and JSONArray.getJSONObject() to throw
     * JSONException safely.
     *
     * The caller already has try/catch(Exception),
     * so no additional handling is required.
     */
    private void restoreDatabase(
            JSONObject data
    ) throws Exception {

        SQLiteDatabase db =
                databaseHelper
                        .getWritableDatabase();

        db.beginTransaction();

        try {

            // ==========================================
            // AGENT
            // ==========================================

            JSONObject agent =
                    data.optJSONObject(
                            "agent"
                    );

            if (agent != null) {

                ContentValues values =
                        new ContentValues();

                values.put(
                        "id",
                        agent.optLong("id")
                );

                values.put(
                        "name",
                        agent.optString("name")
                );

                values.put(
                        "email",
                        agent.optString("email")
                );

                values.put(
                        "password_hash",
                        agent.optString(
                                "password_hash",
                                ""
                        )
                );

                values.put(
                        "mobile",
                        agent.optString(
                                "mobile",
                                ""
                        )
                );

                values.put(
                        "created_at",
                        agent.optString(
                                "created_at",
                                ""
                        )
                );

                values.put(
                        "updated_at",
                        agent.optString(
                                "updated_at",
                                ""
                        )
                );

                upsert(
                        db,
                        "agents",
                        values,
                        agent.optLong("id")
                );
            }

            // ==========================================
            // CUSTOMERS
            // ==========================================

            JSONArray customers =
                    data.optJSONArray(
                            "customers"
                    );

            if (customers != null) {

                for (
                        int i = 0;
                        i < customers.length();
                        i++
                ) {

                    JSONObject customer =
                            customers.getJSONObject(i);

                    ContentValues values =
                            new ContentValues();

                    values.put(
                            "id",
                            customer.optLong("id")
                    );

                    values.put(
                            "agent_id",
                            customer.optLong(
                                    "agent_id"
                            )
                    );

                    values.put(
                            "name",
                            customer.optString(
                                    "name"
                            )
                    );

                    values.put(
                            "mobile",
                            customer.optString(
                                    "mobile",
                                    ""
                            )
                    );

                    values.put(
                            "email",
                            customer.optString(
                                    "email",
                                    ""
                            )
                    );

                    values.put(
                            "address",
                            customer.optString(
                                    "address",
                                    ""
                            )
                    );

                    values.put(
                            "notes",
                            customer.optString(
                                    "notes",
                                    ""
                            )
                    );

                    values.put(
                            "created_at",
                            customer.optString(
                                    "created_at",
                                    ""
                            )
                    );

                    values.put(
                            "updated_at",
                            customer.optString(
                                    "updated_at",
                                    ""
                            )
                    );

                    upsert(
                            db,
                            "customers",
                            values,
                            customer.optLong("id")
                    );
                }
            }

            // ==========================================
            // POLICIES
            // ==========================================

            JSONArray policies =
                    data.optJSONArray(
                            "policies"
                    );

            if (policies != null) {

                for (
                        int i = 0;
                        i < policies.length();
                        i++
                ) {

                    JSONObject policy =
                            policies.getJSONObject(i);

                    ContentValues values =
                            new ContentValues();

                    values.put(
                            "id",
                            policy.optLong("id")
                    );

                    values.put(
                            "customer_id",
                            policy.optLong(
                                    "customer_id"
                            )
                    );

                    values.put(
                            "policy_number",
                            policy.optString(
                                    "policy_number"
                            )
                    );

                    values.put(
                            "policy_type",
                            policy.optString(
                                    "policy_type",
                                    ""
                            )
                    );

                    values.put(
                            "insurer",
                            policy.optString(
                                    "insurer",
                                    ""
                            )
                    );

                    values.put(
                            "premium_amount",
                            policy.optDouble(
                                    "premium_amount",
                                    0
                            )
                    );

                    values.put(
                            "premium_frequency",
                            policy.optString(
                                    "premium_frequency",
                                    ""
                            )
                    );

                    values.put(
                            "start_date",
                            policy.optString(
                                    "start_date",
                                    ""
                            )
                    );

                    values.put(
                            "next_due_date",
                            policy.optString(
                                    "next_due_date",
                                    ""
                            )
                    );

                    values.put(
                            "policy_term",
                            policy.optString(
                                    "policy_term",
                                    ""
                            )
                    );

                    values.put(
                            "status",
                            policy.optString(
                                    "status",
                                    ""
                            )
                    );

                    values.put(
                            "nominee",
                            policy.optString(
                                    "nominee",
                                    ""
                            )
                    );

                    values.put(
                            "created_at",
                            policy.optString(
                                    "created_at",
                                    ""
                            )
                    );

                    values.put(
                            "updated_at",
                            policy.optString(
                                    "updated_at",
                                    ""
                            )
                    );

                    upsert(
                            db,
                            "policies",
                            values,
                            policy.optLong("id")
                    );
                }
            }

            // ==========================================
            // PAYMENTS
            // ==========================================

            JSONArray payments =
                    data.optJSONArray(
                            "payments"
                    );

            if (payments != null) {

                for (
                        int i = 0;
                        i < payments.length();
                        i++
                ) {

                    JSONObject payment =
                            payments.getJSONObject(i);

                    ContentValues values =
                            new ContentValues();

                    values.put(
                            "id",
                            payment.optLong("id")
                    );

                    values.put(
                            "policy_id",
                            payment.optLong(
                                    "policy_id"
                            )
                    );

                    values.put(
                            "amount",
                            payment.optDouble(
                                    "amount",
                                    0
                            )
                    );

                    values.put(
                            "payment_date",
                            payment.optString(
                                    "payment_date",
                                    ""
                            )
                    );

                    values.put(
                            "payment_mode",
                            payment.optString(
                                    "payment_mode",
                                    ""
                            )
                    );

                    values.put(
                            "notes",
                            payment.optString(
                                    "notes",
                                    ""
                            )
                    );

                    values.put(
                            "created_at",
                            payment.optString(
                                    "created_at",
                                    ""
                            )
                    );

                    upsert(
                            db,
                            "payments",
                            values,
                            payment.optLong("id")
                    );
                }
            }

            // ==========================================
            // REMINDERS
            // ==========================================

            JSONArray reminders =
                    data.optJSONArray(
                            "reminders"
                    );

            if (reminders != null) {

                for (
                        int i = 0;
                        i < reminders.length();
                        i++
                ) {

                    JSONObject reminder =
                            reminders.getJSONObject(i);

                    ContentValues values =
                            new ContentValues();

                    values.put(
                            "id",
                            reminder.optLong("id")
                    );

                    values.put(
                            "policy_id",
                            reminder.optLong(
                                    "policy_id"
                            )
                    );

                    values.put(
                            "reminder_date",
                            reminder.optString(
                                    "reminder_date",
                                    ""
                            )
                    );

                    values.put(
                            "reminder_type",
                            reminder.optString(
                                    "reminder_type",
                                    ""
                            )
                    );

                    values.put(
                            "channel",
                            reminder.optString(
                                    "channel",
                                    ""
                            )
                    );

                    values.put(
                            "status",
                            reminder.optString(
                                    "status",
                                    ""
                            )
                    );

                    values.put(
                            "created_at",
                            reminder.optString(
                                    "created_at",
                                    ""
                            )
                    );

                    upsert(
                            db,
                            "reminders",
                            values,
                            reminder.optLong("id")
                    );
                }
            }

            db.setTransactionSuccessful();

        } finally {

            db.endTransaction();
            db.close();
        }
    }

    private void upsert(
            SQLiteDatabase db,
            String table,
            ContentValues values,
            long id
    ) {

        int updated =
                db.update(
                        table,
                        values,
                        "id = ?",
                        new String[]{
                                String.valueOf(id)
                        }
                );

        if (updated == 0) {

            db.insertOrThrow(
                    table,
                    null,
                    values
            );
        }
    }

    private String sendPostRequest(
            String urlString,
            String jsonBody
    ) throws Exception {

        HttpURLConnection connection =
                null;

        try {

            URL url =
                    new URL(urlString);

            connection =
                    (HttpURLConnection)
                            url.openConnection();

            connection.setRequestMethod(
                    "POST"
            );

            connection.setConnectTimeout(
                    10000
            );

            connection.setReadTimeout(
                    15000
            );

            connection.setDoOutput(
                    true
            );

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            byte[] body =
                    jsonBody.getBytes(
                            StandardCharsets.UTF_8
                    );

            OutputStream outputStream =
                    connection.getOutputStream();

            outputStream.write(body);
            outputStream.flush();
            outputStream.close();

            int responseCode =
                    connection.getResponseCode();

            InputStream inputStream;

            if (
                    responseCode >= 200 &&
                            responseCode < 300
            ) {

                inputStream =
                        connection.getInputStream();

            } else {

                inputStream =
                        connection.getErrorStream();

                if (inputStream == null) {

                    throw new Exception(
                            "Server returned HTTP " +
                                    responseCode
                    );
                }
            }

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    inputStream,
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder response =
                    new StringBuilder();

            String line;

            while (
                    (line = reader.readLine()) != null
            ) {

                response.append(line);
            }

            reader.close();

            if (
                    responseCode < 200 ||
                            responseCode >= 300
            ) {

                throw new Exception(
                        "HTTP " +
                                responseCode +
                                ": " +
                                response
                );
            }

            return response.toString();

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void postSuccess(
            SyncCallback callback
    ) {

        new Handler(
                Looper.getMainLooper()
        ).post(
                callback::onSuccess
        );
    }

    private void postFailure(
            SyncCallback callback,
            String message
    ) {

        new Handler(
                Looper.getMainLooper()
        ).post(
                () -> callback.onFailure(message)
        );
    }
}