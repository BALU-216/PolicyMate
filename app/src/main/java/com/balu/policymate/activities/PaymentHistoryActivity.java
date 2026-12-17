package com.balu.policymate.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.adapters.PaymentAdapter;
import com.balu.policymate.models.Payment;
import com.balu.policymate.repositories.PaymentRepository;

import java.util.ArrayList;
import java.util.List;

public class PaymentHistoryActivity extends AppCompatActivity {

    public static final String EXTRA_POLICY_ID =
            "policy_id";

    public static final String EXTRA_POLICY_NUMBER =
            "policy_number";

    private TextView tvPaymentHistoryPolicy;

    private RecyclerView recyclerPayments;

    private PaymentRepository paymentRepository;

    private final List<Payment> paymentList =
            new ArrayList<>();

    private PaymentAdapter paymentAdapter;

    private long policyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_payment_history
        );

        paymentRepository =
                new PaymentRepository(this);

        policyId =
                getIntent().getLongExtra(
                        EXTRA_POLICY_ID,
                        -1
                );

        initializeViews();

        setupRecyclerView();

        loadPolicyName();

        loadPayments();
    }

    private void initializeViews() {

        tvPaymentHistoryPolicy =
                findViewById(
                        R.id.tvPaymentHistoryPolicy
                );

        recyclerPayments =
                findViewById(
                        R.id.recyclerPayments
                );
    }

    private void setupRecyclerView() {

        paymentAdapter =
                new PaymentAdapter(paymentList);

        recyclerPayments.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerPayments.setAdapter(
                paymentAdapter
        );
    }

    private void loadPolicyName() {

        String policyNumber =
                getIntent().getStringExtra(
                        EXTRA_POLICY_NUMBER
                );

        if (policyNumber == null
                || policyNumber.isEmpty()) {

            policyNumber = "Policy";
        }

        tvPaymentHistoryPolicy.setText(
                "Policy: " + policyNumber
        );
    }

    private void loadPayments() {

        if (policyId == -1) {

            Toast.makeText(
                    this,
                    "Invalid policy",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        List<Payment> payments =
                paymentRepository
                        .getPaymentsByPolicy(
                                policyId
                        );

        paymentList.clear();

        paymentList.addAll(payments);

        paymentAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (paymentRepository != null
                && policyId != -1) {

            loadPayments();
        }
    }
}