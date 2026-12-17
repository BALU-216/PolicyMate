
package com.balu.policymate.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class PolicyMateDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "policymate.db";
    private static final int DATABASE_VERSION = 5;

    public PolicyMateDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // AGENTS TABLE
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.AgentTable.TABLE_NAME + " (" +
                        DatabaseContract.AgentTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.AgentTable.COLUMN_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.AgentTable.COLUMN_EMAIL + " TEXT NOT NULL UNIQUE, " +
                        DatabaseContract.AgentTable.COLUMN_PASSWORD_HASH + " TEXT NOT NULL, " +
                        DatabaseContract.AgentTable.COLUMN_MOBILE + " TEXT, " +
                        DatabaseContract.AgentTable.COLUMN_CREATED_AT + " TEXT, " +
                        DatabaseContract.AgentTable.COLUMN_UPDATED_AT + " TEXT" +
                        ")"
        );

        // CUSTOMERS TABLE
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.CustomerTable.TABLE_NAME + " (" +
                        DatabaseContract.CustomerTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.CustomerTable.COLUMN_AGENT_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.CustomerTable.COLUMN_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.CustomerTable.COLUMN_MOBILE + " TEXT, " +
                        DatabaseContract.CustomerTable.COLUMN_EMAIL + " TEXT, " +
                        DatabaseContract.CustomerTable.COLUMN_ADDRESS + " TEXT, " +
                        DatabaseContract.CustomerTable.COLUMN_NOTES + " TEXT, " +
                        DatabaseContract.CustomerTable.COLUMN_PAN + " TEXT, " +
                        DatabaseContract.CustomerTable.COLUMN_CREATED_AT + " TEXT, " +
                        DatabaseContract.CustomerTable.COLUMN_UPDATED_AT + " TEXT, " +
                        "FOREIGN KEY (" +
                        DatabaseContract.CustomerTable.COLUMN_AGENT_ID +
                        ") REFERENCES " +
                        DatabaseContract.AgentTable.TABLE_NAME + "(" +
                        DatabaseContract.AgentTable.COLUMN_ID +
                        ") ON DELETE CASCADE" +
                        ")"
        );

        // POLICIES TABLE
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.PolicyTable.TABLE_NAME + " (" +
                        DatabaseContract.PolicyTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.PolicyTable.COLUMN_CUSTOMER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.PolicyTable.COLUMN_POLICY_NUMBER + " TEXT NOT NULL, " +
                        DatabaseContract.PolicyTable.COLUMN_POLICY_TYPE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_INSURER + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_INSURER_CODE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_VEHICLE_TYPE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_VEHICLE_NUMBER + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_INSURANCE_SUBTYPE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_PROPERTY_LOCATION + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_POLICY_NOTES + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_PREMIUM_AMOUNT + " REAL, " +
                        DatabaseContract.PolicyTable.COLUMN_PREMIUM_FREQUENCY + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_START_DATE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_NEXT_DUE_DATE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_POLICY_TERM + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_STATUS + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_NOMINEE + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_CREATED_AT + " TEXT, " +
                        DatabaseContract.PolicyTable.COLUMN_UPDATED_AT + " TEXT, " +
                        "FOREIGN KEY (" +
                        DatabaseContract.PolicyTable.COLUMN_CUSTOMER_ID +
                        ") REFERENCES " +
                        DatabaseContract.CustomerTable.TABLE_NAME + "(" +
                        DatabaseContract.CustomerTable.COLUMN_ID +
                        ") ON DELETE CASCADE" +
                        ")"
        );

        // PAYMENTS TABLE
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.PaymentTable.TABLE_NAME + " (" +
                        DatabaseContract.PaymentTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.PaymentTable.COLUMN_POLICY_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.PaymentTable.COLUMN_INSTALLMENT_ID
                        + " INTEGER, " +
                        DatabaseContract.PaymentTable.COLUMN_AMOUNT + " REAL, " +
                        DatabaseContract.PaymentTable.COLUMN_PAYMENT_DATE + " TEXT, " +
                        DatabaseContract.PaymentTable.COLUMN_PAYMENT_MODE + " TEXT, " +
                        DatabaseContract.PaymentTable.COLUMN_NOTES + " TEXT, " +
                        DatabaseContract.PaymentTable.COLUMN_CREATED_AT + " TEXT, " +
                        "FOREIGN KEY (" +
                        DatabaseContract.PaymentTable.COLUMN_POLICY_ID +
                        ") REFERENCES " +
                        DatabaseContract.PolicyTable.TABLE_NAME + "(" +
                        DatabaseContract.PolicyTable.COLUMN_ID +
                        ") ON DELETE CASCADE" +
                        ")"
        );
        // PREMIUM INSTALLMENTS TABLE
        db.execSQL(
                "CREATE TABLE premium_installments (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "policy_id INTEGER NOT NULL, " +
                        "due_date TEXT NOT NULL, " +
                        "amount_due REAL NOT NULL CHECK(amount_due >= 0), " +
                        "amount_paid REAL NOT NULL DEFAULT 0 " +
                        "CHECK(amount_paid >= 0), " +
                        "status TEXT NOT NULL DEFAULT 'PENDING', " +
                        "created_at TEXT, " +
                        "UNIQUE(policy_id, due_date), " +
                        "FOREIGN KEY(policy_id) REFERENCES policies(id) " +
                        "ON DELETE CASCADE" +
                        ")"
        );

// MONTHLY COLLECTION TARGETS TABLE
        db.execSQL(
                "CREATE TABLE collection_targets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "agent_id INTEGER NOT NULL, " +
                        "target_month TEXT NOT NULL, " +
                        "target_amount REAL NOT NULL " +
                        "CHECK(target_amount >= 0), " +
                        "created_at TEXT, " +
                        "updated_at TEXT, " +
                        "UNIQUE(agent_id, target_month), " +
                        "FOREIGN KEY(agent_id) REFERENCES agents(id) " +
                        "ON DELETE CASCADE" +
                        ")"
        );

        // REMINDERS TABLE
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.ReminderTable.TABLE_NAME + " (" +
                        DatabaseContract.ReminderTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.ReminderTable.COLUMN_POLICY_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.ReminderTable.COLUMN_REMINDER_DATE + " TEXT, " +
                        DatabaseContract.ReminderTable.COLUMN_REMINDER_TYPE + " TEXT, " +
                        DatabaseContract.ReminderTable.COLUMN_CHANNEL + " TEXT, " +
                        DatabaseContract.ReminderTable.COLUMN_STATUS + " TEXT, " +
                        DatabaseContract.ReminderTable.COLUMN_CREATED_AT + " TEXT, " +
                        "FOREIGN KEY (" +
                        DatabaseContract.ReminderTable.COLUMN_POLICY_ID +
                        ") REFERENCES " +
                        DatabaseContract.PolicyTable.TABLE_NAME + "(" +
                        DatabaseContract.PolicyTable.COLUMN_ID +
                        ") ON DELETE CASCADE" +
                        ")"
        );

        // SYNC QUEUE TABLE
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.SyncQueueTable.TABLE_NAME + " (" +
                        DatabaseContract.SyncQueueTable.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.SyncQueueTable.COLUMN_ENTITY_TYPE + " TEXT NOT NULL, " +
                        DatabaseContract.SyncQueueTable.COLUMN_ENTITY_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.SyncQueueTable.COLUMN_OPERATION + " TEXT NOT NULL, " +
                        DatabaseContract.SyncQueueTable.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'PENDING', " +
                        DatabaseContract.SyncQueueTable.COLUMN_CREATED_AT + " TEXT, " +
                        DatabaseContract.SyncQueueTable.COLUMN_UPDATED_AT + " TEXT" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // Version 2 -> 3: Add optional PAN to customers.
        if (oldVersion < 3) {
            db.execSQL(
                    "ALTER TABLE customers ADD COLUMN pan_number TEXT"
            );
        }

        // Version 3 -> 4: Add optional policy details.
        if (oldVersion < 4) {
            db.execSQL(
                    "ALTER TABLE policies ADD COLUMN insurer_code TEXT"
            );
            db.execSQL(
                    "ALTER TABLE policies ADD COLUMN vehicle_type TEXT"
            );
            db.execSQL(
                    "ALTER TABLE policies ADD COLUMN vehicle_number TEXT"
            );
            db.execSQL(
                    "ALTER TABLE policies ADD COLUMN insurance_subtype TEXT"
            );
            db.execSQL(
                    "ALTER TABLE policies ADD COLUMN property_location TEXT"
            );
            db.execSQL(
                    "ALTER TABLE policies ADD COLUMN policy_notes TEXT"
            );
        }

        // Version 4 -> 5:
// Add installment tracking and monthly collection targets.
        if (oldVersion < 5) {

            // Link future payments to the installment they pay.
            db.execSQL(
                    "ALTER TABLE payments " +
                            "ADD COLUMN installment_id INTEGER"
            );

            // Create installment table.
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS premium_installments (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "policy_id INTEGER NOT NULL, " +
                            "due_date TEXT NOT NULL, " +
                            "amount_due REAL NOT NULL CHECK(amount_due >= 0), " +
                            "amount_paid REAL NOT NULL DEFAULT 0 " +
                            "CHECK(amount_paid >= 0), " +
                            "status TEXT NOT NULL DEFAULT 'PENDING', " +
                            "created_at TEXT, " +
                            "UNIQUE(policy_id, due_date), " +
                            "FOREIGN KEY(policy_id) REFERENCES policies(id) " +
                            "ON DELETE CASCADE" +
                            ")"
            );

            // Create optional monthly agent targets.
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS collection_targets (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "agent_id INTEGER NOT NULL, " +
                            "target_month TEXT NOT NULL, " +
                            "target_amount REAL NOT NULL " +
                            "CHECK(target_amount >= 0), " +
                            "created_at TEXT, " +
                            "updated_at TEXT, " +
                            "UNIQUE(agent_id, target_month), " +
                            "FOREIGN KEY(agent_id) REFERENCES agents(id) " +
                            "ON DELETE CASCADE" +
                            ")"
            );

            /*
             * Create the current pending installment for existing policies.
             * Historical payments remain unallocated because we cannot
             * safely determine which premium period they paid.
             */
            db.execSQL(
                    "INSERT OR IGNORE INTO premium_installments " +
                            "(policy_id, due_date, amount_due, amount_paid, " +
                            "status, created_at) " +
                            "SELECT id, next_due_date, premium_amount, 0, " +
                            "'PENDING', datetime('now') " +
                            "FROM policies " +
                            "WHERE next_due_date IS NOT NULL " +
                            "AND TRIM(next_due_date) <> '' " +
                            "AND premium_amount IS NOT NULL " +
                            "AND premium_amount > 0 " +
                            "AND COALESCE(status, '') NOT IN ('Inactive', 'Matured')"
            );
        }
    }
}
