package com.balu.policymate.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderNotificationReceiver
        extends BroadcastReceiver {

    public static final String EXTRA_NOTIFICATION_ID =
            "notification_id";

    public static final String EXTRA_CUSTOMER_NAME =
            "customer_name";

    public static final String EXTRA_POLICY_NUMBER =
            "policy_number";

    public static final String EXTRA_DUE_DATE =
            "due_date";

    public static final String EXTRA_POLICY_ID =
            "policy_id";

    public static final String EXTRA_REMINDER_ID =
            "reminder_id";

    @Override
    public void onReceive(
            Context context,
            Intent intent
    ) {

        int notificationId =
                intent.getIntExtra(
                        EXTRA_NOTIFICATION_ID,
                        (int) System.currentTimeMillis()
                );

        long policyId =
                intent.getLongExtra(
                        EXTRA_POLICY_ID,
                        -1
                );

        long reminderId =
                intent.getLongExtra(
                        EXTRA_REMINDER_ID,
                        -1
                );

        String customerName =
                intent.getStringExtra(
                        EXTRA_CUSTOMER_NAME
                );

        String policyNumber =
                intent.getStringExtra(
                        EXTRA_POLICY_NUMBER
                );

        String dueDate =
                intent.getStringExtra(
                        EXTRA_DUE_DATE
                );

        if (customerName == null
                || customerName.trim().isEmpty()) {

            customerName = "Customer";
        }

        if (policyNumber == null
                || policyNumber.trim().isEmpty()) {

            policyNumber = "Policy";
        }

        if (dueDate == null
                || dueDate.trim().isEmpty()) {

            dueDate = "upcoming";
        }

        NotificationHelper.showReminderNotification(
                context,
                notificationId,
                policyId,
                reminderId,
                customerName,
                policyNumber,
                dueDate
        );
    }
}