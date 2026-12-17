package com.balu.policymate.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.models.Customer;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddCustomerActivity extends AppCompatActivity {

    private TextInputEditText etName;

    private TextInputEditText etCustomerPan;
    private TextInputEditText etMobile;
    private TextInputEditText etEmail;
    private TextInputEditText etAddress;
    private TextInputEditText etNotes;

    private MaterialButton btnSaveCustomer;

    private CustomerRepository customerRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_add_customer
        );

        customerRepository =
                new CustomerRepository(this);

        sessionManager =
                new SessionManager(this);

        initializeViews();

        btnSaveCustomer.setOnClickListener(
                v -> saveCustomer()
        );
    }

    private void initializeViews() {

        etCustomerPan = findViewById(R.id.etCustomerPan);

        etName =
                findViewById(
                        R.id.etCustomerName
                );

        etMobile =
                findViewById(
                        R.id.etCustomerMobile
                );

        etEmail =
                findViewById(
                        R.id.etCustomerEmail
                );

        etAddress =
                findViewById(
                        R.id.etCustomerAddress
                );

        etNotes =
                findViewById(
                        R.id.etCustomerNotes
                );

        btnSaveCustomer =
                findViewById(
                        R.id.btnSaveCustomer
                );
    }

    private void saveCustomer() {

        String name =
                getText(etName);

        String mobile =
                getText(etMobile);

        String email =
                getText(etEmail);

        String address =
                getText(etAddress);

        String notes =
                getText(etNotes);

        String panNumber = getText(etCustomerPan);

        if (!panNumber.isEmpty()
                && !panNumber.matches("[A-Z]{5}[0-9]{4}[A-Z]")) {

            etCustomerPan.setError("Enter a valid PAN or leave it blank");
            etCustomerPan.requestFocus();
            return;
        }

        if (name.isEmpty()) {

            etName.setError(
                    "Enter customer name"
            );

            etName.requestFocus();

            return;
        }

        if (mobile.isEmpty()) {

            etMobile.setError(
                    "Enter mobile number"
            );

            etMobile.requestFocus();

            return;
        }

        if (!email.isEmpty()
                && !Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            etEmail.setError(
                    "Enter a valid email"
            );

            etEmail.requestFocus();

            return;
        }

        long agentId =
                sessionManager.getAgentId();

        if (agentId == -1) {

            Toast.makeText(
                    this,
                    "Session expired. Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            finish();

            return;
        }

        Customer customer =
                new Customer(
                        agentId,
                        name,
                        mobile,
                        email,
                        address,
                        notes
                );
        customer.setPanNumber(panNumber);

        long customerId =
                customerRepository.insertCustomer(
                        customer
                );

        if (customerId != -1) {

            Toast.makeText(
                    this,
                    "Customer saved successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Customer could not be saved. Check Logcat for the SQLite error.",
                    Toast.LENGTH_LONG
            ).show();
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