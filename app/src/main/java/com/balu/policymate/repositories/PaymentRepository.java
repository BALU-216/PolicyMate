package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.models.Payment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentRepository {

    private final PolicyMateDatabaseHelper dbHelper;
    private final SyncQueueRepository syncQueueRepository;

    public PaymentRepository(Context context) {

        dbHelper =
                new PolicyMateDatabaseHelper(context);

        syncQueueRepository =
                new SyncQueueRepository(context);
    }

    public long insertPayment(Payment payment) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseContract.PaymentTable.COLUMN_POLICY_ID,
                payment.getPolicyId()
        );

        values.put(
                DatabaseContract.PaymentTable.COLUMN_AMOUNT,
                payment.getAmount()
        );

        values.put(
                DatabaseContract.PaymentTable.COLUMN_PAYMENT_DATE,
                payment.getPaymentDate()
        );

        values.put(
                DatabaseContract.PaymentTable.COLUMN_PAYMENT_MODE,
                payment.getPaymentMode()
        );

        values.put(
                DatabaseContract.PaymentTable.COLUMN_NOTES,
                payment.getNotes()
        );

        values.put(
                DatabaseContract.PaymentTable.COLUMN_CREATED_AT,
                getCurrentTimestamp()
        );

        long paymentId =
                db.insert(
                        DatabaseContract.PaymentTable.TABLE_NAME,
                        null,
                        values
                );

        if (paymentId != -1) {

            syncQueueRepository.addToQueue(
                    "PAYMENT",
                    paymentId,
                    "INSERT"
            );
        }

        return paymentId;
    }
    public Payment getPaymentById(long paymentId) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        Cursor cursor =
                db.query(
                        DatabaseContract.PaymentTable.TABLE_NAME,
                        null,
                        DatabaseContract.PaymentTable.COLUMN_ID + " = ?",
                        new String[]{
                                String.valueOf(paymentId)
                        },
                        null,
                        null,
                        null
                );

        Payment payment = null;

        if (cursor.moveToFirst()) {

            payment = new Payment();

            payment.setId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_ID
                            )
                    )
            );

            payment.setPolicyId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_POLICY_ID
                            )
                    )
            );

            payment.setAmount(
                    cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_AMOUNT
                            )
                    )
            );

            payment.setPaymentDate(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_PAYMENT_DATE
                            )
                    )
            );

            payment.setPaymentMode(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_PAYMENT_MODE
                            )
                    )
            );

            payment.setNotes(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_NOTES
                            )
                    )
            );

            payment.setCreatedAt(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_CREATED_AT
                            )
                    )
            );
        }

        cursor.close();

        return payment;
    }

    public List<Payment> getPaymentsByPolicy(
            long policyId
    ) {

        List<Payment> payments =
                new ArrayList<>();

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        Cursor cursor =
                db.query(
                        DatabaseContract.PaymentTable.TABLE_NAME,
                        null,
                        DatabaseContract.PaymentTable.COLUMN_POLICY_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(policyId)
                        },
                        null,
                        null,
                        DatabaseContract.PaymentTable.COLUMN_PAYMENT_DATE
                                + " DESC"
                );

        while (cursor.moveToNext()) {

            Payment payment =
                    new Payment();

            payment.setId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_ID
                            )
                    )
            );

            payment.setPolicyId(
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_POLICY_ID
                            )
                    )
            );

            payment.setAmount(
                    cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_AMOUNT
                            )
                    )
            );

            payment.setPaymentDate(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_PAYMENT_DATE
                            )
                    )
            );

            payment.setPaymentMode(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_PAYMENT_MODE
                            )
                    )
            );

            payment.setNotes(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_NOTES
                            )
                    )
            );

            payment.setCreatedAt(
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.PaymentTable.COLUMN_CREATED_AT
                            )
                    )
            );

            payments.add(payment);
        }

        cursor.close();

        return payments;
    }

    private String getCurrentTimestamp() {

        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());
    }
}