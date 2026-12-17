package com.balu.policymate.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.balu.policymate.models.Reminder;
import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Policy;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.repositories.ReminderRepository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderScheduler {

    private final Context context;

    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final ReminderRepository reminderRepository;

    public ReminderScheduler(Context context) {

        this.context =
                context.getApplicationContext();

        policyRepository =
                new PolicyRepository(context);

        customerRepository =
                new CustomerRepository(context);

        reminderRepository =
                new ReminderRepository(context);
    }

    /*
     * Schedule one reminder.
     */
    public void scheduleReminder(
            Reminder reminder
    ) {

        if (reminder == null) {
            return;
        }

        Policy policy =
                policyRepository.getPolicyById(
                        reminder.getPolicyId()
                );

        if (policy == null) {
            return;
        }

        Customer customer =
                customerRepository.getCustomerById(
                        policy.getCustomerId()
                );

        if (customer == null) {
            return;
        }

        Calendar notificationTime =
                getNotificationTime(
                        reminder.getReminderDate()
                );

        if (notificationTime == null) {
            return;
        }

        Intent intent =
                new Intent(
                        context,
                        ReminderNotificationReceiver.class
                );

        intent.putExtra(
                ReminderNotificationReceiver.EXTRA_NOTIFICATION_ID,
                (int) reminder.getId()
        );

        intent.putExtra(
                ReminderNotificationReceiver.EXTRA_POLICY_ID,
                reminder.getPolicyId()
        );

        intent.putExtra(
                ReminderNotificationReceiver.EXTRA_REMINDER_ID,
                reminder.getId()
        );

        intent.putExtra(
                ReminderNotificationReceiver.EXTRA_CUSTOMER_NAME,
                customer.getName()
        );

        intent.putExtra(
                ReminderNotificationReceiver.EXTRA_POLICY_NUMBER,
                policy.getPolicyNumber()
        );

        intent.putExtra(
                ReminderNotificationReceiver.EXTRA_DUE_DATE,
                policy.getNextDueDate()
        );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        (int) reminder.getId(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager != null) {

            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    notificationTime.getTimeInMillis(),
                    pendingIntent
            );
        }
    }

    /*
     * Generate/schedule all reminders belonging
     * to one policy.
     */
    public void scheduleRemindersForPolicy(
            long policyId
    ) {

        Policy policy =
                policyRepository.getPolicyById(
                        policyId
                );

        if (policy == null) {
            return;
        }

        Customer customer =
                customerRepository.getCustomerById(
                        policy.getCustomerId()
                );

        if (customer == null) {
            return;
        }

        long agentId =
                customer.getAgentId();

        List<Reminder> reminders =
                reminderRepository.getRemindersByAgent(
                        agentId
                );

        if (reminders == null) {
            return;
        }

        for (Reminder reminder : reminders) {

            if (reminder.getPolicyId()
                    != policyId) {

                continue;
            }

            if ("Sent".equalsIgnoreCase(
                    reminder.getStatus()
            )) {

                continue;
            }

            scheduleReminder(
                    reminder
            );
        }
    }

    private Calendar getNotificationTime(
            String reminderDate
    ) {

        if (reminderDate == null
                || reminderDate.trim().isEmpty()) {

            return null;
        }

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        dateFormat.setLenient(false);

        try {

            Date date =
                    dateFormat.parse(
                            reminderDate
                    );

            if (date == null) {
                return null;
            }

            Calendar notificationCalendar =
                    Calendar.getInstance();

            notificationCalendar.setTime(
                    date
            );

            /*
             * Notifications are scheduled for 9:00 AM.
             */
            notificationCalendar.set(
                    Calendar.HOUR_OF_DAY,
                    9
            );

            notificationCalendar.set(
                    Calendar.MINUTE,
                    0
            );

            notificationCalendar.set(
                    Calendar.SECOND,
                    0
            );

            notificationCalendar.set(
                    Calendar.MILLISECOND,
                    0
            );

            /*
             * If today's 9:00 AM has already passed,
             * trigger shortly after generation.
             *
             * This also makes testing easier.
             */
            Calendar now =
                    Calendar.getInstance();

            if (notificationCalendar
                    .before(now)) {

                notificationCalendar =
                        Calendar.getInstance();

                notificationCalendar.add(
                        Calendar.MINUTE,
                        1
                );
            }

            return notificationCalendar;

        } catch (ParseException e) {

            e.printStackTrace();

            return null;
        }
    }

    public void cancelReminder(
            long reminderId
    ) {

        Intent intent =
                new Intent(
                        context,
                        ReminderNotificationReceiver.class
                );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        (int) reminderId,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager != null) {

            alarmManager.cancel(
                    pendingIntent
            );
        }
    }
}