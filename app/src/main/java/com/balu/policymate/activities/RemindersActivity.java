package com.balu.policymate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.balu.policymate.R;
import com.balu.policymate.adapters.ReminderAdapter;
import com.balu.policymate.models.Reminder;
import com.balu.policymate.notifications.NotificationPermissionHelper;
import com.balu.policymate.notifications.ReminderScheduler;
import com.balu.policymate.repositories.ReminderRepository;
import com.balu.policymate.services.ReminderEngine;
import com.balu.policymate.utils.ReminderStatusHelper;
import com.balu.policymate.utils.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RemindersActivity
        extends AppCompatActivity {

    private RecyclerView recyclerReminders;

    private TextView tvReminderCount;

    private TextView tvNoReminders;

    private ReminderRepository reminderRepository;

    private ReminderEngine reminderEngine;

    private ReminderScheduler reminderScheduler;

    private SessionManager sessionManager;

    private List<Reminder> allReminders =
            new ArrayList<>();

    private static final int FILTER_ALL = 0;

    private static final int FILTER_UPCOMING = 1;

    private static final int FILTER_OVERDUE = 2;

    private static final int FILTER_SENT = 3;

    private int currentFilter =
            FILTER_ALL;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(
                savedInstanceState
        );

        setContentView(
                R.layout.activity_reminders
        );

        recyclerReminders =
                findViewById(
                        R.id.recyclerReminders
                );

        tvReminderCount =
                findViewById(
                        R.id.tvReminderCount
                );

        tvNoReminders =
                findViewById(
                        R.id.tvNoReminders
                );

        reminderRepository =
                new ReminderRepository(this);

        reminderEngine =
                new ReminderEngine(this);

        reminderScheduler =
                new ReminderScheduler(this);

        sessionManager =
                new SessionManager(this);

        recyclerReminders.setLayoutManager(
                new LinearLayoutManager(this)
        );

        NotificationPermissionHelper
                .requestNotificationPermission(
                        this
                );

        findViewById(
                R.id.btnAllReminders
        ).setOnClickListener(v -> {

            currentFilter =
                    FILTER_ALL;

            displayReminders();
        });

        findViewById(
                R.id.btnUpcomingReminders
        ).setOnClickListener(v -> {

            currentFilter =
                    FILTER_UPCOMING;

            displayReminders();
        });

        findViewById(
                R.id.btnOverdueReminders
        ).setOnClickListener(v -> {

            currentFilter =
                    FILTER_OVERDUE;

            displayReminders();
        });

        findViewById(
                R.id.btnSentReminders
        ).setOnClickListener(v -> {

            currentFilter =
                    FILTER_SENT;

            displayReminders();
        });
    }

    @Override
    protected void onResume() {

        super.onResume();

        generateAndLoadReminders();
    }

    private void generateAndLoadReminders() {

        long agentId =
                sessionManager.getAgentId();

        if (agentId == -1) {
            return;
        }

        reminderEngine.generateReminders(
                agentId
        );

        allReminders =
                reminderRepository
                        .getRemindersByAgent(
                                agentId
                        );

        /*
         * Schedule only reminders that have
         * not already been initiated/sent.
         */
        for (Reminder reminder :
                allReminders) {

            if (!ReminderStatusHelper
                    .isInitiatedOrSent(
                            reminder.getStatus()
                    ) && !"Superseded".equalsIgnoreCase(
                            reminder.getStatus()
                    )) {

                reminderScheduler
                        .scheduleReminder(
                                reminder
                        );
            }
        }

        displayReminders();
    }

    private void displayReminders() {

        List<Reminder> filteredList =
                new ArrayList<>();

        for (Reminder reminder :
                allReminders) {

            String status =
                    reminder.getStatus();

            boolean completed =
                    ReminderStatusHelper
                            .isInitiatedOrSent(
                                    status
                            );

            boolean overdue =
                    "Overdue".equalsIgnoreCase(
                            reminder.getReminderType()
                    )
                            || isOverdue(
                            reminder.getReminderDate()
                    );

            if (currentFilter ==
                    FILTER_ALL) {

                if (!"Superseded".equalsIgnoreCase(status)) {
                    filteredList.add(reminder);
                }

            } else if (currentFilter ==
                    FILTER_SENT) {

                /*
                 * "Initiated" is treated as the
                 * successfully initiated/sent
                 * reminder state.
                 */
                if (completed) {

                    filteredList.add(
                            reminder
                    );
                }

            } else if (currentFilter ==
                    FILTER_OVERDUE) {

                if (overdue &&
                        !completed &&
                        !"Superseded".equalsIgnoreCase(status)) {

                    filteredList.add(
                            reminder
                    );
                }

            } else if (currentFilter ==
                    FILTER_UPCOMING) {

                long daysRemaining =
                        getDaysRemaining(reminder.getReminderDate());

                // Upcoming means due today through seven days from today.
                // Keep the existing sent/overdue behavior unchanged.
                if (daysRemaining >= 0
                        && daysRemaining <= 7
                        && !overdue
                        && !completed
                        && !"Superseded".equalsIgnoreCase(status)) {
                    filteredList.add(reminder);
                }
            }
        }

        ReminderAdapter adapter =
                new ReminderAdapter(
                        filteredList
                );

        adapter.setOnSendReminderClickListener(
                (reminderId, policyId) -> {

                    Intent intent =
                            new Intent(
                                    RemindersActivity.this,
                                    SendReminderActivity.class
                            );

                    intent.putExtra(
                            SendReminderActivity
                                    .EXTRA_REMINDER_ID,
                            reminderId
                    );

                    intent.putExtra(
                            SendReminderActivity
                                    .EXTRA_POLICY_ID,
                            policyId
                    );

                    startActivity(
                            intent
                    );
                }
        );

        recyclerReminders.setAdapter(
                adapter
        );

        tvReminderCount.setText(
                filteredList.size()
                        + " reminder"
                        + (
                        filteredList.size() == 1
                                ? ""
                                : "s"
                )
        );

        if (filteredList.isEmpty()) {

            tvNoReminders.setVisibility(
                    View.VISIBLE
            );

            recyclerReminders.setVisibility(
                    View.GONE
            );

        } else {

            tvNoReminders.setVisibility(
                    View.GONE
            );

            recyclerReminders.setVisibility(
                    View.VISIBLE
            );
        }
    }

    private long getDaysRemaining(String dueDate) {
        if (dueDate == null || dueDate.trim().isEmpty()) {
            return Long.MIN_VALUE;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        sdf.setLenient(false);
        try {
            Date date = sdf.parse(dueDate);
            if (date == null) return Long.MIN_VALUE;
            Calendar due = Calendar.getInstance();
            due.setTime(date);
            clearTime(due);
            Calendar today = Calendar.getInstance();
            clearTime(today);
            return (due.getTimeInMillis() - today.getTimeInMillis()) / (24 * 60 * 60 * 1000L);
        } catch (ParseException e) {
            return Long.MIN_VALUE;
        }
    }

    private boolean isOverdue(
            String reminderDate
    ) {

        if (reminderDate == null
                || reminderDate.trim().isEmpty()) {

            return false;
        }

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        sdf.setLenient(false);

        try {

            Date date =
                    sdf.parse(
                            reminderDate
                    );

            if (date == null) {
                return false;
            }

            Calendar reminderCalendar =
                    Calendar.getInstance();

            reminderCalendar.setTime(
                    date
            );

            Calendar today =
                    Calendar.getInstance();

            clearTime(today);

            clearTime(
                    reminderCalendar
            );

            return reminderCalendar.before(
                    today
            );

        } catch (ParseException e) {

            return false;
        }
    }

    private void clearTime(
            Calendar calendar
    ) {

        calendar.set(
                Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                Calendar.MINUTE,
                0
        );

        calendar.set(
                Calendar.SECOND,
                0
        );

        calendar.set(
                Calendar.MILLISECOND,
                0
        );
    }
}