
package com.balu.policymate.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.adapters.PolicyAdapter;
import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Policy;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.services.MessagingService;
import com.balu.policymate.services.ReminderMessageBuilder;
import com.balu.policymate.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class CustomerDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "customer_id";

    private TextView tvDetailsName;
    private TextView tvDetailsMobile;
    private TextView tvDetailsEmail;
    private TextView tvDetailsAddress;
    private TextView tvDetailsNotes;
    private TextView tvNoPolicies;

    private RecyclerView recyclerPolicies;

    private MaterialButton btnAddPolicy;
    private MaterialButton btnCallCustomer;
    private MaterialButton btnMessageCustomer;
    private MaterialButton btnEditCustomer;

    private CustomerRepository customerRepository;
    private PolicyRepository policyRepository;
    private SessionManager sessionManager;

    private Customer customer;

    private final List<Policy> policyList = new ArrayList<>();
    private PolicyAdapter policyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_details);

        customerRepository = new CustomerRepository(this);
        policyRepository = new PolicyRepository(this);
        sessionManager = new SessionManager(this);

        initializeViews();
        setupPolicyRecyclerView();
        loadCustomer();
    }

    private void initializeViews() {
        tvDetailsName = findViewById(R.id.tvDetailsName);
        tvDetailsMobile = findViewById(R.id.tvDetailsMobile);
        tvDetailsEmail = findViewById(R.id.tvDetailsEmail);
        tvDetailsAddress = findViewById(R.id.tvDetailsAddress);
        tvDetailsNotes = findViewById(R.id.tvDetailsNotes);
        tvNoPolicies = findViewById(R.id.tvNoPolicies);

        recyclerPolicies = findViewById(R.id.recyclerPolicies);

        btnAddPolicy = findViewById(R.id.btnAddPolicy);
        btnCallCustomer = findViewById(R.id.btnCallCustomer);
        btnMessageCustomer = findViewById(R.id.btnMessageCustomer);
        btnEditCustomer = findViewById(R.id.btnEditCustomer);
    }

    private void setupPolicyRecyclerView() {
        policyAdapter = new PolicyAdapter(this);
        policyAdapter.setPolicies(policyList);

        recyclerPolicies.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerPolicies.setAdapter(policyAdapter);
    }

    private void loadCustomer() {
        long customerId = getIntent().getLongExtra(
                EXTRA_CUSTOMER_ID,
                -1
        );

        long agentId = sessionManager.getAgentId();

        if (customerId == -1 || agentId == -1) {
            Toast.makeText(
                    this,
                    "Unable to load customer",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Only load a customer belonging to the logged-in agent.
        List<Customer> customers =
                customerRepository.getCustomersByAgent(agentId);

        customer = null;

        for (Customer item : customers) {
            if (item.getId() == customerId) {
                customer = item;
                break;
            }
        }

        if (customer == null) {
            Toast.makeText(
                    this,
                    "Customer not found",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        displayCustomer();
        loadPolicies();
        setupListeners();
    }

    private void displayCustomer() {
        if (customer == null) {
            return;
        }

        tvDetailsName.setText(
                getValueOrDefault(customer.getName(), "Unnamed Customer")
        );

        tvDetailsMobile.setText(
                "Mobile: " +
                        getValueOrDefault(customer.getMobile(), "Not provided")
        );

        tvDetailsEmail.setText(
                "Email: " +
                        getValueOrDefault(customer.getEmail(), "Not provided")
        );

        tvDetailsAddress.setText(
                "Address: " +
                        getValueOrDefault(customer.getAddress(), "Not provided")
        );

        tvDetailsNotes.setText(
                "Notes: " +
                        getValueOrDefault(customer.getNotes(), "No notes")
        );
    }

    private void loadPolicies() {
        if (customer == null) {
            return;
        }

        List<Policy> policies =
                policyRepository.getPoliciesByCustomer(customer.getId());

        policyList.clear();
        policyList.addAll(policies);

        policyAdapter.notifyDataSetChanged();

        if (policyList.isEmpty()) {
            tvNoPolicies.setVisibility(View.VISIBLE);
            recyclerPolicies.setVisibility(View.GONE);
        } else {
            tvNoPolicies.setVisibility(View.GONE);
            recyclerPolicies.setVisibility(View.VISIBLE);
        }
    }

    private void setupListeners() {
        btnAddPolicy.setOnClickListener(v -> {
            if (customer == null) {
                return;
            }

            Intent intent = new Intent(
                    CustomerDetailsActivity.this,
                    AddPolicyActivity.class
            );

            intent.putExtra(
                    AddPolicyActivity.EXTRA_CUSTOMER_ID,
                    customer.getId()
            );

            intent.putExtra(
                    AddPolicyActivity.EXTRA_CUSTOMER_NAME,
                    customer.getName()
            );

            startActivity(intent);
        });

        btnCallCustomer.setOnClickListener(v -> callCustomer());

        btnMessageCustomer.setOnClickListener(v -> messageCustomer());

        btnEditCustomer.setOnClickListener(v -> {
            if (customer == null) {
                return;
            }

            Intent intent = new Intent(
                    CustomerDetailsActivity.this,
                    EditCustomerActivity.class
            );

            // Use the ID of the customer currently displayed.
            intent.putExtra(
                    EXTRA_CUSTOMER_ID,
                    customer.getId()
            );

            startActivity(intent);
        });
    }

    private void callCustomer() {
        if (customer == null) {
            return;
        }

        String mobile = customer.getMobile();

        if (mobile == null || mobile.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Customer phone number is unavailable",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:" + Uri.encode(mobile.trim()))
        );

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Unable to open the phone dialer",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void messageCustomer() {
        if (customer == null) {
            return;
        }

        String mobile = customer.getMobile();

        if (mobile == null || mobile.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Customer phone number is unavailable",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        StringBuilder message = new StringBuilder();

        message.append("Hello ")
                .append(customer.getName())
                .append(", this is a message regarding your insurance policies.");

        if (policyList.isEmpty()) {
            message.append(
                    " Please contact your insurance agent if you need any assistance."
            );
        } else {
            for (Policy policy : policyList) {
                message.append("\n\n")
                        .append(
                                ReminderMessageBuilder.buildPremiumReminder(
                                        customer,
                                        policy
                                )
                        );
            }
        }

        String[] options = {"SMS", "WhatsApp"};

        new AlertDialog.Builder(this)
                .setTitle("Message " + customer.getName())
                .setItems(options, (dialog, which) -> {
                    MessagingService messagingService =
                            new MessagingService(this);

                    boolean opened;

                    if (which == 0) {
                        opened = messagingService.sendSms(
                                mobile.trim(),
                                message.toString()
                        );
                    } else {
                        opened = messagingService.sendWhatsApp(
                                mobile.trim(),
                                message.toString()
                        );
                    }

                    if (!opened) {
                        Toast.makeText(
                                this,
                                "Unable to open the messaging app. Check the phone number and installed apps.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getValueOrDefault(
            String value,
            String defaultValue
    ) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value;
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh customer information after returning from Edit Customer.
        if (customerRepository != null && sessionManager != null) {
            reloadCustomerAfterReturn();
        }
    }

    private void reloadCustomerAfterReturn() {
        long customerId = getIntent().getLongExtra(
                EXTRA_CUSTOMER_ID,
                -1
        );

        long agentId = sessionManager.getAgentId();

        if (customerId == -1 || agentId == -1) {
            return;
        }

        List<Customer> customers =
                customerRepository.getCustomersByAgent(agentId);

        Customer refreshedCustomer = null;

        for (Customer item : customers) {
            if (item.getId() == customerId) {
                refreshedCustomer = item;
                break;
            }
        }

        if (refreshedCustomer == null) {
            return;
        }

        customer = refreshedCustomer;
        displayCustomer();
        loadPolicies();
    }
}
