package com.balu.policymate.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.balu.policymate.R;
import com.balu.policymate.activities.SendReminderActivity;

public class NotificationHelper {

    public static final String CHANNEL_ID =
            "policymate_reminders";

    private static final String CHANNEL_NAME =
            "PolicyMate Reminders";

    private static final String CHANNEL_DESCRIPTION =
            "Notifications for insurance premium reminders";

    public static void createNotificationChannel(
            Context context
    ) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            CHANNEL_NAME,
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    CHANNEL_DESCRIPTION
            );

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class
                    );

            if (manager != null) {

                manager.createNotificationChannel(
                        channel
                );
            }
        }
    }

    public static void showReminderNotification(
            Context context,
            int notificationId,
            long policyId,
            long reminderId,
            String customerName,
            String policyNumber,
            String dueDate
    ) {

        createNotificationChannel(
                context
        );

        String title =
                "Insurance Premium Reminder";

        String message =
                customerName
                        + " - Policy "
                        + policyNumber
                        + " is due on "
                        + dueDate;

        /*
         * Screen that opens when the agent
         * taps the notification.
         */
        Intent intent =
                new Intent(
                        context,
                        SendReminderActivity.class
                );

        intent.putExtra(
                SendReminderActivity.EXTRA_POLICY_ID,
                policyId
        );

        intent.putExtra(
                SendReminderActivity.EXTRA_REMINDER_ID,
                reminderId
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        context,
                        notificationId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID
                )
                        .setSmallIcon(
                                R.drawable.ic_notification
                        )
                        .setContentTitle(
                                title
                        )
                        .setContentText(
                                message
                        )
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(message)
                        )
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setContentIntent(
                                pendingIntent
                        )
                        .setAutoCancel(
                                true
                        );

        NotificationManagerCompat notificationManager =
                NotificationManagerCompat.from(
                        context
                );

        try {

            notificationManager.notify(
                    notificationId,
                    builder.build()
            );

        } catch (SecurityException e) {

            e.printStackTrace();
        }
    }
}