package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SyncQueueRepository {

    private final PolicyMateDatabaseHelper dbHelper;

    public SyncQueueRepository(Context context) {
        dbHelper = new PolicyMateDatabaseHelper(context);
    }

    public long addToQueue(
            String entityType,
            long entityId,
            String operation
    ) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_ENTITY_TYPE,
                entityType
        );

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_ENTITY_ID,
                entityId
        );

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_OPERATION,
                operation
        );

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_STATUS,
                "PENDING"
        );

        String timestamp = getCurrentTimestamp();

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_CREATED_AT,
                timestamp
        );

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_UPDATED_AT,
                timestamp
        );

        return db.insert(
                DatabaseContract.SyncQueueTable.TABLE_NAME,
                null,
                values
        );
    }

    public int getPendingCount() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " +
                        DatabaseContract.SyncQueueTable.TABLE_NAME +
                        " WHERE " +
                        DatabaseContract.SyncQueueTable.COLUMN_STATUS +
                        " = ?",
                new String[]{"PENDING"}
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public List<SyncQueueItem> getPendingItems() {

        List<SyncQueueItem> items =
                new ArrayList<>();

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseContract.SyncQueueTable.TABLE_NAME,
                null,
                DatabaseContract.SyncQueueTable.COLUMN_STATUS +
                        " = ?",
                new String[]{"PENDING"},
                null,
                null,
                DatabaseContract.SyncQueueTable.COLUMN_ID +
                        " ASC"
        );

        while (cursor.moveToNext()) {

            SyncQueueItem item =
                    new SyncQueueItem();

            item.id =
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_ID
                            )
                    );

            item.entityType =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_ENTITY_TYPE
                            )
                    );

            item.entityId =
                    cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_ENTITY_ID
                            )
                    );

            item.operation =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_OPERATION
                            )
                    );

            item.status =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_STATUS
                            )
                    );

            item.createdAt =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_CREATED_AT
                            )
                    );

            item.updatedAt =
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.SyncQueueTable.COLUMN_UPDATED_AT
                            )
                    );

            items.add(item);
        }

        cursor.close();

        return items;
    }

    public boolean pendingOperationExists(
            String entityType,
            long entityId,
            String operation
    ) {

        SQLiteDatabase db =
                dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseContract.SyncQueueTable.TABLE_NAME,
                new String[]{
                        DatabaseContract.SyncQueueTable.COLUMN_ID
                },
                DatabaseContract.SyncQueueTable.COLUMN_ENTITY_TYPE +
                        " = ? AND " +
                        DatabaseContract.SyncQueueTable.COLUMN_ENTITY_ID +
                        " = ? AND " +
                        DatabaseContract.SyncQueueTable.COLUMN_OPERATION +
                        " = ? AND " +
                        DatabaseContract.SyncQueueTable.COLUMN_STATUS +
                        " = ?",
                new String[]{
                        entityType,
                        String.valueOf(entityId),
                        operation,
                        "PENDING"
                },
                null,
                null,
                null,
                "1"
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();

        return exists;
    }

    public void updateStatus(
            long queueId,
            String status
    ) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_STATUS,
                status
        );

        values.put(
                DatabaseContract.SyncQueueTable.COLUMN_UPDATED_AT,
                getCurrentTimestamp()
        );

        db.update(
                DatabaseContract.SyncQueueTable.TABLE_NAME,
                values,
                DatabaseContract.SyncQueueTable.COLUMN_ID +
                        " = ?",
                new String[]{
                        String.valueOf(queueId)
                }
        );
    }

    public void deleteCompletedItem(
            long queueId
    ) {

        SQLiteDatabase db =
                dbHelper.getWritableDatabase();

        db.delete(
                DatabaseContract.SyncQueueTable.TABLE_NAME,
                DatabaseContract.SyncQueueTable.COLUMN_ID +
                        " = ?",
                new String[]{
                        String.valueOf(queueId)
                }
        );
    }

    private String getCurrentTimestamp() {

        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());
    }

    public static class SyncQueueItem {

        public long id;

        public String entityType;

        public long entityId;

        public String operation;

        public String status;

        public String createdAt;

        public String updatedAt;
    }
}