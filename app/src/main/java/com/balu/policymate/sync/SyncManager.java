package com.balu.policymate.sync;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.balu.policymate.models.Agent;
import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Payment;
import com.balu.policymate.models.Policy;
import com.balu.policymate.models.Reminder;
import com.balu.policymate.repositories.AgentRepository;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.repositories.PaymentRepository;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.repositories.ReminderRepository;
import com.balu.policymate.repositories.SyncQueueRepository;
import com.balu.policymate.repositories.SyncStatusRepository;
import com.balu.policymate.utils.SessionManager;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class SyncManager {

    private static final String BASE_URL =
            "http://192.168.56.1/policymate_api/";

    private final SyncQueueRepository syncQueueRepository;
    private final AgentRepository agentRepository;
    private final CustomerRepository customerRepository;
    private final PolicyRepository policyRepository;
    private final PaymentRepository paymentRepository;
    private final ReminderRepository reminderRepository;
    private final SyncStatusRepository syncStatusRepository;
    private final SessionManager sessionManager;

    public interface SyncCallback {

        void onSuccess();

        void onFailure(String message);
    }

    public SyncManager(Context context) {

        Context appContext =
                context.getApplicationContext();

        syncQueueRepository =
                new SyncQueueRepository(appContext);

        agentRepository =
                new AgentRepository(appContext);

        customerRepository =
                new CustomerRepository(appContext);

        policyRepository =
                new PolicyRepository(appContext);

        paymentRepository =
                new PaymentRepository(appContext);

        reminderRepository =
                new ReminderRepository(appContext);

        syncStatusRepository =
                new SyncStatusRepository(appContext);

        sessionManager =
                new SessionManager(appContext);
    }

    public int getPendingChangesCount() {

        return syncQueueRepository
                .getPendingCount();
    }

    public List<SyncQueueRepository.SyncQueueItem>
    getPendingItems() {

        return syncQueueRepository
                .getPendingItems();
    }

    public boolean hasPendingChanges() {

        return getPendingChangesCount() > 0;
    }

    public void startSync(
            SyncCallback callback
    ) {

        new Thread(() -> {

            try {

                long agentId =
                        sessionManager.getAgentId();

                if (agentId == -1) {

                    postFailure(
                            callback,
                            "Session expired. Please login again."
                    );

                    return;
                }

                // ==========================================
                // 1. SYNCHRONIZE AGENT
                // ==========================================

                Agent agent =
                        agentRepository.getAgentById(
                                agentId
                        );

                if (agent == null) {

                    postFailure(
                            callback,
                            "Agent data not found on device."
                    );

                    return;
                }

                JSONObject agentJson =
                        new JSONObject();

                agentJson.put(
                        "id",
                        agent.getId()
                );

                agentJson.put(
                        "name",
                        agent.getName()
                );

                agentJson.put(
                        "email",
                        agent.getEmail()
                );

                agentJson.put(
                        "password_hash",
                        agent.getPasswordHash()
                );

                agentJson.put(
                        "mobile",
                        agent.getMobile()
                );

                agentJson.put(
                        "created_at",
                        agent.getCreatedAt()
                );

                agentJson.put(
                        "updated_at",
                        agent.getUpdatedAt()
                );

                String agentResponse =
                        sendPostRequest(
                                BASE_URL +
                                        "sync_agent.php",
                                agentJson.toString()
                        );

                JSONObject agentResult =
                        new JSONObject(
                                agentResponse
                        );

                if (!agentResult.optBoolean(
                        "success",
                        false
                )) {

                    postFailure(
                            callback,
                            agentResult.optString(
                                    "message",
                                    "Agent synchronization failed."
                            )
                    );

                    return;
                }

                // ==========================================
                // 2. SYNCHRONIZE PENDING CHANGES
                // ==========================================

                List<SyncQueueRepository.SyncQueueItem>
                        pendingItems =
                        syncQueueRepository
                                .getPendingItems();

                for (
                        SyncQueueRepository.SyncQueueItem item :
                        pendingItems
                ) {

                    if ("CUSTOMER".equals(
                            item.entityType
                    )) {

                        if (
                                "INSERT".equals(
                                        item.operation
                                )
                                        ||
                                        "UPDATE".equals(
                                                item.operation
                                        )
                        ) {

                            syncCustomer(item);
                        }

                    } else if ("POLICY".equals(
                            item.entityType
                    )) {

                        if (
                                "INSERT".equals(
                                        item.operation
                                )
                                        ||
                                        "UPDATE".equals(
                                                item.operation
                                        )
                        ) {

                            syncPolicy(item);
                        }

                    } else if ("PAYMENT".equals(
                            item.entityType
                    )) {

                        if (
                                "INSERT".equals(
                                        item.operation
                                )
                                        ||
                                        "UPDATE".equals(
                                                item.operation
                                        )
                        ) {

                            syncPayment(item);
                        }

                    } else if ("REMINDER".equals(
                            item.entityType
                    )) {

                        if (
                                "INSERT".equals(
                                        item.operation
                                )
                                        ||
                                        "UPDATE".equals(
                                                item.operation
                                        )
                        ) {

                            syncReminder(item);
                        }
                    }
                }

                // ==========================================
                // 3. SAVE LAST SYNC TIME
                // ==========================================

                String syncTime =
                        new java.text.SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                java.util.Locale.getDefault()
                        ).format(
                                new java.util.Date()
                        );

                syncStatusRepository
                        .saveLastSyncTime(
                                syncTime
                        );

                postSuccess(callback);

            } catch (Exception e) {

                postFailure(
                        callback,
                        e.getMessage() != null
                                ? e.getMessage()
                                : "Synchronization failed."
                );
            }

        }).start();
    }

    // ==========================================
    // CUSTOMER
    // ==========================================

    private void syncCustomer(
            SyncQueueRepository.SyncQueueItem item
    ) {

        try {

            Customer customer =
                    customerRepository
                            .getCustomerById(
                                    item.entityId
                            );

            if (customer == null) {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );

                return;
            }

            JSONObject json =
                    new JSONObject();

            json.put(
                    "id",
                    customer.getId()
            );

            json.put(
                    "agent_id",
                    customer.getAgentId()
            );

            json.put(
                    "name",
                    customer.getName()
            );

            json.put(
                    "mobile",
                    customer.getMobile()
            );

            json.put(
                    "email",
                    customer.getEmail()
            );

            json.put(
                    "address",
                    customer.getAddress()
            );

            json.put(
                    "notes",
                    customer.getNotes()
            );

            json.put(
                    "created_at",
                    customer.getCreatedAt()
            );

            json.put(
                    "updated_at",
                    customer.getUpdatedAt()
            );

            String response =
                    sendPostRequest(
                            BASE_URL +
                                    "sync_customer.php",
                            json.toString()
                    );

            JSONObject result =
                    new JSONObject(response);

            if (result.optBoolean(
                    "success",
                    false
            )) {

                syncQueueRepository
                        .deleteCompletedItem(
                                item.id
                        );

            } else {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );
            }

        } catch (Exception e) {

            syncQueueRepository.updateStatus(
                    item.id,
                    "FAILED"
            );
        }
    }

    // ==========================================
    // POLICY
    // ==========================================

    private void syncPolicy(
            SyncQueueRepository.SyncQueueItem item
    ) {

        try {

            Policy policy =
                    policyRepository
                            .getPolicyById(
                                    item.entityId
                            );

            if (policy == null) {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );

                return;
            }

            JSONObject json =
                    new JSONObject();

            json.put(
                    "id",
                    policy.getId()
            );

            json.put(
                    "customer_id",
                    policy.getCustomerId()
            );

            json.put(
                    "policy_number",
                    policy.getPolicyNumber()
            );

            json.put(
                    "policy_type",
                    policy.getPolicyType()
            );

            json.put(
                    "insurer",
                    policy.getInsurer()
            );

            json.put(
                    "premium_amount",
                    policy.getPremiumAmount()
            );

            json.put(
                    "premium_frequency",
                    policy.getPremiumFrequency()
            );

            json.put(
                    "start_date",
                    policy.getStartDate()
            );

            json.put(
                    "next_due_date",
                    policy.getNextDueDate()
            );

            json.put(
                    "policy_term",
                    policy.getPolicyTerm()
            );

            json.put(
                    "status",
                    policy.getStatus()
            );

            json.put(
                    "nominee",
                    policy.getNominee()
            );

            json.put(
                    "created_at",
                    policy.getCreatedAt()
            );

            json.put(
                    "updated_at",
                    policy.getUpdatedAt()
            );

            String response =
                    sendPostRequest(
                            BASE_URL +
                                    "sync_policy.php",
                            json.toString()
                    );

            JSONObject result =
                    new JSONObject(response);

            if (result.optBoolean(
                    "success",
                    false
            )) {

                syncQueueRepository
                        .deleteCompletedItem(
                                item.id
                        );

            } else {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );
            }

        } catch (Exception e) {

            syncQueueRepository.updateStatus(
                    item.id,
                    "FAILED"
            );
        }
    }

    // ==========================================
    // PAYMENT
    // ==========================================

    private void syncPayment(
            SyncQueueRepository.SyncQueueItem item
    ) {

        try {

            Payment payment =
                    paymentRepository
                            .getPaymentById(
                                    item.entityId
                            );

            if (payment == null) {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );

                return;
            }

            JSONObject json =
                    new JSONObject();

            json.put(
                    "id",
                    payment.getId()
            );

            json.put(
                    "policy_id",
                    payment.getPolicyId()
            );

            json.put(
                    "amount",
                    payment.getAmount()
            );

            json.put(
                    "payment_date",
                    payment.getPaymentDate()
            );

            json.put(
                    "payment_mode",
                    payment.getPaymentMode()
            );

            json.put(
                    "notes",
                    payment.getNotes()
            );

            json.put(
                    "created_at",
                    payment.getCreatedAt()
            );

            String response =
                    sendPostRequest(
                            BASE_URL +
                                    "sync_payment.php",
                            json.toString()
                    );

            JSONObject result =
                    new JSONObject(response);

            if (result.optBoolean(
                    "success",
                    false
            )) {

                syncQueueRepository
                        .deleteCompletedItem(
                                item.id
                        );

            } else {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );
            }

        } catch (Exception e) {

            syncQueueRepository.updateStatus(
                    item.id,
                    "FAILED"
            );
        }
    }

    // ==========================================
    // REMINDER
    // ==========================================

    private void syncReminder(
            SyncQueueRepository.SyncQueueItem item
    ) {

        try {

            Reminder reminder =
                    reminderRepository
                            .getReminderById(
                                    item.entityId
                            );

            if (reminder == null) {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );

                return;
            }

            JSONObject json =
                    new JSONObject();

            json.put(
                    "id",
                    reminder.getId()
            );

            json.put(
                    "policy_id",
                    reminder.getPolicyId()
            );

            json.put(
                    "reminder_date",
                    reminder.getReminderDate()
            );

            json.put(
                    "reminder_type",
                    reminder.getReminderType()
            );

            json.put(
                    "channel",
                    reminder.getChannel()
            );

            json.put(
                    "status",
                    reminder.getStatus()
            );

            json.put(
                    "created_at",
                    reminder.getCreatedAt()
            );

            String response =
                    sendPostRequest(
                            BASE_URL +
                                    "sync_reminder.php",
                            json.toString()
                    );

            JSONObject result =
                    new JSONObject(response);

            if (result.optBoolean(
                    "success",
                    false
            )) {

                syncQueueRepository
                        .deleteCompletedItem(
                                item.id
                        );

            } else {

                syncQueueRepository.updateStatus(
                        item.id,
                        "FAILED"
                );
            }

        } catch (Exception e) {

            syncQueueRepository.updateStatus(
                    item.id,
                    "FAILED"
            );
        }
    }

    // ==========================================
    // HTTP POST
    // ==========================================

    private String sendPostRequest(
            String urlString,
            String jsonData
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

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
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

            byte[] data =
                    jsonData.getBytes(
                            StandardCharsets.UTF_8
                    );

            OutputStream outputStream =
                    connection.getOutputStream();

            outputStream.write(data);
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
                            "HTTP " +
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
                    (line = reader.readLine())
                            != null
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

    // ==========================================
    // CALLBACK SUCCESS
    // ==========================================

    private void postSuccess(
            SyncCallback callback
    ) {

        new Handler(
                Looper.getMainLooper()
        ).post(
                callback::onSuccess
        );
    }

    // ==========================================
    // CALLBACK FAILURE
    // ==========================================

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