package com.balu.policymate.utils;

public class ReminderStatusHelper {

    private ReminderStatusHelper() {
        // Utility class
    }

    public static boolean isInitiatedOrSent(
            String status
    ) {

        if (status == null) {
            return false;
        }

        return "Initiated".equalsIgnoreCase(status)
                || "Sent".equalsIgnoreCase(status);
    }

    public static boolean isFailed(
            String status
    ) {

        if (status == null) {
            return false;
        }

        return "Failed".equalsIgnoreCase(status);
    }

    public static boolean isCompleted(
            String status
    ) {

        return isInitiatedOrSent(status);
    }
}