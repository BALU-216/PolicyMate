package com.balu.policymate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.models.Payment;

import java.util.List;
import java.util.Locale;

public class PaymentAdapter
        extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private final List<Payment> paymentList;

    public PaymentAdapter(List<Payment> paymentList) {
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(
                parent.getContext()
        ).inflate(
                R.layout.item_payment,
                parent,
                false
        );

        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PaymentViewHolder holder,
            int position
    ) {

        Payment payment =
                paymentList.get(position);

        holder.tvPaymentAmount.setText(
                String.format(
                        Locale.getDefault(),
                        "₹%.2f",
                        payment.getAmount()
                )
        );

        holder.tvPaymentDate.setText(
                "Payment Date: " +
                        payment.getPaymentDate()
        );

        holder.tvPaymentMode.setText(
                "Payment Mode: " +
                        payment.getPaymentMode()
        );

        String notes = payment.getNotes();

        if (notes == null || notes.isEmpty()) {

            holder.tvPaymentNotes.setVisibility(
                    View.GONE
            );

        } else {

            holder.tvPaymentNotes.setVisibility(
                    View.VISIBLE
            );

            holder.tvPaymentNotes.setText(
                    "Notes: " + notes
            );
        }
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    static class PaymentViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvPaymentAmount;
        TextView tvPaymentDate;
        TextView tvPaymentMode;
        TextView tvPaymentNotes;

        public PaymentViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvPaymentAmount =
                    itemView.findViewById(
                            R.id.tvPaymentAmount
                    );

            tvPaymentDate =
                    itemView.findViewById(
                            R.id.tvPaymentDate
                    );

            tvPaymentMode =
                    itemView.findViewById(
                            R.id.tvPaymentMode
                    );

            tvPaymentNotes =
                    itemView.findViewById(
                            R.id.tvPaymentNotes
                    );
        }
    }
}