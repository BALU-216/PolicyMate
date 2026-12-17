package com.balu.policymate.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.models.Agent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AgentRepository {

    private final PolicyMateDatabaseHelper dbHelper;

    public AgentRepository(Context context) {
        dbHelper = new PolicyMateDatabaseHelper(context);
    }

    // ---------------------------------------------------------
    // AUTHENTICATION
    // ---------------------------------------------------------

    public boolean emailExists(String email) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseContract.AgentTable.TABLE_NAME,
                new String[]{
                        DatabaseContract.AgentTable.COLUMN_ID
                },
                DatabaseContract.AgentTable.COLUMN_EMAIL + " = ?",
                new String[]{email},
                null,
                null,
                null,
                "1"
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();

        return exists;
    }

    public long insertAgent(Agent agent) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(
                DatabaseContract.AgentTable.COLUMN_NAME,
                agent.getName()
        );

        values.put(
                DatabaseContract.AgentTable.COLUMN_EMAIL,
                agent.getEmail()
        );

        values.put(
                DatabaseContract.AgentTable.COLUMN_PASSWORD_HASH,
                agent.getPasswordHash()
        );

        values.put(
                DatabaseContract.AgentTable.COLUMN_MOBILE,
                agent.getMobile()
        );

        String timestamp = getCurrentTimestamp();

        values.put(
                DatabaseContract.AgentTable.COLUMN_CREATED_AT,
                timestamp
        );

        values.put(
                DatabaseContract.AgentTable.COLUMN_UPDATED_AT,
                timestamp
        );

        long id = db.insert(
                DatabaseContract.AgentTable.TABLE_NAME,
                null,
                values
        );

        if (id != -1) {

            agent.setId(id);
            agent.setCreatedAt(timestamp);
            agent.setUpdatedAt(timestamp);
        }

        return id;
    }

    public Agent getAgentByEmail(String email) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseContract.AgentTable.TABLE_NAME,
                null,
                DatabaseContract.AgentTable.COLUMN_EMAIL + " = ?",
                new String[]{email},
                null,
                null,
                null,
                "1"
        );

        Agent agent = null;

        if (cursor.moveToFirst()) {

            agent = createAgentFromCursor(cursor);
        }

        cursor.close();
        db.close();

        return agent;
    }

    // ---------------------------------------------------------
    // SYNCHRONIZATION
    // ---------------------------------------------------------

    public Agent getAgentById(long agentId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseContract.AgentTable.TABLE_NAME,
                null,
                DatabaseContract.AgentTable.COLUMN_ID + " = ?",
                new String[]{
                        String.valueOf(agentId)
                },
                null,
                null,
                null
        );

        Agent agent = null;

        if (cursor.moveToFirst()) {

            agent = createAgentFromCursor(cursor);
        }

        cursor.close();

        return agent;
    }

    // ---------------------------------------------------------
    // COMMON AGENT CREATION
    // ---------------------------------------------------------

    private Agent createAgentFromCursor(Cursor cursor) {

        Agent agent = new Agent();

        agent.setId(
                cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_ID
                        )
                )
        );

        agent.setName(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_NAME
                        )
                )
        );

        agent.setEmail(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_EMAIL
                        )
                )
        );

        agent.setPasswordHash(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_PASSWORD_HASH
                        )
                )
        );

        agent.setMobile(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_MOBILE
                        )
                )
        );

        agent.setCreatedAt(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_CREATED_AT
                        )
                )
        );

        agent.setUpdatedAt(
                cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseContract.AgentTable.COLUMN_UPDATED_AT
                        )
                )
        );

        return agent;
    }

    private String getCurrentTimestamp() {

        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());
    }
}