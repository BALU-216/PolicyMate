
package com.balu.policymate.repositories;

import com.balu.policymate.models.PremiumInstallment;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.models.Payment;
import com.balu.policymate.models.Policy;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PremiumInstallmentRepository {

    private final PolicyMateDatabaseHelper dbHelper;
    private final SyncQueueRepository syncQueueRepository;

    public PremiumInstallmentRepository(Context context) {
        dbHelper = new PolicyMateDatabaseHelper(context);
        syncQueueRepository = new SyncQueueRepository(context);
    }

    public static class PaymentResult {
        public boolean success;
        public boolean installmentCompleted;
        public long paymentId = -1;
        public double outstandingAmount;
        public String message;

        private PaymentResult(
                boolean success,
                boolean installmentCompleted,
                long paymentId,
                double outstandingAmount,
                String message
        ) {
            this.success = success;
            this.installmentCompleted = installmentCompleted;
            this.paymentId = paymentId;
            this.outstandingAmount = outstandingAmount;
            this.message = message;
        }
    }

    public PremiumInstallment getOrCreateCurrentInstallment(
            Policy policy
    ) {
        if (policy == null
                || policy.getId() <= 0
                || policy.getNextDueDate() == null
                || policy.getNextDueDate().trim().isEmpty()
                || policy.getPremiumAmount() <= 0) {
            return null;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        PremiumInstallment installment = null;

        db.beginTransaction();

        try {
            String query =
                    "SELECT id, policy_id, due_date, amount_due, " +
                            "amount_paid, status, created_at " +
                            "FROM premium_installments " +
                            "WHERE policy_id = ? AND due_date = ? LIMIT 1";

            Cursor cursor = db.rawQuery(
                    query,
                    new String[]{
                            String.valueOf(policy.getId()),
                            policy.getNextDueDate()
                    }
            );

            if (cursor.moveToFirst()) {
                installment = readInstallment(cursor);
            }
            cursor.close();

            if (installment == null) {
                ContentValues values = new ContentValues();
                values.put("policy_id", policy.getId());
                values.put("due_date", policy.getNextDueDate());
                values.put("amount_due", policy.getPremiumAmount());
                values.put("amount_paid", 0.0);
                values.put("status", "PENDING");
                values.put("created_at", timestamp());

                long id = db.insertWithOnConflict(
                        "premium_installments",
                        null,
                        values,
                        SQLiteDatabase.CONFLICT_IGNORE
                );

                // Handle a row created by another operation.
                if (id == -1) {
                    Cursor retry = db.rawQuery(
                            query,
                            new String[]{
                                    String.valueOf(policy.getId()),
                                    policy.getNextDueDate()
                            }
                    );

                    if (retry.moveToFirst()) {
                        installment = readInstallment(retry);
                    }
                    retry.close();
                } else {
                    installment = new PremiumInstallment();
                    installment.setId(id);
                    installment.setPolicyId(policy.getId());
                    installment.setDueDate(policy.getNextDueDate());
                    installment.setAmountDue(policy.getPremiumAmount());
                    installment.setAmountPaid(0.0);
                    installment.setStatus("PENDING");
                }
            }

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
            db.close();
        }

        return installment;
    }

    /*
     * Records a payment against the current installment.
     * Returns failure without inserting a payment if the amount
     * exceeds the remaining balance.
     */
    public PaymentResult recordPayment(
            Policy policy,
            Payment payment
    ) {
        if (policy == null || payment == null) {
            return result(false, false, -1, 0,
                    "Policy or payment is missing");
        }

        if (policy.getId() <= 0
                || payment.getAmount() <= 0
                || payment.getPaymentDate() == null
                || payment.getPaymentDate().trim().isEmpty()
                || payment.getPaymentMode() == null
                || payment.getPaymentMode().trim().isEmpty()) {
            return result(false, false, -1, 0,
                    "Please enter valid payment details");
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        long paymentId = -1;
        boolean completed = false;
        boolean transactionCommitted = false;
        double outstanding = 0;
        String errorMessage = null;

        db.beginTransaction();

        try {
            Cursor policyCursor = db.rawQuery(
                    "SELECT next_due_date, premium_amount, " +
                            "premium_frequency, status " +
                            "FROM policies WHERE id = ? LIMIT 1",
                    new String[]{String.valueOf(policy.getId())}
            );

            if (!policyCursor.moveToFirst()) {
                policyCursor.close();
                return result(false, false, -1, 0,
                        "Policy was not found");
            }

            String dueDate = policyCursor.getString(0);
            double premiumAmount = policyCursor.getDouble(1);
            String frequency = policyCursor.getString(2);
            String policyStatus = policyCursor.getString(3);
            policyCursor.close();

            if (dueDate == null || dueDate.trim().isEmpty()
                    || premiumAmount <= 0
                    || "Inactive".equalsIgnoreCase(policyStatus)
                    || "Matured".equalsIgnoreCase(policyStatus)) {
                return result(false, false, -1, 0,
                        "This policy has no payable premium");
            }

            PremiumInstallment installment =
                    getOrCreateInsideTransaction(
                            db,
                            policy.getId(),
                            dueDate,
                            premiumAmount
                    );

            if (installment == null
                    || installment.isPaid()) {
                return result(false, false, -1, 0,
                        "No pending installment was found");
            }

            outstanding = installment.getOutstandingAmount();
            double amount = roundMoney(payment.getAmount());

            if (amount > outstanding + 0.001) {
                return result(false, false, -1, outstanding,
                        "Payment exceeds the outstanding balance of ₹"
                                + String.format(Locale.US, "%.2f", outstanding));
            }

            double newPaidAmount = roundMoney(
                    installment.getAmountPaid() + amount
            );

            completed = newPaidAmount >=
                    installment.getAmountDue() - 0.001;

            String nextDueDate = null;

            if (completed) {
                nextDueDate = calculateNextDueDate(dueDate, frequency);

                if (nextDueDate == null) {
                    return result(false, false, -1, outstanding,
                            "Unsupported premium frequency or invalid due date");
                }
            }

            ContentValues paymentValues = new ContentValues();
            paymentValues.put("policy_id", policy.getId());
            paymentValues.put("installment_id", installment.getId());
            paymentValues.put("amount", amount);
            paymentValues.put("payment_date", payment.getPaymentDate());
            paymentValues.put("payment_mode", payment.getPaymentMode());
            paymentValues.put("notes", payment.getNotes());
            paymentValues.put("created_at", timestamp());

            paymentId = db.insert("payments", null, paymentValues);

            if (paymentId == -1) {
                return result(false, false, -1, outstanding,
                        "Could not save payment");
            }

            ContentValues installmentValues = new ContentValues();
            installmentValues.put("amount_paid", newPaidAmount);
            installmentValues.put(
                    "status",
                    completed ? "PAID" : "PARTIALLY_PAID"
            );

            int updated = db.update(
                    "premium_installments",
                    installmentValues,
                    "id = ? AND status != 'PAID'",
                    new String[]{String.valueOf(installment.getId())}
            );

            if (updated != 1) {
                return result(false, false, -1, outstanding,
                        "Installment changed; please retry");
            }

            if (completed) {
                ContentValues policyValues = new ContentValues();
                policyValues.put("next_due_date", nextDueDate);
                policyValues.put("status", "Active");
                policyValues.put("updated_at", timestamp());

                int policyUpdated = db.update(
                        "policies",
                        policyValues,
                        "id = ?",
                        new String[]{String.valueOf(policy.getId())}
                );

                if (policyUpdated != 1) {
                    return result(false, false, -1, outstanding,
                            "Could not update policy due date");
                }

                ContentValues nextInstallment = new ContentValues();
                nextInstallment.put("policy_id", policy.getId());
                nextInstallment.put("due_date", nextDueDate);
                nextInstallment.put("amount_due", premiumAmount);
                nextInstallment.put("amount_paid", 0.0);
                nextInstallment.put("status", "PENDING");
                nextInstallment.put("created_at", timestamp());

                db.insertWithOnConflict(
                        "premium_installments",
                        null,
                        nextInstallment,
                        SQLiteDatabase.CONFLICT_IGNORE
                );
            }

            outstanding = completed
                    ? 0.0
                    : roundMoney(installment.getAmountDue() - newPaidAmount);

            db.setTransactionSuccessful();
            transactionCommitted = true;

        } catch (Exception e) {
            errorMessage = e.getMessage();

        } finally {
            db.endTransaction();
            db.close();
        }

        if (paymentId > 0 && transactionCommitted) {
            syncQueueRepository.addToQueue(
                    "PAYMENT", paymentId, "INSERT"
            );

            if (completed) {
                syncQueueRepository.addToQueue(
                        "POLICY", policy.getId(), "UPDATE"
                );
            }

            return result(true, completed, paymentId, outstanding,
                    completed
                            ? "Installment fully paid"
                            : "Partial payment recorded");
        }

        return result(false, false, -1, outstanding,
                errorMessage == null
                        ? "Payment could not be recorded"
                        : "Payment failed: " + errorMessage);
    }

    private PremiumInstallment getOrCreateInsideTransaction(
            SQLiteDatabase db,
            long policyId,
            String dueDate,
            double premiumAmount
    ) {
        Cursor cursor = db.rawQuery(
                "SELECT id, policy_id, due_date, amount_due, " +
                        "amount_paid, status, created_at " +
                        "FROM premium_installments " +
                        "WHERE policy_id = ? AND due_date = ? LIMIT 1",
                new String[]{String.valueOf(policyId), dueDate}
        );

        PremiumInstallment installment = null;

        if (cursor.moveToFirst()) {
            installment = readInstallment(cursor);
        }
        cursor.close();

        if (installment != null) {
            return installment;
        }

        ContentValues values = new ContentValues();
        values.put("policy_id", policyId);
        values.put("due_date", dueDate);
        values.put("amount_due", premiumAmount);
        values.put("amount_paid", 0.0);
        values.put("status", "PENDING");
        values.put("created_at", timestamp());

        long id = db.insertWithOnConflict(
                "premium_installments",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        if (id == -1) {
            return null;
        }

        PremiumInstallment created = new PremiumInstallment();
        created.setId(id);
        created.setPolicyId(policyId);
        created.setDueDate(dueDate);
        created.setAmountDue(premiumAmount);
        created.setAmountPaid(0);
        created.setStatus("PENDING");
        return created;
    }

    private PremiumInstallment readInstallment(Cursor cursor) {
        PremiumInstallment item = new PremiumInstallment();
        item.setId(cursor.getLong(0));
        item.setPolicyId(cursor.getLong(1));
        item.setDueDate(cursor.getString(2));
        item.setAmountDue(cursor.getDouble(3));
        item.setAmountPaid(cursor.getDouble(4));
        item.setStatus(cursor.getString(5));
        item.setCreatedAt(cursor.getString(6));
        return item;
    }

    private PaymentResult result(
            boolean success,
            boolean completed,
            long paymentId,
            double outstanding,
            String message
    ) {
        return new PaymentResult(
                success, completed, paymentId, outstanding, message
        );
    }

    private double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private String timestamp() {
        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.US
        ).format(new Date());
    }

    private String calculateNextDueDate(
            String currentDueDate,
            String frequency
    ) {
        if (frequency == null) {
            return null;
        }

        SimpleDateFormat formatter = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US
        );
        formatter.setLenient(false);

        try {
            Date date = formatter.parse(currentDueDate);
            if (date == null) {
                return null;
            }

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            String normalized = frequency.trim().toLowerCase(Locale.US);

            if (normalized.contains("monthly")) {
                calendar.add(Calendar.MONTH, 1);
            } else if (normalized.contains("quarterly")) {
                calendar.add(Calendar.MONTH, 3);
            } else if (normalized.contains("half")) {
                calendar.add(Calendar.MONTH, 6);
            } else if (normalized.contains("yearly")
                    || normalized.contains("annual")) {
                calendar.add(Calendar.YEAR, 1);
            } else {
                return null;
            }

            return formatter.format(calendar.getTime());

        } catch (ParseException e) {
            return null;
        }
    }
}
