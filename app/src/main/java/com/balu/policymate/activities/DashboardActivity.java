package com.balu.policymate.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.repositories.DashboardRepository;
import com.balu.policymate.repositories.CollectionTargetRepository;
import com.balu.policymate.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    // ============================================================
    // DASHBOARD VIEWS
    // ============================================================

    private TextView tvWelcome;

    private TextView tvTotalCustomers;
    private TextView tvDuesThisWeek;
    private TextView tvOverdue;
    private TextView tvCollected;
    private TextView tvCollectionTarget;
    private TextView tvTargetCollected;
    private TextView tvTargetRemaining;
    private ProgressBar progressCollectionTarget;
    private MaterialButton btnSetCollectionTarget;

    private TextView tvViewAllReminders;

    private MaterialCardView cardFollowUps;
    private MaterialCardView cardReminderKpi;

    // ============================================================
    // BOTTOM NAVIGATION
    // ============================================================

    private View btnDashboard;
    private View btnCustomers;
    private View btnReminders;
    private View btnAdd;
    private View btnProfile;

    // ============================================================
    // SERVICES / REPOSITORIES
    // ============================================================

    private SessionManager sessionManager;
    private DashboardRepository dashboardRepository;
    private CollectionTargetRepository collectionTargetRepository;

    // ============================================================
    // ACTIVITY LIFECYCLE
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dashboard);

        sessionManager =
                new SessionManager(this);

        dashboardRepository =
                new DashboardRepository(this);
        collectionTargetRepository =
                new CollectionTargetRepository(this);

        initializeViews();

        loadAgentDetails();

        setupListeners();

        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();

        /*
         * Refresh dashboard whenever the user comes back.
         *
         * Example:
         *
         * Dashboard
         *     ↓
         * Add Customer
         *     ↓
         * Save
         *     ↓
         * Back to Dashboard
         *
         * The dashboard will reload the latest values.
         */

        if (sessionManager != null) {

            loadAgentDetails();

            loadDashboardData();
        }
    }

    // ============================================================
    // INITIALIZE VIEWS
    // ============================================================

    private void initializeViews() {

        // --------------------------------------------------------
        // HEADER
        // --------------------------------------------------------

        tvWelcome =
                findViewById(
                        R.id.tvWelcome
                );

        // --------------------------------------------------------
        // KPI CARDS
        // --------------------------------------------------------

        tvTotalCustomers =
                findViewById(
                        R.id.tvTotalCustomers
                );

        tvDuesThisWeek =
                findViewById(
                        R.id.tvDuesThisWeek
                );

        tvOverdue =
                findViewById(
                        R.id.tvOverdue
                );

        tvCollected =
                findViewById(
                        R.id.tvCollected
                );
        tvCollectionTarget = findViewById(R.id.tvCollectionTarget);
        tvTargetCollected = findViewById(R.id.tvTargetCollected);
        tvTargetRemaining = findViewById(R.id.tvTargetRemaining);
        progressCollectionTarget = findViewById(R.id.progressCollectionTarget);
        btnSetCollectionTarget = findViewById(R.id.btnSetCollectionTarget);
        if (btnSetCollectionTarget != null) {
            btnSetCollectionTarget.setOnClickListener(v -> showSetTargetDialog());
        }

        cardReminderKpi =
                findViewById(
                        R.id.cardReminderKpi
                );

        // --------------------------------------------------------
        // FOLLOW-UPS
        // --------------------------------------------------------

        tvViewAllReminders =
                findViewById(
                        R.id.tvViewAllReminders
                );

        cardFollowUps =
                findViewById(
                        R.id.cardFollowUps
                );

        // --------------------------------------------------------
        // FIXED BOTTOM NAVIGATION
        // --------------------------------------------------------

        btnDashboard =
                findViewById(
                        R.id.btnDashboard
                );

        btnCustomers =
                findViewById(
                        R.id.btnCustomers
                );

        btnReminders =
                findViewById(
                        R.id.btnReminders
                );

        btnAdd =
                findViewById(
                        R.id.btnAdd
                );

        btnProfile =
                findViewById(
                        R.id.btnProfile
                );
    }

    // ============================================================
    // LOAD AGENT DETAILS
    // ============================================================

    private void loadAgentDetails() {

        if (tvWelcome == null) {
            return;
        }

        String agentName =
                sessionManager.getAgentName();

        if (agentName == null
                || agentName.trim().isEmpty()) {

            agentName = "Agent";
        }

        tvWelcome.setText(
                "Welcome, " + agentName
        );
    }

    // ============================================================
    // LOAD DASHBOARD DATA
    // ============================================================

    private void loadDashboardData() {

        long agentId =
                sessionManager.getAgentId();

        /*
         * No active account.
         */

        if (agentId == -1) {
            return;
        }

        // --------------------------------------------------------
        // TOTAL CUSTOMERS
        // --------------------------------------------------------

        int totalCustomers =
                dashboardRepository
                        .getTotalCustomers(
                                agentId
                        );

        // --------------------------------------------------------
        // PREMIUM DUE THIS WEEK
        // --------------------------------------------------------

        double duesThisWeek =
                dashboardRepository
                        .getDuesThisWeek(
                                agentId
                        );

        // --------------------------------------------------------
        // OVERDUE PREMIUM
        // --------------------------------------------------------

        double overdue =
                dashboardRepository
                        .getOverdueAmount(
                                agentId
                        );

        // --------------------------------------------------------
        // COLLECTION THIS MONTH
        // --------------------------------------------------------

        double collected =
                dashboardRepository
                        .getCollectedThisMonth(
                                agentId
                        );

        // --------------------------------------------------------
        // UPDATE KPI VALUES
        // --------------------------------------------------------

        if (tvTotalCustomers != null) {

            tvTotalCustomers.setText(
                    String.valueOf(
                            totalCustomers
                    )
            );
        }

        if (tvDuesThisWeek != null) {

            tvDuesThisWeek.setText(
                    formatCurrency(
                            duesThisWeek
                    )
            );
        }

        if (tvOverdue != null) {

            tvOverdue.setText(
                    formatCurrency(
                            overdue
                    )
            );
        }

        if (tvCollected != null) {

            tvCollected.setText(
                    formatCurrency(
                            collected
                    )
            );
        }

        // --------------------------------------------------------
        // MONTHLY COLLECTION TARGET
        // --------------------------------------------------------
        if (collectionTargetRepository != null) {
            double target = collectionTargetRepository.getCurrentMonthlyTarget(agentId);
            double actual = collectionTargetRepository.getCurrentMonthCollection(agentId);
            double remaining = Math.max(0.0, target - actual);
            double percentage = target > 0 ? (actual / target) * 100.0 : 0.0;

            if (tvCollectionTarget != null) {
                tvCollectionTarget.setText(target > 0
                        ? "Monthly target: " + formatCurrency(target)
                        : "Monthly target: Not set");
            }
            if (tvTargetCollected != null) {
                tvTargetCollected.setText("Collected this month: " + formatCurrency(actual));
            }
            if (tvTargetRemaining != null) {
                tvTargetRemaining.setText("Remaining: " + formatCurrency(remaining)
                        + " · Achievement: " + String.format(Locale.getDefault(), "%.1f%%", percentage));
            }
            if (progressCollectionTarget != null) {
                progressCollectionTarget.setProgress((int) Math.min(100, Math.max(0, Math.round(percentage))));
            }
        }

        // --------------------------------------------------------
        // FOLLOW-UP DATA
        // --------------------------------------------------------

        loadFollowUps(agentId);
    }

    // ============================================================
    // LOAD TODAY'S FOLLOW-UPS
    // ============================================================

    private void loadFollowUps(
            long agentId
    ) {

        if (cardFollowUps == null) {
            return;
        }

        /*
         * The new XML uses cardFollowUps itself
         * as the dynamic content container.
         */

        cardFollowUps.removeAllViews();

        List<DashboardRepository.FollowUpItem> followUps =
                dashboardRepository
                        .getUpcomingFollowUps(
                                agentId,
                                3
                        );

        if (followUps == null
                || followUps.isEmpty()) {

            showEmptyFollowUps();

            return;
        }

        for (
                DashboardRepository.FollowUpItem item
                : followUps
        ) {

            addFollowUpCard(
                    item
            );
        }
    }

    // ============================================================
    // EMPTY FOLLOW-UP STATE
    // ============================================================

    private void showEmptyFollowUps() {

        LinearLayout content =
                new LinearLayout(this);

        content.setOrientation(
                LinearLayout.VERTICAL
        );

        content.setGravity(
                Gravity.CENTER
        );

        content.setPadding(
                dp(16),
                dp(18),
                dp(16),
                dp(18)
        );

        // --------------------------------------------------------
        // TITLE
        // --------------------------------------------------------

        TextView title =
                new TextView(this);

        title.setText(
                "You're all caught up"
        );

        title.setTextColor(
                Color.parseColor(
                        "#15151A"
                )
        );

        title.setTextSize(
                16
        );

        title.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        title.setGravity(
                Gravity.CENTER
        );

        // --------------------------------------------------------
        // DESCRIPTION
        // --------------------------------------------------------

        TextView message =
                new TextView(this);

        message.setText(
                "No upcoming premium follow-ups found."
        );

        message.setTextColor(
                Color.parseColor(
                        "#666670"
                )
        );

        message.setTextSize(
                13
        );

        message.setGravity(
                Gravity.CENTER
        );

        LinearLayout.LayoutParams messageParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        messageParams.setMargins(
                0,
                dp(5),
                0,
                0
        );

        message.setLayoutParams(
                messageParams
        );

        // --------------------------------------------------------
        // VIEW REMINDERS BUTTON
        // --------------------------------------------------------

        MaterialButton button =
                new MaterialButton(this);

        button.setText(
                "VIEW REMINDERS"
        );

        button.setTextSize(
                12
        );

        button.setTextColor(
                Color.WHITE
        );

        button.setAllCaps(
                false
        );

        button.setCornerRadius(
                dp(14)
        );

        button.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.parseColor(
                                "#5B35D5"
                        )
                )
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        dp(44)
                );

        buttonParams.setMargins(
                0,
                dp(12),
                0,
                0
        );

        button.setLayoutParams(
                buttonParams
        );

        button.setOnClickListener(
                v -> openReminders()
        );

        // --------------------------------------------------------
        // ADD TO CONTAINER
        // --------------------------------------------------------

        content.addView(
                title
        );

        content.addView(
                message
        );

        content.addView(
                button
        );

        cardFollowUps.addView(
                content
        );
    }

    // ============================================================
    // ADD FOLLOW-UP CARD
    // ============================================================

    private void addFollowUpCard(
            DashboardRepository.FollowUpItem item
    ) {

        MaterialCardView card =
                new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                dp(10),
                dp(8),
                dp(10),
                dp(2)
        );

        card.setLayoutParams(
                cardParams
        );

        card.setRadius(
                dp(15)
        );

        card.setCardElevation(
                dp(1)
        );

        card.setStrokeWidth(
                dp(1)
        );

        card.setStrokeColor(
                Color.parseColor(
                        "#E2E2E8"
                )
        );

        card.setCardBackgroundColor(
                Color.WHITE
        );

        // ========================================================
        // CONTENT
        // ========================================================

        LinearLayout content =
                new LinearLayout(this);

        content.setOrientation(
                LinearLayout.HORIZONTAL
        );

        content.setGravity(
                Gravity.CENTER_VERTICAL
        );

        content.setPadding(
                dp(13),
                dp(11),
                dp(13),
                dp(11)
        );

        // ========================================================
        // CUSTOMER INITIALS
        // ========================================================

        TextView initials =
                new TextView(this);

        initials.setText(
                getInitials(
                        item.customerName
                )
        );

        initials.setTextColor(
                Color.parseColor(
                        "#5B35D5"
                )
        );

        initials.setTextSize(
                12
        );

        initials.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        initials.setGravity(
                Gravity.CENTER
        );

        GradientDrawable initialsBackground =
                new GradientDrawable();

        initialsBackground.setShape(
                GradientDrawable.OVAL
        );

        initialsBackground.setColor(
                Color.parseColor(
                        "#EEE8FF"
                )
        );

        initials.setBackground(
                initialsBackground
        );

        LinearLayout.LayoutParams initialsParams =
                new LinearLayout.LayoutParams(
                        dp(42),
                        dp(42)
                );

        initials.setLayoutParams(
                initialsParams
        );

        // ========================================================
        // CUSTOMER DETAILS
        // ========================================================

        LinearLayout details =
                new LinearLayout(this);

        details.setOrientation(
                LinearLayout.VERTICAL
        );

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        detailsParams.setMargins(
                dp(10),
                0,
                dp(8),
                0
        );

        details.setLayoutParams(
                detailsParams
        );

        // --------------------------------------------------------
        // NAME
        // --------------------------------------------------------

        TextView customerName =
                new TextView(this);

        customerName.setText(
                item.customerName
        );

        customerName.setTextColor(
                Color.parseColor(
                        "#15151A"
                )
        );

        customerName.setTextSize(
                14
        );

        customerName.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        // --------------------------------------------------------
        // POLICY
        // --------------------------------------------------------

        TextView policy =
                new TextView(this);

        policy.setText(
                "Policy #" +
                        item.policyNumber
        );

        policy.setTextColor(
                Color.parseColor(
                        "#666670"
                )
        );

        policy.setTextSize(
                11
        );

        LinearLayout.LayoutParams policyParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        policyParams.setMargins(
                0,
                dp(2),
                0,
                0
        );

        policy.setLayoutParams(
                policyParams
        );

        // --------------------------------------------------------
        // DUE
        // --------------------------------------------------------

        TextView due =
                new TextView(this);

        due.setText(
                getDueText(
                        item.nextDueDate
                )
        );

        due.setTextColor(
                getDueColor(
                        item.nextDueDate
                )
        );

        due.setTextSize(
                11
        );

        due.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        LinearLayout.LayoutParams dueParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        dueParams.setMargins(
                0,
                dp(2),
                0,
                0
        );

        due.setLayoutParams(
                dueParams
        );

        details.addView(
                customerName
        );

        details.addView(
                policy
        );

        details.addView(
                due
        );

        // ========================================================
        // PREMIUM
        // ========================================================

        TextView premium =
                new TextView(this);

        premium.setText(
                formatCurrency(
                        item.premiumAmount
                )
        );

        premium.setTextColor(
                Color.parseColor(
                        "#15151A"
                )
        );

        premium.setTextSize(
                13
        );

        premium.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
        );

        premium.setGravity(
                Gravity.CENTER_VERTICAL
        );

        // ========================================================
        // BUILD
        // ========================================================

        content.addView(
                initials
        );

        content.addView(
                details
        );

        content.addView(
                premium
        );

        card.addView(
                content
        );

        // ========================================================
        // OPEN CUSTOMER DETAILS
        // ========================================================

        card.setClickable(
                true
        );

        card.setFocusable(
                true
        );

        card.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    DashboardActivity.this,
                                    CustomerDetailsActivity.class
                            );

                    intent.putExtra(
                            CustomerDetailsActivity.EXTRA_CUSTOMER_ID,
                            item.customerId
                    );

                    startActivity(
                            intent
                    );
                }
        );

        cardFollowUps.addView(
                card
        );
    }

    // ============================================================
    // CUSTOMER INITIALS
    // ============================================================

    private String getInitials(
            String name
    ) {

        if (name == null
                || name.trim().isEmpty()) {

            return "?";
        }

        String[] parts =
                name.trim().split(
                        "\\s+"
                );

        if (parts.length == 1) {

            return parts[0]
                    .substring(
                            0,
                            1
                    )
                    .toUpperCase(
                            Locale.getDefault()
                    );
        }

        return (
                parts[0].substring(
                        0,
                        1
                )
                        +
                        parts[parts.length - 1]
                                .substring(
                                        0,
                                        1
                                )
        ).toUpperCase(
                Locale.getDefault()
        );
    }

    // ============================================================
    // DUE DATE TEXT
    // ============================================================

    private String getDueText(
            String date
    ) {

        if (date == null
                || date.trim().isEmpty()) {

            return "Due date unavailable";
        }

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        try {

            Calendar due =
                    Calendar.getInstance();

            due.setTime(
                    format.parse(date)
            );

            clearTime(
                    due
            );

            Calendar today =
                    Calendar.getInstance();

            clearTime(
                    today
            );

            long difference =
                    due.getTimeInMillis()
                            -
                            today.getTimeInMillis();

            long days =
                    difference
                            /
                            (
                                    24L
                                            * 60L
                                            * 60L
                                            * 1000L
                            );

            if (days < 0) {

                return "Overdue";
            }

            if (days == 0) {

                return "Due today";
            }

            if (days == 1) {

                return "Due tomorrow";
            }

            return "Due in "
                    + days
                    + " days";

        } catch (ParseException e) {

            return "Due " + date;
        }
    }

    // ============================================================
    // DUE COLOR
    // ============================================================

    private int getDueColor(
            String date
    ) {

        if (date == null
                || date.trim().isEmpty()) {

            return Color.parseColor(
                    "#666670"
            );
        }

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                );

        try {

            Calendar due =
                    Calendar.getInstance();

            due.setTime(
                    format.parse(date)
            );

            clearTime(
                    due
            );

            Calendar today =
                    Calendar.getInstance();

            clearTime(
                    today
            );

            long difference =
                    due.getTimeInMillis()
                            -
                            today.getTimeInMillis();

            long days =
                    difference
                            /
                            (
                                    24L
                                            * 60L
                                            * 60L
                                            * 1000L
                            );

            if (days < 0) {

                return Color.parseColor(
                        "#C62828"
                );
            }

            if (days <= 2) {

                return Color.parseColor(
                        "#C77A00"
                );
            }

            return Color.parseColor(
                    "#18864B"
            );

        } catch (ParseException e) {

            return Color.parseColor(
                    "#666670"
            );
        }
    }

    // ============================================================
    // CLEAR TIME
    // ============================================================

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

    // ============================================================
    // NAVIGATION LISTENERS
    // ============================================================

    private void setupListeners() {

        // ========================================================
        // DASHBOARD
        // ========================================================

        if (btnDashboard != null) {

            btnDashboard.setOnClickListener(
                    v -> {

                        /*
                         * Already on Dashboard.
                         *
                         * Bring the dashboard back to the top.
                         */

                        ScrollView scrollView =
                                findViewById(
                                        R.id.dashboardScroll
                                );

                        if (scrollView != null) {

                            scrollView.smoothScrollTo(
                                    0,
                                    0
                            );
                        }
                    }
            );
        }

        // ========================================================
        // CUSTOMERS
        // ========================================================

        if (btnCustomers != null) {

            btnCustomers.setOnClickListener(
                    v -> {

                        Intent intent =
                                new Intent(
                                        DashboardActivity.this,
                                        CustomerListActivity.class
                                );

                        startActivity(
                                intent
                        );
                    }
            );
        }

        // ========================================================
        // REMINDERS
        // ========================================================

        if (btnReminders != null) {

            btnReminders.setOnClickListener(
                    v -> openReminders()
            );
        }

        // ========================================================
        // CENTER +
        // ========================================================

        if (btnAdd != null) {

            btnAdd.setOnClickListener(
                    v -> {

                        Intent intent =
                                new Intent(
                                        DashboardActivity.this,
                                        AddCustomerActivity.class
                                );

                        startActivity(
                                intent
                        );
                    }
            );
        }

        // ========================================================
        // PROFILE
        // ========================================================

        if (btnProfile != null) {

            btnProfile.setOnClickListener(
                    v -> {

                        Intent intent =
                                new Intent(
                                        DashboardActivity.this,
                                        ProfileActivity.class
                                );

                        startActivity(
                                intent
                        );
                    }
            );
        }

        // ========================================================
        // REMINDER KPI
        // ========================================================

        if (cardReminderKpi != null) {

            cardReminderKpi.setOnClickListener(
                    v -> openReminders()
            );
        }

        // ========================================================
        // VIEW ALL REMINDERS
        // ========================================================

        if (tvViewAllReminders != null) {

            tvViewAllReminders.setOnClickListener(
                    v -> openReminders()
            );
        }
    }

    // ============================================================
    // OPEN REMINDERS
    // ============================================================

    private void openReminders() {

        Intent intent =
                new Intent(
                        DashboardActivity.this,
                        RemindersActivity.class
                );

        startActivity(
                intent
        );
    }

    private void showSetTargetDialog() {
        long agentId = sessionManager.getAgentId();
        if (agentId <= 0) {
            return;
        }

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter monthly target amount");
        input.setSingleLine(true);
        input.setTextSize(16);
        input.setPadding(dp(16), dp(12), dp(16), dp(12));

        double currentTarget = collectionTargetRepository.getCurrentMonthlyTarget(agentId);
        if (currentTarget > 0) {
            input.setText(String.format(Locale.US, "%.2f", currentTarget));
            input.setSelection(input.getText().length());
        }

        new AlertDialog.Builder(this)
                .setTitle("Set monthly collection target")
                .setMessage("Enter a target for the current month. Use 0 to clear it.")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String raw = input.getText() == null ? "" : input.getText().toString().trim();
                    if (raw.isEmpty()) {
                        android.widget.Toast.makeText(this, "Enter a target amount", android.widget.Toast.LENGTH_LONG).show();
                        return;
                    }
                    try {
                        double amount = Double.parseDouble(raw);
                        if (!Double.isFinite(amount) || amount < 0) {
                            throw new NumberFormatException("Invalid amount");
                        }
                        String month = new java.text.SimpleDateFormat("yyyy-MM", Locale.US)
                                .format(new java.util.Date());
                        boolean saved = collectionTargetRepository.setMonthlyTarget(agentId, month, amount);
                        android.widget.Toast.makeText(this,
                                saved ? "Monthly target saved" : "Could not save target",
                                android.widget.Toast.LENGTH_LONG).show();
                        if (saved) {
                            loadDashboardData();
                        }
                    } catch (NumberFormatException e) {
                        android.widget.Toast.makeText(this, "Enter a valid non-negative amount", android.widget.Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    // ============================================================
    // FORMAT CURRENCY
    // ============================================================

    private String formatCurrency(
            double amount
    ) {

        return String.format(
                Locale.getDefault(),
                "₹%.2f",
                amount
        );
    }

    // ============================================================
    // DP
    // ============================================================

    private int dp(
            int value
    ) {

        return Math.round(
                value
                        *
                        getResources()
                                .getDisplayMetrics()
                                .density
        );
    }
}