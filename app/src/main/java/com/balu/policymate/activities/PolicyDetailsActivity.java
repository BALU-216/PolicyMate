
package com.balu.policymate.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.balu.policymate.R;
import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Payment;
import com.balu.policymate.models.Policy;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.repositories.PaymentRepository;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.repositories.ReminderRepository;
import com.balu.policymate.services.PolicyPdfGenerator;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class PolicyDetailsActivity extends AppCompatActivity {

    private TextView tvPolicyNumber, tvPolicyType, tvInsurer;
    private TextView tvInsurerCode, tvVehicleType, tvVehicleNumber;
    private TextView tvInsuranceSubtype, tvPropertyLocation, tvPolicyNotes;
    private TextView tvPremium, tvFrequency, tvStartDate;
    private TextView tvNextDueDate, tvPolicyTerm, tvStatus, tvNominee;

    private View rowInsurerCode, rowVehicleType, rowVehicleNumber;
    private View rowInsuranceSubtype, rowPropertyLocation, rowPolicyNotes;

    private MaterialButton btnGeneratePdf, btnRecordPayment;
    private MaterialButton btnPaymentHistory, btnSendReminder;

    private PolicyRepository policyRepository;
    private CustomerRepository customerRepository;
    private PaymentRepository paymentRepository;

    private long policyId;
    private Policy currentPolicy;
    private Customer currentCustomer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy_details);

        policyRepository = new PolicyRepository(this);
        customerRepository = new CustomerRepository(this);
        paymentRepository = new PaymentRepository(this);

        initializeViews();

        policyId = getIntent().getLongExtra("policy_id", -1);

        if (policyId == -1) {
            Toast.makeText(this, "Invalid policy", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadPolicyDetails();

        if (currentPolicy != null) {
            setupListeners();
        }
    }

    private void initializeViews() {
        tvPolicyNumber = findViewById(R.id.tvPolicyNumber);
        tvPolicyType = findViewById(R.id.tvPolicyType);
        tvInsurer = findViewById(R.id.tvInsurer);

        tvInsurerCode = findViewById(R.id.tvInsurerCode);
        tvVehicleType = findViewById(R.id.tvVehicleType);
        tvVehicleNumber = findViewById(R.id.tvVehicleNumber);
        tvInsuranceSubtype = findViewById(R.id.tvInsuranceSubtype);
        tvPropertyLocation = findViewById(R.id.tvPropertyLocation);
        tvPolicyNotes = findViewById(R.id.tvPolicyNotes);

        rowInsurerCode = findViewById(R.id.rowInsurerCode);
        rowVehicleType = findViewById(R.id.rowVehicleType);
        rowVehicleNumber = findViewById(R.id.rowVehicleNumber);
        rowInsuranceSubtype = findViewById(R.id.rowInsuranceSubtype);
        rowPropertyLocation = findViewById(R.id.rowPropertyLocation);
        rowPolicyNotes = findViewById(R.id.rowPolicyNotes);

        tvPremium = findViewById(R.id.tvPremium);
        tvFrequency = findViewById(R.id.tvFrequency);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvNextDueDate = findViewById(R.id.tvNextDueDate);
        tvPolicyTerm = findViewById(R.id.tvPolicyTerm);
        tvStatus = findViewById(R.id.tvStatus);
        tvNominee = findViewById(R.id.tvNominee);

        btnGeneratePdf = findViewById(R.id.btnGeneratePdf);
        btnRecordPayment = findViewById(R.id.btnRecordPayment);
        btnPaymentHistory = findViewById(R.id.btnPaymentHistory);
        btnSendReminder = findViewById(R.id.btnSendReminder);
    }

    private void loadPolicyDetails() {
        currentPolicy = policyRepository.getPolicyById(policyId);

        if (currentPolicy == null) {
            Toast.makeText(this, "Policy not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentCustomer = customerRepository.getCustomerById(
                currentPolicy.getCustomerId()
        );

        tvPolicyNumber.setText(safeText(currentPolicy.getPolicyNumber()));
        tvPolicyType.setText(safeText(currentPolicy.getPolicyType()));
        tvInsurer.setText(safeText(currentPolicy.getInsurer()));

        tvInsurerCode.setText(safeText(currentPolicy.getInsurerCode()));
        tvVehicleType.setText(safeText(currentPolicy.getVehicleType()));
        tvVehicleNumber.setText(safeText(currentPolicy.getVehicleNumber()));
        tvInsuranceSubtype.setText(safeText(currentPolicy.getInsuranceSubtype()));
        tvPropertyLocation.setText(safeText(currentPolicy.getPropertyLocation()));
        tvPolicyNotes.setText(safeText(currentPolicy.getNotes()));

        String policyType = currentPolicy.getPolicyType();

        boolean isMotor = policyType != null
                && policyType.trim().equalsIgnoreCase("MOTOR INSURANCE");

        boolean isHealth = policyType != null
                && policyType.trim().equalsIgnoreCase("Health Insurance");

        boolean isProperty = policyType != null
                && policyType.trim().equalsIgnoreCase("Property Insurance");

        rowVehicleType.setVisibility(isMotor ? View.VISIBLE : View.GONE);
        rowVehicleNumber.setVisibility(isMotor ? View.VISIBLE : View.GONE);
        rowInsuranceSubtype.setVisibility(isHealth ? View.VISIBLE : View.GONE);
        rowPropertyLocation.setVisibility(isProperty ? View.VISIBLE : View.GONE);

        rowInsurerCode.setVisibility(
                hasValue(currentPolicy.getInsurerCode()) ? View.VISIBLE : View.GONE
        );

        rowPolicyNotes.setVisibility(
                hasValue(currentPolicy.getNotes()) ? View.VISIBLE : View.GONE
        );

        tvPremium.setText("₹" + String.format(
                Locale.getDefault(),
                "%.2f",
                currentPolicy.getPremiumAmount()
        ));

        tvFrequency.setText(safeText(currentPolicy.getPremiumFrequency()));
        tvStartDate.setText(safeText(currentPolicy.getStartDate()));
        tvNextDueDate.setText(safeText(currentPolicy.getNextDueDate()));
        tvPolicyTerm.setText(safeText(currentPolicy.getPolicyTerm()));
        tvStatus.setText(safeText(currentPolicy.getStatus()));
        tvNominee.setText(safeText(currentPolicy.getNominee()));
    }

    private void setupListeners() {
        btnGeneratePdf.setOnClickListener(v -> generatePdf());

        btnRecordPayment.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PolicyDetailsActivity.this,
                    RecordPaymentActivity.class
            );
            intent.putExtra("policy_id", policyId);
            intent.putExtra("policy_number", currentPolicy.getPolicyNumber());
            startActivity(intent);
        });

        btnPaymentHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PolicyDetailsActivity.this,
                    PaymentHistoryActivity.class
            );
            intent.putExtra("policy_id", policyId);
            intent.putExtra("policy_number", currentPolicy.getPolicyNumber());
            startActivity(intent);
        });

        btnSendReminder.setOnClickListener(v -> {
            if (currentPolicy == null) {
                Toast.makeText(this, "Policy details are not available", Toast.LENGTH_SHORT).show();
                return;
            }

            // SendReminderActivity requires both IDs. When opened from Policy Details,
            // create/reuse today's manual reminder record and pass its ID as well.
            ReminderRepository reminderRepository = new ReminderRepository(this);
            long reminderId = reminderRepository.getOrCreateManualReminder(policyId);
            if (reminderId == -1) {
                Toast.makeText(this, "Unable to prepare reminder. Please try again.", Toast.LENGTH_LONG).show();
                return;
            }

            Intent intent = new Intent(
                    PolicyDetailsActivity.this,
                    SendReminderActivity.class
            );
            intent.putExtra(SendReminderActivity.EXTRA_POLICY_ID, policyId);
            intent.putExtra(SendReminderActivity.EXTRA_REMINDER_ID, reminderId);
            startActivity(intent);
        });
    }

    private void generatePdf() {
        if (currentPolicy == null || currentCustomer == null) {
            Toast.makeText(
                    this,
                    "Policy or customer information is unavailable",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {
            List<Payment> payments =
                    paymentRepository.getPaymentsByPolicy(policyId);

            PolicyPdfGenerator pdfGenerator = new PolicyPdfGenerator(this);

            File pdfFile = pdfGenerator.generatePolicySummary(
                    currentCustomer,
                    currentPolicy,
                    payments
            );

            sharePdf(pdfFile);

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to generate PDF",
                    Toast.LENGTH_LONG
            ).show();
            e.printStackTrace();
        }
    }

    private void sharePdf(File pdfFile) {
        Uri pdfUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                pdfFile
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivity(Intent.createChooser(shareIntent, "Share Policy PDF"));
    }

    private boolean hasValue(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String safeText(String value) {
        return hasValue(value) ? value : "Not available";
    }
}
