package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.models.Customer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CustomerRepository {

    private static final String TAG = "CustomerRepository";

    private final PolicyMateDatabaseHelper databaseHelper;
    private final SyncQueueRepository syncQueueRepository;

    public CustomerRepository(Context context) {

        databaseHelper =
                new PolicyMateDatabaseHelper(context);

        syncQueueRepository =
                new SyncQueueRepository(context);
    }

    // ==========================================
    // INSERT CUSTOMER
    // ==========================================

    public long insertCustomer(Customer customer) {

        SQLiteDatabase db = null;

        try {

            db = databaseHelper.getWritableDatabase();

            ContentValues values =
                    new ContentValues();

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_AGENT_ID,
                    customer.getAgentId()
            );

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_NAME,
                    customer.getName()
            );

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_MOBILE,
                    customer.getMobile()
            );

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_EMAIL,
                    customer.getEmail()
            );

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_ADDRESS,
                    customer.getAddress()
            );

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_NOTES,
                    customer.getNotes()
            );

            String currentTime =
                    getCurrentTimestamp();

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_CREATED_AT,
                    currentTime
            );

            values.put(
                    DatabaseContract.CustomerTable.COLUMN_UPDATED_AT,
                    currentTime
            );

            long id =
                    db.insertOrThrow(
                            DatabaseContract.CustomerTable.TABLE_NAME,
                            null,
                            values
                    );

            Log.d(
                    TAG,
                    "Customer inserted successfully. ID = " + id
            );

            syncQueueRepository.addToQueue(
                    "CUSTOMER",
                    id,
                    "INSERT"
            );

            return id;

        } catch (Exception e) {

            Log.e(
                    TAG,
                    "CUSTOMER INSERT FAILED",
                    e
            );

            return -1;

        } finally {

            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // ==========================================
    // GET CUSTOMERS BY AGENT
    // ==========================================

    public List<Customer> getCustomersByAgent(
            long agentId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        List<Customer> customers =
                new ArrayList<>();

        Cursor cursor =
                db.query(
                        DatabaseContract.CustomerTable.TABLE_NAME,
                        null,
                        DatabaseContract.CustomerTable.COLUMN_AGENT_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(agentId)
                        },
                        null,
                        null,
                        DatabaseContract.CustomerTable.COLUMN_NAME
                                + " ASC"
                );

        while (cursor.moveToNext()) {

            Customer customer =
                    new Customer(

                            cursor.getLong(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_ID
                                    )
                            ),

                            cursor.getLong(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_AGENT_ID
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_NAME
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_MOBILE
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_EMAIL
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_ADDRESS
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_NOTES
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_CREATED_AT
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_UPDATED_AT
                                    )
                            )
                    );

            customers.add(customer);
        }

        cursor.close();
        db.close();

        return customers;
    }

    // ==========================================
    // GET CUSTOMER BY ID
    // ==========================================

    public Customer getCustomerById(
            long customerId
    ) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Cursor cursor =
                db.query(
                        DatabaseContract.CustomerTable.TABLE_NAME,
                        null,
                        DatabaseContract.CustomerTable.COLUMN_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(customerId)
                        },
                        null,
                        null,
                        null
                );

        Customer customer = null;

        if (cursor.moveToFirst()) {

            customer =
                    new Customer(

                            cursor.getLong(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_ID
                                    )
                            ),

                            cursor.getLong(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_AGENT_ID
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_NAME
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_MOBILE
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_EMAIL
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_ADDRESS
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_NOTES
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_CREATED_AT
                                    )
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow(
                                            DatabaseContract.CustomerTable.COLUMN_UPDATED_AT
                                    )
                            )
                    );
        }

        cursor.close();
        db.close();

        return customer;
    }

    // ==========================================
    // UPDATE CUSTOMER
    // ==========================================

    public int updateCustomer(
            Customer customer
    ) {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseContract.CustomerTable.COLUMN_NAME,
                customer.getName()
        );

        values.put(
                DatabaseContract.CustomerTable.COLUMN_MOBILE,
                customer.getMobile()
        );

        values.put(
                DatabaseContract.CustomerTable.COLUMN_EMAIL,
                customer.getEmail()
        );

        values.put(
                DatabaseContract.CustomerTable.COLUMN_ADDRESS,
                customer.getAddress()
        );

        values.put(
                DatabaseContract.CustomerTable.COLUMN_NOTES,
                customer.getNotes()
        );

        values.put(
                DatabaseContract.CustomerTable.COLUMN_UPDATED_AT,
                getCurrentTimestamp()
        );

        int rowsUpdated =
                db.update(
                        DatabaseContract.CustomerTable.TABLE_NAME,
                        values,
                        DatabaseContract.CustomerTable.COLUMN_ID
                                + " = ? AND "
                                + DatabaseContract.CustomerTable.COLUMN_AGENT_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(
                                        customer.getId()
                                ),
                                String.valueOf(
                                        customer.getAgentId()
                                )
                        }
                );

        db.close();

        if (rowsUpdated > 0) {

            addUpdateToSyncQueue(
                    customer.getId()
            );
        }

        return rowsUpdated;
    }

    // ==========================================
    // DELETE CUSTOMER
    // ==========================================

    public int deleteCustomer(
            long customerId,
            long agentId
    ) {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        int rowsDeleted =
                db.delete(
                        DatabaseContract.CustomerTable.TABLE_NAME,
                        DatabaseContract.CustomerTable.COLUMN_ID
                                + " = ? AND "
                                + DatabaseContract.CustomerTable.COLUMN_AGENT_ID
                                + " = ?",
                        new String[]{
                                String.valueOf(customerId),
                                String.valueOf(agentId)
                        }
                );

        db.close();

        if (rowsDeleted > 0) {

            syncQueueRepository.addToQueue(
                    "CUSTOMER",
                    customerId,
                    "DELETE"
            );
        }

        return rowsDeleted;
    }

    // ==========================================
    // SYNC QUEUE HELPER
    // ==========================================

    private void addUpdateToSyncQueue(
            long customerId
    ) {

        if (!syncQueueRepository
                .pendingOperationExists(
                        "CUSTOMER",
                        customerId,
                        "UPDATE"
                )) {

            syncQueueRepository.addToQueue(
                    "CUSTOMER",
                    customerId,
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