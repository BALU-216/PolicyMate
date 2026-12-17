package com.balu.policymate.services;

import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Policy;

import java.util.Locale;

public class ReminderMessageBuilder {

    // Backward-compatible overload for existing callers.
    public static String buildPremiumReminder(Customer customer, Policy policy) {
        return buildPremiumReminder(
                customer, policy,
                policy == null ? 0.0 : policy.getPremiumAmount(),
                "Your insurance agent", "Not provided");
    }

    public static String buildPremiumReminder(
            Customer customer,
            Policy policy,
            double outstandingAmount,
            String agentName,
            String agentMobile
    ) {
        if (customer == null || policy == null) {
            return "";
        }

        String customerName = safeText(customer.getName(), "Customer");
        String dueDate = safeText(policy.getNextDueDate(), "the scheduled due date");
        String safeAgentName = safeText(agentName, "Your insurance agent");
        String safeAgentMobile = safeText(agentMobile, "Not provided");
        String amount = String.format(Locale.US, "%.2f", Math.max(0.0, outstandingAmount));

        return "Hello " + customerName
                + ", your outstanding insurance premium is ₹" + amount
                + " and is due on " + dueDate
                + ". Please make the payment on time. Thank you.\n\n"
                + "For any enquiries, contact:\n"
                + "Agent Name: " + safeAgentName + "\n"
                + "Agent Mobile Number: " + safeAgentMobile;
    }

    private static String safeText(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
