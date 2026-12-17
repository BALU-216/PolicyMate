package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.models.Policy;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PolicyRepository {

    private final PolicyMateDatabaseHelper databaseHelper;

    private final SyncQueueRepository syncQueueRepository;

    public PolicyRepository(Context context) {

        databaseHelper =
                new PolicyMateDatabaseHelper(context);

        syncQueueRepository =
                new SyncQueueRepository(context);
    }

    // ==========================================
    // INSERT POLICY
    // ==========================================

    public long insertPolicy(Policy policy) {
        if (policy == null || policy.getCustomerId() <= 0
                || policy.getPolicyNumber() == null
                || policy.getPolicyNumber().trim().isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        long id = -1;
        boolean committed = false;

        try {
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put(DatabaseContract.PolicyTable.COLUMN_CUSTOMER_ID, policy.getCustomerId());
            values.put(DatabaseContract.PolicyTable.COLUMN_POLICY_NUMBER, policy.getPolicyNumber());
            values.put(DatabaseContract.PolicyTable.COLUMN_POLICY_TYPE, policy.getPolicyType());
            values.put(DatabaseContract.PolicyTable.COLUMN_INSURER, policy.getInsurer());
            values.put(DatabaseContract.PolicyTable.COLUMN_INSURER_CODE, policy.getInsurerCode());
            values.put(DatabaseContract.PolicyTable.COLUMN_VEHICLE_TYPE, policy.getVehicleType());
            values.put(DatabaseContract.PolicyTable.COLUMN_VEHICLE_NUMBER, policy.getVehicleNumber());
            values.put(DatabaseContract.PolicyTable.COLUMN_INSURANCE_SUBTYPE, policy.getInsuranceSubtype());
            values.put(DatabaseContract.PolicyTable.COLUMN_PROPERTY_LOCATION, policy.getPropertyLocation());
            values.put(DatabaseContract.PolicyTable.COLUMN_POLICY_NOTES, policy.getNotes());
            values.put(DatabaseContract.PolicyTable.COLUMN_PREMIUM_AMOUNT, policy.getPremiumAmount());
            values.put(DatabaseContract.PolicyTable.COLUMN_PREMIUM_FREQUENCY, policy.getPremiumFrequency());
            values.put(DatabaseContract.PolicyTable.COLUMN_START_DATE, policy.getStartDate());
            values.put(DatabaseContract.PolicyTable.COLUMN_NEXT_DUE_DATE, policy.getNextDueDate());
            values.put(DatabaseContract.PolicyTable.COLUMN_POLICY_TERM, policy.getPolicyTerm());
            values.put(DatabaseContract.PolicyTable.COLUMN_STATUS, policy.getStatus());
            values.put(DatabaseContract.PolicyTable.COLUMN_NOMINEE, policy.getNominee());

            String currentTime = getCurrentTimestamp();
            values.put(DatabaseContract.PolicyTable.COLUMN_CREATED_AT, currentTime);
            values.put(DatabaseContract.PolicyTable.COLUMN_UPDATED_AT, currentTime);

            id = db.insert(DatabaseContract.PolicyTable.TABLE_NAME, null, values);
            if (id == -1) {
                throw new IllegalStateException("Policy insert failed");
            }

            // Create the first premium installment in the same transaction.
            String dueDate = policy.getNextDueDate();
            double premium = policy.getPremiumAmount();
            if (dueDate != null && !dueDate.trim().isEmpty() && premium > 0) {
                ContentValues installment = new ContentValues();
                installment.put("policy_id", id);
                installment.put("due_date", dueDate);
                installment.put("amount_due", premium);
                installment.put("amount_paid", 0.0);
                installment.put("status", "PENDING");
                installment.put("created_at", currentTime);

                long installmentId = db.insertWithOnConflict(
                        "premium_installments", null, installment,
                        SQLiteDatabase.CONFLICT_IGNORE
                );
                if (installmentId == -1) {
                    throw new IllegalStateException("Initial installment creation failed");
                }
            }

            db.setTransactionSuccessful();
            committed = true;

        } catch (Exception e) {
            e.printStackTrace();
            id = -1;
        } finally {
            db.endTransaction();
            db.close();
        }

        if (!committed) {
            return -1;
        }

        syncQueueRepository.addToQueue("POLICY", id, "INSERT");
        return id;
    }

    // ==========================================
    // GET POLICIES BY CUSTOMER
    // ==========================================

    public List<Policy> getPoliciesByCustomer(
            long customerId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        List<Policy> policies =
                new ArrayList<>();

        Cursor cursor =
                db.query(
                        DatabaseContract.PolicyTable.TABLE_NAME,
                        null,
                        DatabaseContract.PolicyTable.COLUMN_CUSTOMER_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(customerId)
                        },
                        null,
                        null,
                        DatabaseContract.PolicyTable.COLUMN_NEXT_DUE_DATE
                                + " ASC"
                );

        while (cursor.moveToNext()) {

            Policy policy =
                    createPolicyFromCursor(
                            cursor
                    );

            policies.add(policy);
        }

        cursor.close();
        db.close();

        return policies;
    }

    // ==========================================
    // GET POLICY BY ID
    // ==========================================

    public Policy getPolicyById(
            long policyId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Cursor cursor =
                db.query(
                        DatabaseContract.PolicyTable.TABLE_NAME,
                        null,
                        DatabaseContract.PolicyTable.COLUMN_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(policyId)
                        },
                        null,
                        null,
                        null
                );

        Policy policy = null;

        if (cursor.moveToFirst()) {

            policy =
                    createPolicyFromCursor(
                            cursor
                    );
        }

        cursor.close();
        db.close();

        return policy;
    }

    // ==========================================
    // CREATE POLICY FROM CURSOR
    // ==========================================

    private Policy createPolicyFromCursor(
            Cursor cursor
    ) {

        Policy policy = new Policy(
                cursor.getLong(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_CUSTOMER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_POLICY_NUMBER)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_POLICY_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_INSURER)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_PREMIUM_AMOUNT)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_PREMIUM_FREQUENCY)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_START_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_NEXT_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_POLICY_TERM)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_NOMINEE)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_CREATED_AT)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_UPDATED_AT))
        );

        policy.setInsurerCode(cursor.getString(
                cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_INSURER_CODE)));

        policy.setVehicleType(cursor.getString(
                cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_VEHICLE_TYPE)));

        policy.setVehicleNumber(cursor.getString(
                cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_VEHICLE_NUMBER)));

        policy.setInsuranceSubtype(cursor.getString(
                cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_INSURANCE_SUBTYPE)));

        policy.setPropertyLocation(cursor.getString(
                cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_PROPERTY_LOCATION)));

        policy.setNotes(cursor.getString(
                cursor.getColumnIndexOrThrow(
                        DatabaseContract.PolicyTable.COLUMN_POLICY_NOTES)));

        return policy;
    }

    // ==========================================
    // UPDATE POLICY
    // ==========================================

    public int updatePolicy(
            Policy policy
    ) {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseContract.PolicyTable.COLUMN_POLICY_NUMBER,
                policy.getPolicyNumber()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_POLICY_TYPE,
                policy.getPolicyType()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_INSURER,
                policy.getInsurer()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_PREMIUM_AMOUNT,
                policy.getPremiumAmount()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_PREMIUM_FREQUENCY,
                policy.getPremiumFrequency()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_START_DATE,
                policy.getStartDate()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_NEXT_DUE_DATE,
                policy.getNextDueDate()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_POLICY_TERM,
                policy.getPolicyTerm()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_STATUS,
                policy.getStatus()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_NOMINEE,
                policy.getNominee()
        );

        values.put(
                DatabaseContract.PolicyTable.COLUMN_UPDATED_AT,
                getCurrentTimestamp()
        );

        int rowsUpdated =
                db.update(
                        DatabaseContract.PolicyTable.TABLE_NAME,
                        values,
                        DatabaseContract.PolicyTable.COLUMN_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(
                                        policy.getId()
                                )
                        }
                );

        db.close();

        if (rowsUpdated > 0) {

            addUpdateToSyncQueue(
                    policy.getId()
            );
        }

        return rowsUpdated;
    }

    // ==========================================
    // DELETE POLICY
    // ==========================================

    public int deletePolicy(
            long policyId
    ) {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        int rowsDeleted =
                db.delete(
                        DatabaseContract.PolicyTable.TABLE_NAME,
                        DatabaseContract.PolicyTable.COLUMN_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(policyId)
                        }
                );

        db.close();

        if (rowsDeleted > 0) {

            syncQueueRepository.addToQueue(
                    "POLICY",
                    policyId,
                    "DELETE"
            );
        }

        return rowsDeleted;
    }

    // ==========================================
    // SYNC QUEUE HELPER
    // ==========================================

    private void addUpdateToSyncQueue(
            long policyId
    ) {

        if (!syncQueueRepository
                .pendingOperationExists(
                        "POLICY",
                        policyId,
                        "UPDATE"
                )) {

            syncQueueRepository.addToQueue(
                    "POLICY",
                    policyId,
                    "UPDATE"
            );
        }
    }

    // ==========================================
    // TIMESTAMP
    // ==========================================

    private String getCurrentTimestamp() {

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()
                );

        return formatter.format(
                new Date()
        );
    }
}