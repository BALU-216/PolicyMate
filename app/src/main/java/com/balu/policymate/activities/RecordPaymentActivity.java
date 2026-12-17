package com.balu.policymate.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.repositories.PremiumInstallmentRepository;
import com.balu.policymate.R;
import com.balu.policymate.models.Payment;
import com.balu.policymate.models.Policy;
import com.balu.policymate.notifications.ReminderScheduler;
import com.balu.policymate.repositories.PaymentRepository;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.services.ReminderEngine;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class RecordPaymentActivity
        extends AppCompatActivity {

    public static final String EXTRA_POLICY_ID =
            "policy_id";

    public static final String EXTRA_POLICY_NUMBER =
            "policy_number";

    private TextView tvPaymentPolicy;

    private TextInputEditText etPaymentAmount;
    private TextInputEditText etPaymentDate;
    private TextInputEditText etPaymentMode;
    private TextInputEditText etPaymentNotes;

    private MaterialButton btnSavePayment;

    private PremiumInstallmentRepository premiumInstallmentRepository;
    private PolicyRepository policyRepository;

    private long policyId;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_record_payment
        );

        premiumInstallmentRepository =
                new PremiumInstallmentRepository(this);

        policyRepository =
                new PolicyRepository(this);

        policyId =
                getIntent().getLongExtra(
                        EXTRA_POLICY_ID,
                        -1
                );

        initializeViews();

        loadPolicyDetails();

        setDefaultDate();

        btnSavePayment.setOnClickListener(
                v -> savePayment()
        );
    }

    private void initializeViews() {

        tvPaymentPolicy =
                findViewById(
                        R.id.tvPaymentPolicy
                );

        etPaymentAmount =
                findViewById(
                        R.id.etPaymentAmount
                );

        etPaymentDate =
                findViewById(
                        R.id.etPaymentDate
                );

        etPaymentMode =
                findViewById(
                        R.id.etPaymentMode
                );

        etPaymentNotes =
                findViewById(
                        R.id.etPaymentNotes
                );

        btnSavePayment =
                findViewById(
                        R.id.btnSavePayment
                );
    }

    private void loadPolicyDetails() {

        String policyNumber =
                getIntent().getStringExtra(
                        EXTRA_POLICY_NUMBER
                );

        if (policyNumber == null
                || policyNumber.isEmpty()) {

            policyNumber = "Policy";
        }

        tvPaymentPolicy.setText(
                "Policy: " + policyNumber
        );
    }

    private void setDefaultDate() {

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        String today =
                formatter.format(
                        new Date()
                );

        etPaymentDate.setText(
                today
        );
    }


    private void savePayment() {

        if (policyId <= 0) {
            Toast.makeText(
                    this,
                    "Invalid policy",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        String amountText = getText(etPaymentAmount);
        String paymentDate = getText(etPaymentDate);
        String paymentMode = getText(etPaymentMode);
        String notes = getText(etPaymentNotes);

        if (amountText.isEmpty()) {
            etPaymentAmount.setError("Enter payment amount");
            etPaymentAmount.requestFocus();
            return;
        }

        final double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            etPaymentAmount.setError("Enter a valid amount");
            etPaymentAmount.requestFocus();
            return;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            etPaymentAmount.setError(
                    "Enter an amount greater than zero"
            );
            etPaymentAmount.requestFocus();
            return;
        }

        if (paymentDate.isEmpty()) {
            etPaymentDate.setError("Enter payment date");
            etPaymentDate.requestFocus();
            return;
        }

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                );
        dateFormat.setLenient(false);

        try {
            Date parsedDate = dateFormat.parse(paymentDate);

            if (parsedDate == null
                    || !paymentDate.equals(
                    dateFormat.format(parsedDate)
            )) {
                throw new ParseException(
                        "Invalid payment date",
                        0
                );
            }
        } catch (ParseException e) {
            etPaymentDate.setError(
                    "Use date format yyyy-MM-dd"
            );
            etPaymentDate.requestFocus();
            return;
        }

        if (paymentMode.isEmpty()) {
            etPaymentMode.setError("Enter payment mode");
            etPaymentMode.requestFocus();
            return;
        }

        Policy policy =
                policyRepository.getPolicyById(policyId);

        if (policy == null) {
            Toast.makeText(
                    this,
                    "Policy not found",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        Payment payment = new Payment(
                policyId,
                amount,
                paymentDate,
                paymentMode,
                notes
        );

        PremiumInstallmentRepository.PaymentResult result;

        try {
            result = premiumInstallmentRepository.recordPayment(
                    policy,
                    payment
            );
        } catch (Exception e) {
            e.printStackTrace();

            Toast.makeText(
                    this,
                    "Could not record payment. Please check and try again.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (result == null || !result.success) {
            String message = result != null
                    && result.message != null
                    && !result.message.trim().isEmpty()
                    ? result.message
                    : "Failed to record payment";

            Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        if (result.installmentCompleted) {

            // The repository has already updated the next due date.
            // Reload the policy before generating the next reminders.
            try {
                ReminderEngine reminderEngine =
                        new ReminderEngine(this);

                reminderEngine.generateRemindersForPolicy(
                        policyId
                );

                ReminderScheduler scheduler =
                        new ReminderScheduler(this);

                scheduler.scheduleRemindersForPolicy(
                        policyId
                );

            } catch (Exception e) {
                // Payment is already committed; do not report it as failed.
                e.printStackTrace();
            }

            Toast.makeText(
                    this,
                    "Installment paid successfully. Next due date updated.",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Partial payment recorded. Remaining balance: ₹"
                            + String.format(
                            Locale.US,
                            "%.2f",
                            result.outstandingAmount
                    ),
                    Toast.LENGTH_LONG
            ).show();
        }

        finish();
    }


    private void renewPolicy() {

        Policy policy =
                policyRepository.getPolicyById(
                        policyId
                );

        if (policy == null) {
            return;
        }

        String frequency =
                policy.getPremiumFrequency();

        String currentDueDate =
                policy.getNextDueDate();

        if (frequency == null
                || frequency.trim().isEmpty()) {

            return;
        }

        if (currentDueDate == null
                || currentDueDate.trim().isEmpty()) {

            return;
        }

        String newDueDate =
                calculateNextDueDate(
                        currentDueDate,
                        frequency
                );

        if (newDueDate == null) {
            return;
        }

        /*
         * Update the policy's next due date.
         */
        policy.setNextDueDate(
                newDueDate
        );

        /*
         * A successfully recorded payment
         * means the policy is active again.
         */
        policy.setStatus(
                "Active"
        );

        policyRepository.updatePolicy(
                policy
        );

        /*
         * Generate/schedule the next reminder
         * cycle if applicable.
         */
        try {

            ReminderEngine reminderEngine =
                    new ReminderEngine(this);

            reminderEngine
                    .generateRemindersForPolicy(
                            policyId
                    );

            ReminderScheduler scheduler =
                    new ReminderScheduler(this);

            scheduler
                    .scheduleRemindersForPolicy(
                            policyId
                    );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private String calculateNextDueDate(
            String currentDueDate,
            String frequency
    ) {

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        formatter.setLenient(false);

        try {

            Date date =
                    formatter.parse(
                            currentDueDate
                    );

            if (date == null) {
                return null;
            }

            Calendar calendar =
                    Calendar.getInstance();

            calendar.setTime(date);

            String normalizedFrequency =
                    frequency
                            .trim()
                            .toLowerCase(
                                    Locale.getDefault()
                            );

            if (normalizedFrequency.contains(
                    "monthly"
            )) {

                calendar.add(
                        Calendar.MONTH,
                        1
                );

            } else if (
                    normalizedFrequency.contains(
                            "quarterly"
                    )
            ) {

                calendar.add(
                        Calendar.MONTH,
                        3
                );

            } else if (
                    normalizedFrequency.contains(
                            "half"
                    )
                            || normalizedFrequency.contains(
                            "half-yearly"
                    )
                            || normalizedFrequency.contains(
                            "half yearly"
                    )
            ) {

                calendar.add(
                        Calendar.MONTH,
                        6
                );

            } else if (
                    normalizedFrequency.contains(
                            "yearly"
                    )
                            || normalizedFrequency.contains(
                            "annual"
                    )
            ) {

                calendar.add(
                        Calendar.YEAR,
                        1
                );

            } else {

                /*
                 * Unknown frequency.
                 * Don't modify the policy.
                 */
                return null;
            }

            return formatter.format(
                    calendar.getTime()
            );

        } catch (ParseException e) {

            e.printStackTrace();

            return null;
        }
    }

    private String getText(
            TextInputEditText editText
    ) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText()
                .toString()
                .trim();
    }
}