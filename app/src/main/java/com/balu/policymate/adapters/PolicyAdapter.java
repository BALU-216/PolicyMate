package com.balu.policymate.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.activities.PaymentHistoryActivity;
import com.balu.policymate.activities.PolicyDetailsActivity;
import com.balu.policymate.activities.RecordPaymentActivity;
import com.balu.policymate.models.Policy;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PolicyAdapter
        extends RecyclerView.Adapter<PolicyAdapter.PolicyViewHolder> {

    private final Context context;

    private List<Policy> policies =
            new ArrayList<>();

    public PolicyAdapter(Context context) {
        this.context = context;
    }

    public void setPolicies(List<Policy> policies) {

        if (policies == null) {
            this.policies = new ArrayList<>();
        } else {
            this.policies = policies;
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PolicyViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_policy,
                                parent,
                                false
                        );

        return new PolicyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PolicyViewHolder holder,
            int position
    ) {

        Policy policy =
                policies.get(position);

        holder.tvPolicyNumber.setText(
                safeText(
                        policy.getPolicyNumber()
                )
        );

        holder.tvPolicyType.setText(
                "Type: " +
                        safeText(
                                policy.getPolicyType()
                        )
        );

        holder.tvInsurer.setText(
                "Insurer: " +
                        safeText(
                                policy.getInsurer()
                        )
        );

        holder.tvPremium.setText(
                String.format(
                        Locale.getDefault(),
                        "Premium: ₹%.2f",
                        policy.getPremiumAmount()
                )
        );

        holder.tvNextDueDate.setText(
                "Next Due Date: " +
                        safeText(
                                policy.getNextDueDate()
                        )
        );

        holder.tvStatus.setText(
                "Status: " +
                        safeText(
                                policy.getStatus()
                        )
        );

        // View Policy Details

        holder.btnViewPolicy.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    context,
                                    PolicyDetailsActivity.class
                            );

                    intent.putExtra(
                            "policy_id",
                            policy.getId()
                    );

                    context.startActivity(intent);
                }
        );

        // Record Payment

        holder.btnRecordPayment.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    context,
                                    RecordPaymentActivity.class
                            );

                    intent.putExtra(
                            "policy_id",
                            policy.getId()
                    );

                    context.startActivity(intent);
                }
        );

        // Payment History

        holder.btnPaymentHistory.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    context,
                                    PaymentHistoryActivity.class
                            );

                    intent.putExtra(
                            "policy_id",
                            policy.getId()
                    );

                    context.startActivity(intent);
                }
        );
    }

    @Override
    public int getItemCount() {
        return policies.size();
    }

    private String safeText(String value) {

        if (value == null ||
                value.trim().isEmpty()) {

            return "Not available";
        }

        return value;
    }

    static class PolicyViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvPolicyNumber;
        TextView tvPolicyType;
        TextView tvInsurer;
        TextView tvPremium;
        TextView tvNextDueDate;
        TextView tvStatus;

        MaterialButton btnViewPolicy;
        MaterialButton btnRecordPayment;
        MaterialButton btnPaymentHistory;

        public PolicyViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvPolicyNumber =
                    itemView.findViewById(
                            R.id.tvPolicyNumber
                    );

            tvPolicyType =
                    itemView.findViewById(
                            R.id.tvPolicyType
                    );

            tvInsurer =
                    itemView.findViewById(
                            R.id.tvInsurer
                    );

            tvPremium =
                    itemView.findViewById(
                            R.id.tvPremium
                    );

            tvNextDueDate =
                    itemView.findViewById(
                            R.id.tvNextDueDate
                    );

            tvStatus =
                    itemView.findViewById(
                            R.id.tvStatus
                    );

            btnViewPolicy =
                    itemView.findViewById(
                            R.id.btnViewPolicy
                    );

            btnRecordPayment =
                    itemView.findViewById(
                            R.id.btnRecordPayment
                    );

            btnPaymentHistory =
                    itemView.findViewById(
                            R.id.btnPaymentHistory
                    );
        }
    }
}