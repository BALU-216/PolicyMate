package com.balu.policymate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.models.Reminder;
import com.balu.policymate.utils.ReminderStatusHelper;
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderAdapter
        extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private final List<Reminder> reminderList;

    private OnSendReminderClickListener
            onSendReminderClickListener;

    public ReminderAdapter(
            List<Reminder> reminderList
    ) {

        this.reminderList =
                reminderList;
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(
                        parent.getContext()
                ).inflate(
                        R.layout.item_reminder,
                        parent,
                        false
                );

        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ReminderViewHolder holder,
            int position
    ) {

        Reminder reminder =
                reminderList.get(position);

        holder.tvReminderPolicy.setText(
                "Policy ID: "
                        + reminder.getPolicyId()
        );

        holder.tvReminderDate.setText(
                "Reminder Date: "
                        + reminder.getReminderDate()
        );

        holder.tvReminderType.setText(
                "Type: " + getCurrentCountdownLabel(reminder)
        );

        holder.tvReminderChannel.setText(
                "Channel: "
                        + safeChannel(
                        reminder.getChannel()
                )
        );

        String status =
                reminder.getStatus();

        holder.tvReminderStatus.setText(
                "Status: "
                        + safeStatus(status)
        );

        /*
         * If the reminder has already been
         * initiated/sent, prevent another
         * accidental send.
         */
        if (ReminderStatusHelper
                .isInitiatedOrSent(status)) {

            holder.btnSendReminder.setText(
                    "Reminder Initiated"
            );

            holder.btnSendReminder.setEnabled(
                    false
            );

        } else {

            holder.btnSendReminder.setText(
                    "Send Reminder"
            );

            holder.btnSendReminder.setEnabled(
                    true
            );

            holder.btnSendReminder.setOnClickListener(
                    v -> {

                        if (onSendReminderClickListener
                                != null) {

                            onSendReminderClickListener
                                    .onSendReminderClick(
                                            reminder.getId(),
                                            reminder.getPolicyId()
                                    );
                        }
                    }
            );
        }
    }

    /** Show a live countdown even when an earlier reminder was sent. */
    private String getCurrentCountdownLabel(Reminder reminder) {
        String dueDate = reminder.getReminderDate();
        if (dueDate == null || dueDate.trim().isEmpty()) return reminder.getReminderType();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        format.setLenient(false);
        try {
            Date parsed = format.parse(dueDate);
            if (parsed == null) return reminder.getReminderType();
            Calendar due = Calendar.getInstance();
            due.setTime(parsed);
            clearTime(due);
            Calendar today = Calendar.getInstance();
            clearTime(today);
            long days = (due.getTimeInMillis() - today.getTimeInMillis()) / (24 * 60 * 60 * 1000L);
            if (days > 0) return days + (days == 1 ? " Day Before" : " Days Before");
            if (days == 0) return "Due Today";
            return reminder.getReminderType();
        } catch (ParseException e) {
            return reminder.getReminderType();
        }
    }

    private void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    @Override
    public int getItemCount() {

        return reminderList.size();
    }

    public void setOnSendReminderClickListener(
            OnSendReminderClickListener listener
    ) {

        this.onSendReminderClickListener =
                listener;
    }

    private String safeStatus(
            String status
    ) {

        if (status == null ||
                status.trim().isEmpty()) {

            return "Unknown";
        }

        return status;
    }

    private String safeChannel(
            String channel
    ) {

        if (channel == null ||
                channel.trim().isEmpty()) {

            return "Not selected";
        }

        return channel;
    }

    public interface OnSendReminderClickListener {

        void onSendReminderClick(
                long reminderId,
                long policyId
        );
    }

    static class ReminderViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvReminderPolicy;

        TextView tvReminderDate;

        TextView tvReminderType;

        TextView tvReminderChannel;

        TextView tvReminderStatus;

        MaterialButton btnSendReminder;

        public ReminderViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            tvReminderPolicy =
                    itemView.findViewById(
                            R.id.tvReminderPolicy
                    );

            tvReminderDate =
                    itemView.findViewById(
                            R.id.tvReminderDate
                    );

            tvReminderType =
                    itemView.findViewById(
                            R.id.tvReminderType
                    );

            tvReminderChannel =
                    itemView.findViewById(
                            R.id.tvReminderChannel
                    );

            tvReminderStatus =
                    itemView.findViewById(
                            R.id.tvReminderStatus
                    );

            btnSendReminder =
                    itemView.findViewById(
                            R.id.btnSendReminder
                    );
        }
    }
}