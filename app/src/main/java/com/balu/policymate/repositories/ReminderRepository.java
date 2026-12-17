package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.models.Reminder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderRepository {

    private final PolicyMateDatabaseHelper databaseHelper;
    private final SyncQueueRepository syncQueueRepository;

    public ReminderRepository(Context context) {

        databaseHelper =
                new PolicyMateDatabaseHelper(context);

        syncQueueRepository =
                new SyncQueueRepository(context);
    }

    // ==========================================
    // INSERT REMINDER
    // ==========================================

    public long insertReminder(Reminder reminder) {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseContract.ReminderTable.COLUMN_POLICY_ID,
                reminder.getPolicyId()
        );

        values.put(
                DatabaseContract.ReminderTable.COLUMN_REMINDER_DATE,
                reminder.getReminderDate()
        );

        values.put(
                DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE,
                reminder.getReminderType()
        );

        values.put(
                DatabaseContract.ReminderTable.COLUMN_CHANNEL,
                reminder.getChannel()
        );

        values.put(
                DatabaseContract.ReminderTable.COLUMN_STATUS,
                reminder.getStatus()
        );

        values.put(
                DatabaseContract.ReminderTable.COLUMN_CREATED_AT,
                getCurrentTimestamp()
        );

        long id =
                db.insert(
                        DatabaseContract.ReminderTable.TABLE_NAME,
                        null,
                        values
                );

        db.close();

        if (id != -1) {

            syncQueueRepository.addToQueue(
                    "REMINDER",
                    id,
                    "INSERT"
            );
        }

        return id;
    }

    /**
     * Returns today's manual reminder record for a policy, creating it if needed.
     * This gives the Send Reminder screen a valid reminder ID when opened directly
     * from Policy Details (rather than from the Reminders list).
     */
    public long getOrCreateManualReminder(long policyId) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        SQLiteDatabase readDb = databaseHelper.getReadableDatabase();
        Cursor cursor = readDb.query(
                DatabaseContract.ReminderTable.TABLE_NAME,
                new String[]{DatabaseContract.ReminderTable.COLUMN_ID},
                DatabaseContract.ReminderTable.COLUMN_POLICY_ID + " = ? AND "
                        + DatabaseContract.ReminderTable.COLUMN_REMINDER_DATE + " = ? AND "
                        + DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE + " = ?",
                new String[]{String.valueOf(policyId), today, "Manual"},
                null, null, DatabaseContract.ReminderTable.COLUMN_ID + " DESC", "1"
        );
        long existingId = -1;
        if (cursor.moveToFirst()) {
            existingId = cursor.getLong(0);
        }
        cursor.close();
        readDb.close();

        if (existingId != -1) {
            return existingId;
        }

        Reminder reminder = new Reminder(
                policyId, today, "Manual", "Not Sent", "Scheduled"
        );
        return insertReminder(reminder);
    }

    // ==========================================
    // CHECK DUPLICATE REMINDER
    // ==========================================

    public boolean reminderExists(
            long policyId,
            String reminderDate,
            String reminderType
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Cursor cursor =
                db.query(
                        DatabaseContract.ReminderTable.TABLE_NAME,
                        new String[]{
                                DatabaseContract.ReminderTable.COLUMN_ID
                        },
                        DatabaseContract.ReminderTable.COLUMN_POLICY_ID
                                + " = ? AND "
                                + DatabaseContract.ReminderTable.COLUMN_REMINDER_DATE
                                + " = ? AND "
                                + DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE
                                + " = ?",
                        new String[]{
                                String.valueOf(policyId),
                                reminderDate,
                                reminderType
                        },
                        null,
                        null,
                        null
                );

        boolean exists =
                cursor.moveToFirst();

        cursor.close();
        db.close();

        return exists;
    }


    /**
     * Returns whether this policy already has a reminder that the agent
     * initiated/sent for the same due date. Historical sent reminders are
     * preserved; they are never reset to Scheduled by the reminder engine.
     */
    public boolean hasInitiatedOrSentReminder(
            long policyId,
            String reminderDate
    ) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM reminders WHERE policy_id = ? AND reminder_date = ? " +
                        "AND (LOWER(status) = 'initiated' OR LOWER(status) = 'sent') LIMIT 1",
                new String[]{String.valueOf(policyId), reminderDate}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }


    /** True when a reminder was already initiated/sent during the current
     * seven-day countdown window. This prevents reopening the same item again
     * on every screen refresh after the agent has sent it. */
    public boolean hasSentReminderWithinSevenDayWindow(
            long policyId,
            String reminderDate
    ) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM reminders WHERE policy_id = ? AND reminder_date = ? " +
                        "AND (LOWER(status) = 'initiated' OR LOWER(status) = 'sent') " +
                        "AND (reminder_type IN ('7 Days Before','6 Days Before','5 Days Before'," +
                        "'4 Days Before','3 Days Before','2 Days Before','1 Days Before'," +
                        "'Due Today','Overdue')) LIMIT 1",
                new String[]{String.valueOf(policyId), reminderDate}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    /**
     * Keep one active Scheduled reminder for a policy/due date and update its
     * countdown label as days pass. Historical Initiated/Sent records remain
     * untouched. Older duplicate Scheduled rows for the same due date are
     * marked Superseded so they do not create duplicate actionable cards.
     */
    public long upsertScheduledReminder(
            long policyId,
            String reminderDate,
            String reminderType
    ) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        long activeId = -1;
        Cursor cursor = db.rawQuery(
                "SELECT id FROM reminders WHERE policy_id = ? AND reminder_date = ? " +
                        "AND LOWER(status) = 'scheduled' ORDER BY id DESC",
                new String[]{String.valueOf(policyId), reminderDate}
        );

        if (cursor.moveToFirst()) {
            activeId = cursor.getLong(0);
            ContentValues update = new ContentValues();
            update.put(DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE, reminderType);
            db.update(DatabaseContract.ReminderTable.TABLE_NAME, update,
                    DatabaseContract.ReminderTable.COLUMN_ID + " = ?",
                    new String[]{String.valueOf(activeId)});

            while (cursor.moveToNext()) {
                ContentValues supersede = new ContentValues();
                supersede.put(DatabaseContract.ReminderTable.COLUMN_STATUS, "Superseded");
                db.update(DatabaseContract.ReminderTable.TABLE_NAME, supersede,
                        DatabaseContract.ReminderTable.COLUMN_ID + " = ?",
                        new String[]{String.valueOf(cursor.getLong(0))});
            }
        }
        cursor.close();
        db.close();

        if (activeId != -1) {
            return activeId;
        }

        Reminder reminder = new Reminder();
        reminder.setPolicyId(policyId);
        reminder.setReminderDate(reminderDate);
        reminder.setReminderType(reminderType);
        reminder.setChannel("Not Sent");
        reminder.setStatus("Scheduled");
        return insertReminder(reminder);
    }

    // ==========================================
    // GET REMINDERS BY AGENT
    // ==========================================

    public List<Reminder> getRemindersByAgent(
            long agentId
    ) {

        List<Reminder> reminders =
                new ArrayList<>();

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT r.* " +
                        "FROM reminders r " +
                        "INNER JOIN policies p " +
                        "ON r.policy_id = p.id " +
                        "INNER JOIN customers c " +
                        "ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ? " +
                        "ORDER BY r.reminder_date ASC";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId)
                        }
                );

        while (cursor.moveToNext()) {

            Reminder reminder =
                    new Reminder();

            reminder.setId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_ID
                            )
                    )
            );

            reminder.setPolicyId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_POLICY_ID
                            )
                    )
            );

            reminder.setReminderDate(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_REMINDER_DATE
                            )
                    )
            );

            reminder.setReminderType(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE
                            )
                    )
            );

            reminder.setChannel(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_CHANNEL
                            )
                    )
            );

            reminder.setStatus(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_STATUS
                            )
                    )
            );

            reminder.setCreatedAt(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_CREATED_AT
                            )
                    )
            );

            reminders.add(reminder);
        }

        cursor.close();
        db.close();

        return reminders;
    }

    // ==========================================
    // UPDATE REMINDER STATUS
    // ==========================================

    public int updateReminderStatus(
            long reminderId,
            String status,
            String channel
    ) {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseContract.ReminderTable.COLUMN_STATUS,
                status
        );

        values.put(
                DatabaseContract.ReminderTable.COLUMN_CHANNEL,
                channel
        );

        int rowsUpdated =
                db.update(
                        DatabaseContract.ReminderTable.TABLE_NAME,
                        values,
                        DatabaseContract.ReminderTable.COLUMN_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(reminderId)
                        }
                );

        db.close();

        if (rowsUpdated > 0) {

            if (!syncQueueRepository
                    .pendingOperationExists(
                            "REMINDER",
                            reminderId,
                            "UPDATE"
                    )) {

                syncQueueRepository.addToQueue(
                        "REMINDER",
                        reminderId,
                        "UPDATE"
                );
            }
        }

        return rowsUpdated;
    }

    // ==========================================
    // GET REMINDER BY ID
    // ==========================================

    public Reminder getReminderById(
            long reminderId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Cursor cursor =
                db.query(
                        DatabaseContract.ReminderTable.TABLE_NAME,
                        null,
                        DatabaseContract.ReminderTable.COLUMN_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(reminderId)
                        },
                        null,
                        null,
                        null
                );

        Reminder reminder = null;

        if (cursor.moveToFirst()) {

            reminder =
                    new Reminder();

            reminder.setId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_ID
                            )
                    )
            );

            reminder.setPolicyId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_POLICY_ID
                            )
                    )
            );

            reminder.setReminderDate(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_REMINDER_DATE
                            )
                    )
            );

            reminder.setReminderType(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE
                            )
                    )
            );

            reminder.setChannel(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_CHANNEL
                            )
                    )
            );

            reminder.setStatus(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_STATUS
                            )
                    )
            );

            reminder.setCreatedAt(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.ReminderTable.COLUMN_CREATED_AT
                            )
                    )
            );
        }

        cursor.close();
        db.close();

        return reminder;
    }

    // ==========================================
    // TIMESTAMP
    // ==========================================

    private String getCurrentTimestamp() {

        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(
                new Date()
        );
    }
}