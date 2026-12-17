package com.balu.policymate.repositories;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.PolicyMateDatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardRepository {

    private final PolicyMateDatabaseHelper databaseHelper;

    public DashboardRepository(Context context) {

        databaseHelper =
                new PolicyMateDatabaseHelper(context);
    }

    /*
     * ==========================================
     * FOLLOW-UP MODEL
     * ==========================================
     *
     * Small dashboard-only model used to display
     * upcoming premium follow-ups.
     */
    public static class FollowUpItem {

        public long customerId;

        public long policyId;

        public String customerName;

        public String policyNumber;

        public double premiumAmount;

        public String nextDueDate;

        public FollowUpItem(
                long customerId,
                long policyId,
                String customerName,
                String policyNumber,
                double premiumAmount,
                String nextDueDate
        ) {

            this.customerId =
                    customerId;

            this.policyId =
                    policyId;

            this.customerName =
                    customerName;

            this.policyNumber =
                    policyNumber;

            this.premiumAmount =
                    premiumAmount;

            this.nextDueDate =
                    nextDueDate;
        }
    }


    /*
     * ==========================================
     * TOTAL CUSTOMERS
     * ==========================================
     */
    public int getTotalCustomers(long agentId) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT COUNT(*) " +
                        "FROM customers " +
                        "WHERE agent_id = ?";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId)
                        }
                );

        int count = 0;

        if (cursor.moveToFirst()) {

            count = cursor.getInt(0);
        }

        cursor.close();

        db.close();

        return count;
    }


    /*
     * ==========================================
     * DUES THIS WEEK
     * ==========================================
     */


    public double getDuesThisWeek(long agentId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Calendar calendar = Calendar.getInstance();
        clearTime(calendar);
        String today = formatDate(calendar);

        Calendar endOfWeek = (Calendar) calendar.clone();
        int dayOfWeek = endOfWeek.get(Calendar.DAY_OF_WEEK);
        int daysUntilSaturday = Calendar.SATURDAY - dayOfWeek;

        if (daysUntilSaturday < 0) {
            daysUntilSaturday += 7;
        }

        endOfWeek.add(Calendar.DAY_OF_YEAR, daysUntilSaturday);
        String weekEnd = formatDate(endOfWeek);

        String query =
                "SELECT COALESCE(SUM(" +
                        "CASE WHEN i.id IS NULL THEN p.premium_amount " +
                        "ELSE MAX(0, i.amount_due - i.amount_paid) END), 0) " +
                        "FROM policies p " +
                        "INNER JOIN customers c ON c.id = p.customer_id " +
                        "LEFT JOIN premium_installments i " +
                        "ON i.policy_id = p.id AND i.due_date = p.next_due_date " +
                        "WHERE c.agent_id = ? " +
                        "AND date(p.next_due_date) >= date(?) " +
                        "AND date(p.next_due_date) <= date(?) " +
                        "AND p.status NOT IN ('Inactive', 'Matured')";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(agentId),
                        today,
                        weekEnd
                }
        )) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0.0;
        } finally {
            db.close();
        }
    }




    /*
     * ==========================================
     * OVERDUE AMOUNT
     * ==========================================
     */


    public double getOverdueAmount(long agentId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Calendar calendar = Calendar.getInstance();
        clearTime(calendar);
        String today = formatDate(calendar);

        String query =
                "SELECT COALESCE(SUM(" +
                        "CASE WHEN i.id IS NULL THEN p.premium_amount " +
                        "ELSE MAX(0, i.amount_due - i.amount_paid) END), 0) " +
                        "FROM policies p " +
                        "INNER JOIN customers c ON c.id = p.customer_id " +
                        "LEFT JOIN premium_installments i " +
                        "ON i.policy_id = p.id AND i.due_date = p.next_due_date " +
                        "WHERE c.agent_id = ? " +
                        "AND date(p.next_due_date) < date(?) " +
                        "AND p.status NOT IN ('Inactive', 'Matured')";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(agentId),
                        today
                }
        )) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0.0;
        } finally {
            db.close();
        }
    }




    /*
     * ==========================================
     * COLLECTED THIS MONTH
     * ==========================================
     */
    public double getCollectedThisMonth(long agentId) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Calendar calendar =
                Calendar.getInstance();

        int year =
                calendar.get(
                        Calendar.YEAR
                );

        int month =
                calendar.get(
                        Calendar.MONTH
                ) + 1;

        String monthPrefix =
                String.format(
                        Locale.getDefault(),
                        "%04d-%02d",
                        year,
                        month
                );

        String query =
                "SELECT COALESCE(SUM(payments.amount), 0) " +
                        "FROM payments " +
                        "INNER JOIN policies " +
                        "ON payments.policy_id = policies.id " +
                        "INNER JOIN customers " +
                        "ON policies.customer_id = customers.id " +
                        "WHERE customers.agent_id = ? " +
                        "AND payments.payment_date LIKE ?";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId),
                                monthPrefix + "%"
                        }
                );

        double total = 0;

        if (cursor.moveToFirst()) {

            total = cursor.getDouble(0);
        }

        cursor.close();

        db.close();

        return total;
    }


    /*
     * ==========================================
     * ACTIVE POLICIES
     * ==========================================
     */
    public int getActivePolicies(long agentId) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        String query =
                "SELECT COUNT(*) " +
                        "FROM policies p " +
                        "INNER JOIN customers c " +
                        "ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ? " +
                        "AND p.status = 'Active'";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId)
                        }
                );

        int count = 0;

        if (cursor.moveToFirst()) {

            count = cursor.getInt(0);
        }

        cursor.close();

        db.close();

        return count;
    }


    /*
     * ==========================================
     * UPCOMING RENEWALS
     * ==========================================
     */
    public int getUpcomingRenewals(long agentId) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Calendar todayCalendar =
                Calendar.getInstance();

        clearTime(todayCalendar);

        String today =
                formatDate(todayCalendar);

        Calendar thirtyDaysLater =
                (Calendar) todayCalendar.clone();

        thirtyDaysLater.add(
                Calendar.DAY_OF_YEAR,
                30
        );

        String futureDate =
                formatDate(thirtyDaysLater);

        String query =
                "SELECT COUNT(*) " +
                        "FROM policies p " +
                        "INNER JOIN customers c " +
                        "ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ? " +
                        "AND p.next_due_date >= ? " +
                        "AND p.next_due_date <= ? " +
                        "AND p.status != 'Inactive' " +
                        "AND p.status != 'Matured'";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId),
                                today,
                                futureDate
                        }
                );

        int count = 0;

        if (cursor.moveToFirst()) {

            count = cursor.getInt(0);
        }

        cursor.close();

        db.close();

        return count;
    }


    /*
     * ==========================================
     * DASHBOARD FOLLOW-UPS
     * ==========================================
     *
     * Returns the nearest upcoming premium
     * follow-ups for the current agent.
     *
     * This query is intentionally agent-scoped.
     */

    public List<FollowUpItem> getUpcomingFollowUps(
            long agentId,
            int limit
    ) {

        List<FollowUpItem> result = new ArrayList<>();

        if (limit <= 0) {
            return result;
        }

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Calendar todayCalendar = Calendar.getInstance();
        clearTime(todayCalendar);
        String today = formatDate(todayCalendar);

        Calendar futureCalendar = (Calendar) todayCalendar.clone();
        futureCalendar.add(Calendar.DAY_OF_YEAR, 7);
        String futureDate = formatDate(futureCalendar);

        String query =
                "SELECT c.id, p.id, c.name, p.policy_number, " +
                        "CASE WHEN i.id IS NULL THEN p.premium_amount " +
                        "ELSE MAX(0, i.amount_due - i.amount_paid) END AS due_amount, " +
                        "p.next_due_date " +
                        "FROM policies p " +
                        "INNER JOIN customers c ON c.id = p.customer_id " +
                        "LEFT JOIN premium_installments i " +
                        "ON i.policy_id = p.id AND i.due_date = p.next_due_date " +
                        "WHERE c.agent_id = ? " +
                        "AND date(p.next_due_date) >= date(?) " +
                        "AND date(p.next_due_date) <= date(?) " +
                        "AND p.status NOT IN ('Inactive', 'Matured') " +
                        "ORDER BY date(p.next_due_date) ASC " +
                        "LIMIT ?";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(agentId),
                        today,
                        futureDate,
                        String.valueOf(limit)
                }
        )) {

            while (cursor.moveToNext()) {
                result.add(new FollowUpItem(
                        cursor.getLong(0),
                        cursor.getLong(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getString(5)
                ));
            }

        } finally {
            db.close();
        }

        return result;
    }



    /*
     * ==========================================
     * TOTAL PENDING AMOUNT
     * ==========================================
     */

    public double getTotalPendingAmount(long agentId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        String query =
                "SELECT COALESCE(SUM(i.amount_due - i.amount_paid), 0) " +
                        "FROM premium_installments i " +
                        "INNER JOIN policies p ON i.policy_id = p.id " +
                        "INNER JOIN customers c ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ? " +
                        "AND date(i.due_date) <= date('now', 'localtime') " +
                        "AND i.status != 'PAID' " +
                        "AND p.status NOT IN ('Inactive', 'Matured')";

        double total = 0;

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{String.valueOf(agentId)}
        )) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } finally {
            db.close();
        }

        return total;
    }



    /*
     * ==========================================
     * TOTAL COLLECTED AMOUNT
     * ==========================================
     */
    public double getTotalCollectedAmount(
            long agentId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        double collectedAmount = 0;

        String query =
                "SELECT COALESCE(SUM(pay.amount), 0) " +
                        "FROM payments pay " +
                        "INNER JOIN policies p " +
                        "ON pay.policy_id = p.id " +
                        "INNER JOIN customers c " +
                        "ON p.customer_id = c.id " +
                        "WHERE c.agent_id = ?";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{
                                String.valueOf(agentId)
                        }
                );

        if (cursor.moveToFirst()) {

            collectedAmount =
                    cursor.getDouble(0);
        }

        cursor.close();

        db.close();

        return collectedAmount;
    }


    /*
     * ==========================================
     * MONTHLY COLLECTION TREND
     * ==========================================
     */
    public double[] getMonthlyCollectionTrend(
            long agentId
    ) {

        double[] monthlyCollections =
                new double[6];

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Calendar calendar =
                Calendar.getInstance();

        SimpleDateFormat monthFormat =
                new SimpleDateFormat(
                        "yyyy-MM",
                        Locale.getDefault()
                );

        for (int i = 5; i >= 0; i--) {

            Calendar targetMonth =
                    (Calendar) calendar.clone();

            targetMonth.add(
                    Calendar.MONTH,
                    -i
            );

            String month =
                    monthFormat.format(
                            targetMonth.getTime()
                    );

            String query =
                    "SELECT COALESCE(SUM(pay.amount), 0) " +
                            "FROM payments pay " +
                            "INNER JOIN policies p " +
                            "ON pay.policy_id = p.id " +
                            "INNER JOIN customers c " +
                            "ON p.customer_id = c.id " +
                            "WHERE c.agent_id = ? " +
                            "AND pay.payment_date LIKE ?";

            Cursor cursor =
                    db.rawQuery(
                            query,
                            new String[]{
                                    String.valueOf(agentId),
                                    month + "%"
                            }
                    );

            if (cursor.moveToFirst()) {

                monthlyCollections[
                        5 - i
                        ] = cursor.getDouble(0);
            }

            cursor.close();
        }

        db.close();

        return monthlyCollections;
    }


    /*
     * ==========================================
     * DATE HELPERS
     * ==========================================
     */

    private String formatDate(
            Calendar calendar
    ) {

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        return formatter.format(
                calendar.getTime()
        );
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