package com.balu.policymate.database;

public final class DatabaseContract {

    private DatabaseContract() {
        // Prevent object creation
    }

    // ==========================================
    // AGENTS TABLE
    // ==========================================

    public static final class AgentTable {

        public static final String TABLE_NAME =
                "agents";

        public static final String COLUMN_ID =
                "id";

        public static final String COLUMN_NAME =
                "name";

        public static final String COLUMN_EMAIL =
                "email";

        public static final String COLUMN_PASSWORD_HASH =
                "password_hash";

        public static final String COLUMN_MOBILE =
                "mobile";

        public static final String COLUMN_CREATED_AT =
                "created_at";

        public static final String COLUMN_UPDATED_AT =
                "updated_at";
    }

    // ==========================================
    // CUSTOMERS TABLE
    // ==========================================

    public static final class CustomerTable {

        public static final String TABLE_NAME =
                "customers";

        public static final String COLUMN_ID =
                "id";

        public static final String COLUMN_AGENT_ID =
                "agent_id";

        public static final String COLUMN_NAME =
                "name";

        public static final String COLUMN_MOBILE =
                "mobile";

        public static final String COLUMN_EMAIL =
                "email";

        public static final String COLUMN_ADDRESS =
                "address";

        public static final String COLUMN_NOTES =
                "notes";

        public static final String COLUMN_CREATED_AT =
                "created_at";

        public static final String COLUMN_UPDATED_AT =
                "updated_at";

        public static final String COLUMN_PAN = "pan_number";
    }

    // ==========================================
    // POLICIES TABLE
    // ==========================================


    public static final class PolicyTable {

        public static final String TABLE_NAME = "policies";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_CUSTOMER_ID = "customer_id";
        public static final String COLUMN_POLICY_NUMBER = "policy_number";
        public static final String COLUMN_POLICY_TYPE = "policy_type";
        public static final String COLUMN_INSURER = "insurer";

        // New policy fields
        public static final String COLUMN_INSURER_CODE = "insurer_code";
        public static final String COLUMN_VEHICLE_TYPE = "vehicle_type";
        public static final String COLUMN_VEHICLE_NUMBER = "vehicle_number";
        public static final String COLUMN_INSURANCE_SUBTYPE = "insurance_subtype";
        public static final String COLUMN_PROPERTY_LOCATION = "property_location";
        public static final String COLUMN_POLICY_NOTES = "policy_notes";

        public static final String COLUMN_PREMIUM_AMOUNT = "premium_amount";
        public static final String COLUMN_PREMIUM_FREQUENCY = "premium_frequency";
        public static final String COLUMN_START_DATE = "start_date";
        public static final String COLUMN_NEXT_DUE_DATE = "next_due_date";
        public static final String COLUMN_POLICY_TERM = "policy_term";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_NOMINEE = "nominee";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";
    }


    // ==========================================
    // PAYMENTS TABLE
    // ==========================================

    public static final class PaymentTable {

        public static final String TABLE_NAME =
                "payments";

        public static final String COLUMN_INSTALLMENT_ID =
                "installment_id";

        public static final String COLUMN_ID =
                "id";

        public static final String COLUMN_POLICY_ID =
                "policy_id";

        public static final String COLUMN_AMOUNT =
                "amount";

        public static final String COLUMN_PAYMENT_DATE =
                "payment_date";

        public static final String COLUMN_PAYMENT_MODE =
                "payment_mode";

        public static final String COLUMN_NOTES =
                "notes";

        public static final String COLUMN_CREATED_AT =
                "created_at";
    }

    // ==========================================
    // REMINDERS TABLE
    // ==========================================

    public static final class ReminderTable {

        public static final String TABLE_NAME =
                "reminders";

        public static final String COLUMN_ID =
                "id";

        public static final String COLUMN_POLICY_ID =
                "policy_id";

        public static final String COLUMN_REMINDER_DATE =
                "reminder_date";

        public static final String COLUMN_REMINDER_TYPE =
                "reminder_type";

        public static final String COLUMN_CHANNEL =
                "channel";

        public static final String COLUMN_STATUS =
                "status";

        public static final String COLUMN_CREATED_AT =
                "created_at";
    }

    // ==========================================
    // SYNC QUEUE TABLE
    // ==========================================

    public static final class SyncQueueTable {

        public static final String TABLE_NAME =
                "sync_queue";

        public static final String COLUMN_ID =
                "id";

        public static final String COLUMN_ENTITY_TYPE =
                "entity_type";

        public static final String COLUMN_ENTITY_ID =
                "entity_id";

        public static final String COLUMN_OPERATION =
                "operation";

        public static final String COLUMN_STATUS =
                "status";

        public static final String COLUMN_CREATED_AT =
                "created_at";

        public static final String COLUMN_UPDATED_AT =
                "updated_at";
    }

    // ==========================================
// PREMIUM INSTALLMENTS
// ==========================================
    public static final class InstallmentTable {

        public static final String TABLE_NAME =
                "premium_installments";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_POLICY_ID = "policy_id";
        public static final String COLUMN_DUE_DATE = "due_date";
        public static final String COLUMN_AMOUNT_DUE = "amount_due";
        public static final String COLUMN_AMOUNT_PAID = "amount_paid";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";
    }

    // ==========================================
// MONTHLY COLLECTION TARGETS
// ==========================================
    public static final class CollectionTargetTable {

        public static final String TABLE_NAME =
                "collection_targets";

        public static final String COLUMN_ID = "id";
        public static final String COLUMN_AGENT_ID = "agent_id";
        public static final String COLUMN_TARGET_MONTH = "target_month";
        public static final String COLUMN_TARGET_AMOUNT = "target_amount";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";
    }
}