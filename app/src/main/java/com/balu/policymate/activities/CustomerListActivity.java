package com.balu.policymate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.adapters.CustomerAdapter;
import com.balu.policymate.models.Customer;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CustomerListActivity extends AppCompatActivity {

    private RecyclerView recyclerCustomers;
    private TextInputEditText etSearchCustomer;
    private MaterialButton btnAddCustomer;

    private CustomerRepository customerRepository;
    private SessionManager sessionManager;

    private final List<Customer> customerList = new ArrayList<>();
    private CustomerAdapter customerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_customer_list);

        customerRepository = new CustomerRepository(this);
        sessionManager = new SessionManager(this);

        initializeViews();
        setupRecyclerView();
        setupListeners();
        loadCustomers();
    }

    private void initializeViews() {

        recyclerCustomers =
                findViewById(R.id.recyclerCustomers);

        etSearchCustomer =
                findViewById(R.id.etSearchCustomer);

        btnAddCustomer =
                findViewById(R.id.btnAddCustomer);
    }

    private void setupRecyclerView() {

        customerAdapter =
                new CustomerAdapter(customerList);

        recyclerCustomers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerCustomers.setAdapter(
                customerAdapter
        );
    }

    private void setupListeners() {

        btnAddCustomer.setOnClickListener(v -> {

            Intent intent = new Intent(
                    CustomerListActivity.this,
                    AddCustomerActivity.class
            );

            startActivity(intent);
        });

        etSearchCustomer.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after
                    ) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count
                    ) {

                        filterCustomers(
                                s.toString()
                        );
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s
                    ) {
                    }
                }
        );
    }

    private void loadCustomers() {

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

        List<Customer> customers =
                customerRepository
                        .getCustomersByAgent(agentId);

        customerList.clear();
        customerList.addAll(customers);

        customerAdapter.notifyDataSetChanged();
    }

    private void filterCustomers(String query) {

        long agentId =
                sessionManager.getAgentId();

        List<Customer> allCustomers =
                customerRepository
                        .getCustomersByAgent(agentId);

        customerList.clear();

        String searchText =
                query.trim().toLowerCase();

        for (Customer customer : allCustomers) {

            String name =
                    customer.getName() == null
                            ? ""
                            : customer.getName().toLowerCase();

            String mobile =
                    customer.getMobile() == null
                            ? ""
                            : customer.getMobile().toLowerCase();

            String email =
                    customer.getEmail() == null
                            ? ""
                            : customer.getEmail().toLowerCase();

            if (name.contains(searchText)
                    || mobile.contains(searchText)
                    || email.contains(searchText)) {

                customerList.add(customer);
            }
        }

        customerAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (customerRepository != null) {
            loadCustomers();
        }
    }
}