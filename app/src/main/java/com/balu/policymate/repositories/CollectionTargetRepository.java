
package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.PolicyMateDatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CollectionTargetRepository {

    private final PolicyMateDatabaseHelper databaseHelper;

    public CollectionTargetRepository(Context context) {
        databaseHelper = new PolicyMateDatabaseHelper(context);
    }

    private String getCurrentMonth() {
        return new SimpleDateFormat(
                "yyyy-MM",
                Locale.US
        ).format(new Date());
    }

    private String getCurrentTimestamp() {
        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.US
        ).format(new Date());
    }

    private boolean isValidMonth(String month) {
        if (month == null ||
                !month.matches("\\d{4}-\\d{2}")) {
            return false;
        }

        try {
            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM", Locale.US);

            format.setLenient(false);

            Date parsed = format.parse(month);

            return parsed != null &&
                    month.equals(format.format(parsed));

        } catch (Exception e) {
            return false;
        }
    }

    /*
     * Save or update the target for one agent and month.
     * A target of zero is allowed to disable the target.
     */
    public boolean setMonthlyTarget(
            long agentId,
            String targetMonth,
            double targetAmount
    ) {

        if (agentId <= 0 ||
                !isValidMonth(targetMonth) ||
                !Double.isFinite(targetAmount) ||
                targetAmount < 0) {
            return false;
        }

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        boolean success = false;

        try {
            db.beginTransaction();

            String query =
                    "SELECT id FROM collection_targets " +
                            "WHERE agent_id = ? AND target_month = ? " +
                            "ORDER BY id DESC LIMIT 1";

            long existingId = -1;

            try (Cursor cursor = db.rawQuery(
                    query,
                    new String[]{
                            String.valueOf(agentId),
                            targetMonth
                    }
            )) {
                if (cursor.moveToFirst()) {
                    existingId = cursor.getLong(0);
                }
            }

            ContentValues values = new ContentValues();
            values.put("agent_id", agentId);
            values.put("target_month", targetMonth);
            values.put("target_amount", targetAmount);
            values.put("updated_at", getCurrentTimestamp());

            if (existingId > 0) {

                db.update(
                        "collection_targets",
                        values,
                        "id = ?",
                        new String[]{String.valueOf(existingId)}
                );

            } else {

                values.put("created_at", getCurrentTimestamp());

                long insertedId = db.insert(
                        "collection_targets",
                        null,
                        values
                );

                if (insertedId == -1) {
                    throw new IllegalStateException(
                            "Could not save collection target"
                    );
                }
            }

            db.setTransactionSuccessful();
            success = true;

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            db.endTransaction();
            db.close();
        }

        return success;
    }

    /*
     * Returns zero when no target has been configured.
     */
    public double getMonthlyTarget(
            long agentId,
            String targetMonth
    ) {

        if (agentId <= 0 || !isValidMonth(targetMonth)) {
            return 0.0;
        }

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT target_amount " +
                        "FROM collection_targets " +
                        "WHERE agent_id = ? AND target_month = ? " +
                        "ORDER BY id DESC LIMIT 1";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(agentId),
                        targetMonth
                }
        )) {
            return cursor.moveToFirst()
                    ? cursor.getDouble(0)
                    : 0.0;

        } finally {
            db.close();
        }
    }

    /*
     * Calculates actual payments recorded during the month.
     * Payments are scoped through policy -> customer -> agent.
     */
    public double getCollectedAmount(
            long agentId,
            String targetMonth
    ) {

        if (agentId <= 0 || !isValidMonth(targetMonth)) {
            return 0.0;
        }

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT COALESCE(SUM(pay.amount), 0) " +
                        "FROM payments pay " +
                        "INNER JOIN policies p ON pay.policy_id = p.id " +
                        "INNER JOIN customers c ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ? " +
                        "AND pay.payment_date LIKE ?";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(agentId),
                        targetMonth + "%"
                }
        )) {
            return cursor.moveToFirst()
                    ? cursor.getDouble(0)
                    : 0.0;

        } finally {
            db.close();
        }
    }

    public double getCurrentMonthlyTarget(long agentId) {
        return getMonthlyTarget(agentId, getCurrentMonth());
    }

    public double getCurrentMonthCollection(long agentId) {
        return getCollectedAmount(agentId, getCurrentMonth());
    }

    public double getRemainingTarget(long agentId) {
        double target = getCurrentMonthlyTarget(agentId);
        double collected = getCurrentMonthCollection(agentId);

        return Math.max(0.0, target - collected);
    }

    /*
     * Returns achievement percentage.
     * A zero target has no defined achievement percentage.
     */
    public double getAchievementPercentage(long agentId) {
        double target = getCurrentMonthlyTarget(agentId);

        if (target <= 0) {
            return 0.0;
        }

        double collected = getCurrentMonthCollection(agentId);

        return (collected / target) * 100.0;
    }
}
