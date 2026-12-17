package com.balu.policymate.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.repositories.DashboardRepository;
import com.balu.policymate.utils.SessionManager;
import com.balu.policymate.views.AnalyticsChartView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvTotalCollected;
    private TextView tvOverdueAmount;
    private TextView tvTotalDue;
    private TextView tvCollectionRate;
    private TextView tvActivePolicies;
    private TextView tvUpcomingRenewals;

    private DashboardRepository dashboardRepository;
    private SessionManager sessionManager;

    private AnalyticsChartView paidPendingChart;
    private AnalyticsChartView monthlyCollectionChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_reports);

        dashboardRepository =
                new DashboardRepository(this);

        sessionManager =
                new SessionManager(this);

        initializeViews();

        loadReportData();
    }

    private void initializeViews() {

        tvTotalCollected =
                findViewById(R.id.tvTotalCollected);

        tvOverdueAmount =
                findViewById(R.id.tvOverdueAmount);

        tvTotalDue =
                findViewById(R.id.tvTotalDue);

        tvCollectionRate =
                findViewById(R.id.tvCollectionRate);

        tvActivePolicies =
                findViewById(R.id.tvActivePolicies);

        tvUpcomingRenewals =
                findViewById(R.id.tvUpcomingRenewals);

        paidPendingChart =
                findViewById(R.id.paidPendingChart);

        monthlyCollectionChart =
                findViewById(R.id.monthlyCollectionChart);
    }

    private void loadReportData() {

        long agentId =
                sessionManager.getAgentId();

        if (agentId <= 0) {
            return;
        }

        // -----------------------------
        // Financial data
        // -----------------------------

        double collected =
                dashboardRepository
                        .getCollectedThisMonth(agentId);

        double overdue =
                dashboardRepository
                        .getOverdueAmount(agentId);

        double dueThisWeek =
                dashboardRepository
                        .getDuesThisWeek(agentId);

        double totalDue =
                dueThisWeek + overdue;

        // -----------------------------
        // Policy data
        // -----------------------------

        int activePolicies =
                dashboardRepository
                        .getActivePolicies(agentId);

        int upcomingRenewals =
                dashboardRepository
                        .getUpcomingRenewals(agentId);

        // -----------------------------
        // Paid vs Pending
        // -----------------------------

        double totalPending =
                dashboardRepository
                        .getTotalPendingAmount(agentId);

        double totalCollected =
                dashboardRepository
                        .getTotalCollectedAmount(agentId);

        double collectionRate = 0;

        if (totalCollected + totalPending > 0) {

            collectionRate =
                    (totalCollected /
                            (totalCollected + totalPending))
                            * 100;
        }

        // -----------------------------
        // Update text values
        // -----------------------------

        tvTotalCollected.setText(
                String.format(
                        Locale.getDefault(),
                        "₹%.2f",
                        collected
                )
        );

        tvOverdueAmount.setText(
                String.format(
                        Locale.getDefault(),
                        "₹%.2f",
                        overdue
                )
        );

        tvTotalDue.setText(
                String.format(
                        Locale.getDefault(),
                        "₹%.2f",
                        totalDue
                )
        );

        tvCollectionRate.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        collectionRate
                )
        );

        tvActivePolicies.setText(
                String.valueOf(activePolicies)
        );

        tvUpcomingRenewals.setText(
                String.valueOf(upcomingRenewals)
        );

        // -----------------------------
        // Paid vs Pending Chart
        // -----------------------------

        paidPendingChart.setPaidPending(
                totalCollected,
                totalPending
        );

        // -----------------------------
        // Monthly Collection Chart
        // -----------------------------

        double[] monthlyCollections =
                dashboardRepository
                        .getMonthlyCollectionTrend(agentId);

        String[] monthLabels =
                getLastSixMonthLabels();

        monthlyCollectionChart.setMonthlyValues(
                monthlyCollections,
                monthLabels
        );
    }

    private String[] getLastSixMonthLabels() {

        String[] labels = new String[6];

        Calendar calendar =
                Calendar.getInstance();

        SimpleDateFormat monthFormat =
                new SimpleDateFormat(
                        "MMM",
                        Locale.getDefault()
                );

        for (int i = 5; i >= 0; i--) {

            Calendar targetMonth =
                    (Calendar) calendar.clone();

            targetMonth.add(
                    Calendar.MONTH,
                    -i
            );

            labels[5 - i] =
                    monthFormat.format(
                            targetMonth.getTime()
                    );
        }

        return labels;
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (dashboardRepository != null &&
                sessionManager != null) {

            loadReportData();
        }
    }
}