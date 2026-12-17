package com.balu.policymate.services;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.models.Reminder;
import com.balu.policymate.repositories.ReminderRepository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReminderEngine {

    private final PolicyMateDatabaseHelper databaseHelper;
    private final ReminderRepository reminderRepository;

    public ReminderEngine(Context context) {

        databaseHelper =
                new PolicyMateDatabaseHelper(context);

        reminderRepository =
                new ReminderRepository(context);
    }

    /*
     * Generates reminders for all policies
     * belonging to the given agent.
     */
    public void generateReminders(long agentId) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT p.id, p.next_due_date " +
                        "FROM policies p " +
                        "INNER JOIN customers c " +
                        "ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ? " +
                        "AND p.next_due_date IS NOT NULL " +
                        "AND p.next_due_date != ''";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId)
                        }
                );

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        dateFormat.setLenient(false);

        Calendar today =
                Calendar.getInstance();

        clearTime(today);

        while (cursor.moveToNext()) {

            long policyId =
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    "id"
                            )
                    );

            String dueDate =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "next_due_date"
                            )
                    );

            processPolicyReminder(
                    policyId,
                    dueDate,
                    dateFormat,
                    today
            );
        }

        cursor.close();
        db.close();
    }

    /*
     * Generates the appropriate reminder for
     * one specific policy.
     */
    public void generateRemindersForPolicy(
            long policyId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT id, next_due_date " +
                        "FROM policies " +
                        "WHERE id = ? " +
                        "AND next_due_date IS NOT NULL " +
                        "AND next_due_date != ''";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(policyId)
                        }
                );

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        dateFormat.setLenient(false);

        Calendar today =
                Calendar.getInstance();

        clearTime(today);

        if (cursor.moveToFirst()) {

            long foundPolicyId =
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    "id"
                            )
                    );

            String dueDate =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    "next_due_date"
                            )
                    );

            processPolicyReminder(
                    foundPolicyId,
                    dueDate,
                    dateFormat,
                    today
            );
        }

        cursor.close();
        db.close();
    }

    /*
     * Contains the common reminder-generation
     * logic used by both methods.
     */
    private void processPolicyReminder(
            long policyId,
            String dueDate,
            SimpleDateFormat dateFormat,
            Calendar today
    ) {

        if (dueDate == null
                || dueDate.trim().isEmpty()) {

            return;
        }

        try {

            Date parsedDueDate =
                    dateFormat.parse(
                            dueDate
                    );

            if (parsedDueDate == null) {
                return;
            }

            Calendar dueCalendar =
                    Calendar.getInstance();

            dueCalendar.setTime(
                    parsedDueDate
            );

            clearTime(dueCalendar);

            long difference =
                    dueCalendar.getTimeInMillis()
                            - today.getTimeInMillis();

            long daysRemaining =
                    difference /
                            (24 * 60 * 60 * 1000L);

            // ALL must contain every policy with a valid due date. Keep one
            // active countdown reminder for future policies, updating its
            // label each day instead of creating a new row every day.
            String reminderType;
            if (daysRemaining > 0) {
                reminderType = daysRemaining + " Days Before";
            } else if (daysRemaining == 0) {
                reminderType = "Due Today";
            } else {
                reminderType = "Overdue";
            }

            // If an agent sent an early reminder, preserve that history. Do
            // not create another active reminder until the policy enters the
            // seven-day window (or becomes due/overdue).
            boolean alreadySent =
                    reminderRepository.hasInitiatedOrSentReminder(
                            policyId,
                            dueDate
                    );

            boolean alreadySentInsideWindow =
                    daysRemaining >= 0
                            && daysRemaining <= 7
                            && reminderRepository.hasSentReminderWithinSevenDayWindow(
                                    policyId,
                                    dueDate
                            );

            if (!alreadySentInsideWindow
                    && (!alreadySent || daysRemaining <= 7)) {
                reminderRepository.upsertScheduledReminder(
                        policyId,
                        dueDate,
                        reminderType
                );
            }

        } catch (ParseException e) {

            e.printStackTrace();
        }
    }

    private void clearTime(
            Calendar calendar
    ) {

        calendar.set(
                Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                Calendar.MINUTE,
                0
        );

        calendar.set(
                Calendar.SECOND,
                0
        );

        calendar.set(
                Calendar.MILLISECOND,
                0
        );
    }
}