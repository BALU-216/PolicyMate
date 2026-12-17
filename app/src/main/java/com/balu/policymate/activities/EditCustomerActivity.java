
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

public class EditCustomerActivity extends AppCompatActivity {

    private TextInputEditText etName, etMobile, etEmail;
    private TextInputEditText etAddress, etNotes;
    private MaterialButton btnUpdateCustomer;

    private CustomerRepository customerRepository;
    private SessionManager sessionManager;
    private Customer customer;
    private long customerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_customer);

        customerRepository = new CustomerRepository(this);
        sessionManager = new SessionManager(this);

        etName = findViewById(R.id.etEditCustomerName);
        etMobile = findViewById(R.id.etEditCustomerMobile);
        etEmail = findViewById(R.id.etEditCustomerEmail);
        etAddress = findViewById(R.id.etEditCustomerAddress);
        etNotes = findViewById(R.id.etEditCustomerNotes);
        btnUpdateCustomer = findViewById(R.id.btnUpdateCustomer);

        customerId = getIntent().getLongExtra("customer_id", -1);

        if (customerId == -1 || sessionManager.getAgentId() == -1) {
            Toast.makeText(this, "Invalid customer or session", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadCustomer();

        btnUpdateCustomer.setOnClickListener(v -> updateCustomer());
    }

    private void loadCustomer() {
        customer = customerRepository.getCustomerById(customerId);

        if (customer == null ||
                customer.getAgentId() != sessionManager.getAgentId()) {
            Toast.makeText(this, "Customer not found", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etName.setText(customer.getName());
        etMobile.setText(customer.getMobile());
        etEmail.setText(customer.getEmail());
        etAddress.setText(customer.getAddress());
        etNotes.setText(customer.getNotes());
    }

    private void updateCustomer() {
        if (customer == null) {
            return;
        }

        String name = getText(etName);
        String mobile = getText(etMobile);
        String email = getText(etEmail);
        String address = getText(etAddress);
        String notes = getText(etNotes);

        if (name.isEmpty()) {
            etName.setError("Enter customer name");
            etName.requestFocus();
            return;
        }

        if (mobile.isEmpty()) {
            etMobile.setError("Enter mobile number");
            etMobile.requestFocus();
            return;
        }

        if (!email.isEmpty() &&
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        // Update the existing customer, preserving its ID and creation date.
        Customer updatedCustomer = new Customer(
                customer.getId(),
                customer.getAgentId(),
                name,
                mobile,
                email,
                address,
                notes,
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );

        int rowsUpdated = customerRepository.updateCustomer(updatedCustomer);

        if (rowsUpdated > 0) {
            Toast.makeText(
                    this,
                    "Customer details updated successfully",
                    Toast.LENGTH_SHORT
            ).show();

            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(
                    this,
                    "Update failed. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() == null
                ? ""
                : editText.getText().toString().trim();
    }
}
