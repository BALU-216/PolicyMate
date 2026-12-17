package com.balu.policymate.activities;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.database.DatabaseContract;
import com.balu.policymate.database.PolicyMateDatabaseHelper;
import com.balu.policymate.utils.SessionManager;

public class DatabaseDebugActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView textView =
                new TextView(this);

        textView.setPadding(
                30,
                30,
                30,
                30
        );

        textView.setTextSize(16);

        setContentView(textView);

        PolicyMateDatabaseHelper helper =
                new PolicyMateDatabaseHelper(this);

        SessionManager sessionManager =
                new SessionManager(this);

        SQLiteDatabase db =
                helper.getReadableDatabase();

        StringBuilder result =
                new StringBuilder();

        result.append(
                "PolicyMate Database Debug\n\n"
        );

        result.append(
                "Logged-in Agent ID: "
        );

        result.append(
                sessionManager.getAgentId()
        );

        result.append("\n\n");

        result.append(
                "Agents in SQLite: "
        );

        Cursor agentCursor =
                db.rawQuery(
                        "SELECT COUNT(*) FROM agents",
                        null
                );

        if (agentCursor.moveToFirst()) {

            result.append(
                    agentCursor.getInt(0)
            );
        }

        agentCursor.close();

        result.append("\n\n");

        result.append(
                "Customers in SQLite: "
        );

        Cursor customerCursor =
                db.rawQuery(
                        "SELECT COUNT(*) FROM customers",
                        null
                );

        if (customerCursor.moveToFirst()) {

            result.append(
                    customerCursor.getInt(0)
            );
        }

        customerCursor.close();

        result.append("\n\n");

        result.append(
                "Database version: 2"
        );

        result.append("\n\n");

        result.append(
                "Customer table columns:\n"
        );

        Cursor columnsCursor =
                db.rawQuery(
                        "PRAGMA table_info(customers)",
                        null
                );

        while (columnsCursor.moveToNext()) {

            String columnName =
                    columnsCursor.getString(1);

            result.append(
                    "• "
            );

            result.append(
                    columnName
            );

            result.append("\n");
        }

        columnsCursor.close();

        textView.setText(
                result.toString()
        );
    }
}