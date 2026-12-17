package com.balu.policymate.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SyncApi {

    private static final String TAG = "SyncApi";

    private static final String BASE_URL =
            "http://192.168.56.1/policymate_api/";

    private final ExecutorService executorService =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface SyncCallback {

        void onSuccess(String response);

        void onFailure(String error);
    }

    public void syncAgent(
            JSONObject agentData,
            SyncCallback callback
    ) {

        postJson(
                BASE_URL + "sync_agent.php",
                agentData,
                callback
        );
    }

    public void syncCustomer(
            JSONObject customerData,
            SyncCallback callback
    ) {

        postJson(
                BASE_URL + "sync_customer.php",
                customerData,
                callback
        );
    }

    private void postJson(
            String urlString,
            JSONObject jsonData,
            SyncCallback callback
    ) {

        executorService.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url =
                        new URL(urlString);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");

                connection.setConnectTimeout(
                        10000
                );

                connection.setReadTimeout(
                        10000
                );

                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                byte[] requestData =
                        jsonData
                                .toString()
                                .getBytes(
                                        StandardCharsets.UTF_8
                                );

                OutputStream outputStream =
                        connection.getOutputStream();

                outputStream.write(
                        requestData
                );

                outputStream.flush();
                outputStream.close();

                int responseCode =
                        connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200
                        && responseCode < 400) {

                    inputStream =
                            connection.getInputStream();

                } else {

                    inputStream =
                            connection.getErrorStream();
                }

                String response =
                        readResponse(
                                inputStream
                        );

                Log.d(
                        TAG,
                        "HTTP " +
                                responseCode +
                                ": " +
                                response
                );

                if (responseCode >= 200
                        && responseCode < 300) {

                    mainHandler.post(() ->
                            callback.onSuccess(
                                    response
                            )
                    );

                } else {

                    mainHandler.post(() ->
                            callback.onFailure(
                                    "HTTP " +
                                            responseCode +
                                            ": " +
                                            response
                            )
                    );
                }

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Sync request failed",
                        e
                );

                mainHandler.post(() ->
                        callback.onFailure(
                                e.getMessage() != null
                                        ? e.getMessage()
                                        : "Network error"
                        )
                );

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private String readResponse(
            InputStream inputStream
    ) throws Exception {

        if (inputStream == null) {
            return "";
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

        while ((line = reader.readLine()) != null) {

            response.append(line);
        }

        reader.close();

        return response.toString();
    }
}