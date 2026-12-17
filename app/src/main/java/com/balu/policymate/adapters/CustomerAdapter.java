package com.balu.policymate.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.activities.CustomerDetailsActivity;
import com.balu.policymate.models.Customer;

import java.util.List;

public class CustomerAdapter
        extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    private final List<Customer> customerList;

    public CustomerAdapter(List<Customer> customerList) {
        this.customerList = customerList;
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(
                parent.getContext()
        ).inflate(
                R.layout.item_customer,
                parent,
                false
        );

        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CustomerViewHolder holder,
            int position
    ) {

        Customer customer =
                customerList.get(position);

        holder.tvCustomerName.setText(
                customer.getName()
        );

        holder.tvCustomerMobile.setText(
                customer.getMobile()
        );

        String email = customer.getEmail();

        if (email == null || email.isEmpty()) {

            holder.tvCustomerEmail.setVisibility(
                    View.GONE
            );

        } else {

            holder.tvCustomerEmail.setVisibility(
                    View.VISIBLE
            );

            holder.tvCustomerEmail.setText(email);
        }

        /*
         * Open Customer Details when
         * the customer card is tapped.
         */
        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    CustomerDetailsActivity.class
            );

            intent.putExtra(
                    CustomerDetailsActivity.EXTRA_CUSTOMER_ID,
                    customer.getId()
            );

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return customerList.size();
    }

    static class CustomerViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvCustomerName;
        TextView tvCustomerMobile;
        TextView tvCustomerEmail;

        public CustomerViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvCustomerName =
                    itemView.findViewById(
                            R.id.tvCustomerName
                    );

            tvCustomerMobile =
                    itemView.findViewById(
                            R.id.tvCustomerMobile
                    );

            tvCustomerEmail =
                    itemView.findViewById(
                            R.id.tvCustomerEmail
                    );
        }
    }
}