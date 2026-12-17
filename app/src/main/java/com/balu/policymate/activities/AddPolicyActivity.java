
package com.balu.policymate.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Policy;
import com.balu.policymate.notifications.DailyReminderCheckReceiver;
import com.balu.policymate.notifications.ReminderScheduler;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.services.ReminderEngine;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddPolicyActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";
    public static final String EXTRA_CUSTOMER_NAME = "customer_name";

    private TextView tvPolicyCustomer;
    private TextInputEditText etPolicyNumber;
    private Spinner spPolicyType;
    private TextInputEditText etInsurer;
    private TextInputEditText etInsurerCode;

    private TextInputEditText etVehicleType;
    private TextInputEditText etVehicleNumber;
    private TextInputEditText etInsuranceSubtype;
    private TextInputEditText etPropertyLocation;
    private TextInputEditText etPolicyNotes;

    private TextInputLayout layoutVehicleType;
    private TextInputLayout layoutVehicleNumber;
    private TextInputLayout layoutInsuranceSubtype;
    private TextInputLayout layoutPropertyLocation;

    private TextInputEditText etPremiumAmount;
    private TextInputEditText etPremiumFrequency;
    private TextInputEditText etStartDate;
    private TextInputEditText etNextDueDate;
    private TextInputEditText etPolicyTerm;
    private TextInputEditText etNominee;
    private TextInputEditText etPolicyStatus;

    private MaterialButton btnSavePolicy;

    private PolicyRepository policyRepository;
    private CustomerRepository customerRepository;

    private long customerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_policy);

        policyRepository = new PolicyRepository(this);
        customerRepository = new CustomerRepository(this);

        customerId = getIntent().getLongExtra(
                EXTRA_CUSTOMER_ID, -1
        );

        initializeViews();
        loadCustomerName();

        btnSavePolicy.setOnClickListener(v -> savePolicy());
    }

    private void initializeViews() {
        tvPolicyCustomer = findViewById(R.id.tvPolicyCustomer);
        etPolicyNumber = findViewById(R.id.etPolicyNumber);

        spPolicyType = findViewById(R.id.spPolicyType);

        String[] policyTypes = {
                "MOTOR INSURANCE",
                "Health Insurance",
                "Property Insurance"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                policyTypes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPolicyType.setAdapter(adapter);

        etInsurer = findViewById(R.id.etInsurer);
        etInsurerCode = findViewById(R.id.etInsurerCode);

        layoutVehicleType = findViewById(R.id.layoutVehicleType);
        layoutVehicleNumber = findViewById(R.id.layoutVehicleNumber);
        layoutInsuranceSubtype =
                findViewById(R.id.layoutInsuranceSubtype);
        layoutPropertyLocation =
                findViewById(R.id.layoutPropertyLocation);

        etVehicleType = findViewById(R.id.etVehicleType);
        etVehicleNumber = findViewById(R.id.etVehicleNumber);
        etInsuranceSubtype = findViewById(R.id.etInsuranceSubtype);
        etPropertyLocation = findViewById(R.id.etPropertyLocation);
        etPolicyNotes = findViewById(R.id.etPolicyNotes);

        etPremiumAmount = findViewById(R.id.etPremiumAmount);
        etPremiumFrequency = findViewById(R.id.etPremiumFrequency);
        etStartDate = findViewById(R.id.etStartDate);
        etNextDueDate = findViewById(R.id.etNextDueDate);
        etPolicyTerm = findViewById(R.id.etPolicyTerm);
        etNominee = findViewById(R.id.etNominee);
        etPolicyStatus = findViewById(R.id.etPolicyStatus);

        btnSavePolicy = findViewById(R.id.btnSavePolicy);

        spPolicyType.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        updatePolicyTypeFields();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                        updatePolicyTypeFields();
                    }
                }
        );

        updatePolicyTypeFields();
    }

    private void loadCustomerName() {
        String customerName = getIntent().getStringExtra(
                EXTRA_CUSTOMER_NAME
        );

        if (customerName == null || customerName.trim().isEmpty()) {
            customerName = "Customer";
        }

        tvPolicyCustomer.setText("Customer: " + customerName);
    }

    private void updatePolicyTypeFields() {
        Object selected = spPolicyType.getSelectedItem();

        String type = selected == null ? "" : selected.toString();

        boolean isMotor = "MOTOR INSURANCE".equals(type);
        boolean isHealth = "Health Insurance".equals(type);
        boolean isProperty = "Property Insurance".equals(type);

        layoutVehicleType.setVisibility(
                isMotor ? View.VISIBLE : View.GONE
        );

        layoutVehicleNumber.setVisibility(
                isMotor ? View.VISIBLE : View.GONE
        );

        layoutInsuranceSubtype.setVisibility(
                isHealth ? View.VISIBLE : View.GONE
        );

        layoutPropertyLocation.setVisibility(
                isProperty ? View.VISIBLE : View.GONE
        );
    }

    private void savePolicy() {
        if (customerId == -1) {
            Toast.makeText(
                    this,
                    "Invalid customer",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        String policyNumber = getText(etPolicyNumber);

        Object selectedType = spPolicyType.getSelectedItem();
        String policyType = selectedType == null
                ? ""
                : selectedType.toString();

        String insurer = getText(etInsurer);
        String insurerCode = getText(etInsurerCode);

        String vehicleType = getText(etVehicleType);
        String vehicleNumber = getText(etVehicleNumber);
        String insuranceSubtype = getText(etInsuranceSubtype);
        String propertyLocation = getText(etPropertyLocation);
        String policyNotes = getText(etPolicyNotes);

        String premiumText = getText(etPremiumAmount);
        String premiumFrequency = getText(etPremiumFrequency);
        String startDate = getText(etStartDate);
        String nextDueDate = getText(etNextDueDate);
        String policyTerm = getText(etPolicyTerm);
        String nominee = getText(etNominee);
        String status = getText(etPolicyStatus);

        if (policyNumber.isEmpty()) {
            etPolicyNumber.setError("Enter policy number");
            etPolicyNumber.requestFocus();
            return;
        }

        if (insurer.isEmpty()) {
            etInsurer.setError("Enter insurer name");
            etInsurer.requestFocus();
            return;
        }

        if (premiumText.isEmpty()) {
            etPremiumAmount.setError("Enter premium amount");
            etPremiumAmount.requestFocus();
            return;
        }

        double premiumAmount;

        try {
            premiumAmount = Double.parseDouble(premiumText);
        } catch (NumberFormatException e) {
            etPremiumAmount.setError("Enter a valid amount");
            etPremiumAmount.requestFocus();
            return;
        }

        if (premiumAmount <= 0) {
            etPremiumAmount.setError(
                    "Amount must be greater than 0"
            );
            etPremiumAmount.requestFocus();
            return;
        }

        if (premiumFrequency.isEmpty()) {
            etPremiumFrequency.setError(
                    "Enter premium frequency"
            );
            etPremiumFrequency.requestFocus();
            return;
        }

        if (startDate.isEmpty()) {
            etStartDate.setError("Enter start date");
            etStartDate.requestFocus();
            return;
        }

        if (nextDueDate.isEmpty()) {
            etNextDueDate.setError("Enter next due date");
            etNextDueDate.requestFocus();
            return;
        }

        if ("MOTOR INSURANCE".equals(policyType)) {
            if (vehicleType.isEmpty()) {
                etVehicleType.setError("Enter vehicle type");
                etVehicleType.requestFocus();
                return;
            }

            if (vehicleNumber.isEmpty()) {
                etVehicleNumber.setError("Enter vehicle number");
                etVehicleNumber.requestFocus();
                return;
            }
        }

        if ("Health Insurance".equals(policyType)
                && insuranceSubtype.isEmpty()) {
            etInsuranceSubtype.setError(
                    "Enter insurance subtype"
            );
            etInsuranceSubtype.requestFocus();
            return;
        }

        if ("Property Insurance".equals(policyType)
                && propertyLocation.isEmpty()) {
            etPropertyLocation.setError(
                    "Enter property location"
            );
            etPropertyLocation.requestFocus();
            return;
        }

        if (status.isEmpty()) {
            status = "Active";
        }

        Policy policy = new Policy(
                customerId,
                policyNumber,
                policyType,
                insurer,
                premiumAmount,
                premiumFrequency,
                startDate,
                nextDueDate,
                policyTerm,
                status,
                nominee
        );

        policy.setInsurerCode(insurerCode);
        policy.setVehicleType(vehicleType);
        policy.setVehicleNumber(vehicleNumber);
        policy.setInsuranceSubtype(insuranceSubtype);
        policy.setPropertyLocation(propertyLocation);
        policy.setNotes(policyNotes);

        long policyId = policyRepository.insertPolicy(policy);

        if (policyId != -1) {
            try {
                ReminderEngine reminderEngine =
                        new ReminderEngine(this);

                reminderEngine.generateRemindersForPolicy(policyId);

                ReminderScheduler reminderScheduler =
                        new ReminderScheduler(this);

                reminderScheduler.scheduleRemindersForPolicy(
                        policyId
                );

                Customer customer =
                        customerRepository.getCustomerById(customerId);

                if (customer != null) {
                    DailyReminderCheckReceiver.scheduleNextCheck(
                            this,
                            customer.getAgentId()
                    );
                }
            } catch (Exception e) {
                // A reminder failure must not undo a saved policy.
                e.printStackTrace();
            }

            Toast.makeText(
                    this,
                    "Policy saved successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        } else {
            Toast.makeText(
                    this,
                    "Failed to save policy",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String getText(TextInputEditText editText) {
        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
