package com.balu.policymate.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.balu.policymate.models.Reminder;
import com.balu.policymate.repositories.ReminderRepository;
import com.balu.policymate.services.ReminderEngine;
import com.balu.policymate.utils.SessionManager;

import java.util.List;

public class DailyReminderCheckReceiver
        extends BroadcastReceiver {

    public static final String EXTRA_AGENT_ID =
            "agent_id";

    @Override
    public void onReceive(
            Context context,
            Intent intent
    ) {

        long agentId =
                intent.getLongExtra(
                        EXTRA_AGENT_ID,
                        -1
                );

        if (agentId == -1) {

            return;
        }

        try {

            /*
             * Generate any reminder that has
             * become due today.
             */
            ReminderEngine reminderEngine =
                    new ReminderEngine(context);

            reminderEngine.generateReminders(
                    agentId
            );

            /*
             * Load all reminders for this agent
             * and schedule notifications.
             */
            ReminderRepository reminderRepository =
                    new ReminderRepository(context);

            List<Reminder> reminders =
                    reminderRepository.getRemindersByAgent(
                            agentId
                    );

            ReminderScheduler reminderScheduler =
                    new ReminderScheduler(context);

            if (reminders != null) {

                for (Reminder reminder : reminders) {

                    if ("Sent".equalsIgnoreCase(
                            reminder.getStatus()
                    )) {

                        continue;
                    }

                    reminderScheduler.scheduleReminder(
                            reminder
                    );
                }
            }

            /*
             * Schedule the next daily check.
             */
            scheduleNextCheck(
                    context,
                    agentId
            );

        } catch (Exception e) {

            e.printStackTrace();

            /*
             * Even if something fails during
             * this check, schedule the next one.
             */
            scheduleNextCheck(
                    context,
                    agentId
            );
        }
    }

    public static void scheduleNextCheck(
            Context context,
            long agentId
    ) {

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager == null) {

            return;
        }

        Intent intent =
                new Intent(
                        context,
                        DailyReminderCheckReceiver.class
                );

        intent.putExtra(
                EXTRA_AGENT_ID,
                agentId
        );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        (int) agentId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        /*
         * Schedule the next check for 8:00 AM.
         */
        java.util.Calendar calendar =
                java.util.Calendar.getInstance();

        calendar.add(
                java.util.Calendar.DAY_OF_YEAR,
                1
        );

        calendar.set(
                java.util.Calendar.HOUR_OF_DAY,
                8
        );

        calendar.set(
                java.util.Calendar.MINUTE,
                0
        );

        calendar.set(
                java.util.Calendar.SECOND,
                0
        );

        calendar.set(
                java.util.Calendar.MILLISECOND,
                0
        );

        alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                pendingIntent
        );
    }
}