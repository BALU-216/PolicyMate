package com.balu.policymate.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Locale;

public class AnalyticsChartView extends View {

    private Paint paint;

    private double paidAmount = 0;
    private double pendingAmount = 0;

    private double[] monthlyValues = new double[6];

    private String[] monthLabels = {
            "M1", "M2", "M3", "M4", "M5", "M6"
    };

    private boolean showMonthlyChart = false;

    public AnalyticsChartView(Context context) {
        super(context);
        init();
    }

    public AnalyticsChartView(Context context,
                              @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AnalyticsChartView(Context context,
                              @Nullable AttributeSet attrs,
                              int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setStrokeWidth(4);
        paint.setTextSize(32);
    }

    public void setPaidPending(double paid, double pending) {

        paidAmount = Math.max(0, paid);
        pendingAmount = Math.max(0, pending);

        showMonthlyChart = false;

        invalidate();
    }

    public void setMonthlyValues(double[] values,
                                 String[] labels) {

        if (values == null) {
            return;
        }

        monthlyValues = new double[6];

        for (int i = 0; i < Math.min(values.length, 6); i++) {
            monthlyValues[i] = Math.max(0, values[i]);
        }

        if (labels != null) {

            monthLabels = new String[6];

            for (int i = 0; i < Math.min(labels.length, 6); i++) {
                monthLabels[i] = labels[i];
            }
        }

        showMonthlyChart = true;

        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (showMonthlyChart) {
            drawMonthlyChart(canvas);
        } else {
            drawPaidPending(canvas);
        }
    }

    private void drawPaidPending(Canvas canvas) {

        float width = getWidth();
        float height = getHeight();

        double total = paidAmount + pendingAmount;

        if (total <= 0) {

            paint.setTextSize(28);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setStyle(Paint.Style.FILL);

            canvas.drawText(
                    "No collection data available",
                    width / 2,
                    height / 2,
                    paint
            );

            return;
        }

        float left = 50;
        float right = width - 50;
        float top = 70;
        float barHeight = 70;

        float availableWidth = right - left;

        float paidWidth =
                (float) (availableWidth *
                        (paidAmount / total));

        float pendingWidth =
                (float) (availableWidth *
                        (pendingAmount / total));

        paint.setStyle(Paint.Style.FILL);

        // Paid

        paint.setARGB(255, 46, 125, 50);

        RectF paidRect = new RectF(
                left,
                top,
                left + paidWidth,
                top + barHeight
        );

        canvas.drawRoundRect(
                paidRect,
                25,
                25,
                paint
        );

        // Pending

        paint.setARGB(255, 245, 124, 0);

        RectF pendingRect = new RectF(
                left + paidWidth,
                top,
                right,
                top + barHeight
        );

        canvas.drawRoundRect(
                pendingRect,
                25,
                25,
                paint
        );

        paint.setTextSize(26);
        paint.setTextAlign(Paint.Align.LEFT);

        paint.setARGB(255, 46, 125, 50);

        canvas.drawText(
                "Paid",
                left,
                top + barHeight + 55,
                paint
        );

        paint.setARGB(255, 245, 124, 0);

        canvas.drawText(
                "Pending",
                left,
                top + barHeight + 100,
                paint
        );

        paint.setTextAlign(Paint.Align.RIGHT);

        paint.setARGB(255, 46, 125, 50);

        canvas.drawText(
                "₹" + String.format(
                        Locale.getDefault(),
                        "%.2f",
                        paidAmount
                ),
                right,
                top + barHeight + 55,
                paint
        );

        paint.setARGB(255, 245, 124, 0);

        canvas.drawText(
                "₹" + String.format(
                        Locale.getDefault(),
                        "%.2f",
                        pendingAmount
                ),
                right,
                top + barHeight + 100,
                paint
        );
    }

    private void drawMonthlyChart(Canvas canvas) {

        float width = getWidth();
        float height = getHeight();

        float left = 60;
        float right = width - 40;
        float top = 50;
        float bottom = height - 60;

        double maxValue = 0;

        for (double value : monthlyValues) {

            if (value > maxValue) {
                maxValue = value;
            }
        }

        if (maxValue <= 0) {

            paint.setTextSize(28);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setStyle(Paint.Style.FILL);

            canvas.drawText(
                    "No monthly collection data",
                    width / 2,
                    height / 2,
                    paint
            );

            return;
        }

        // Axis

        paint.setARGB(255, 150, 150, 150);
        paint.setStrokeWidth(3);
        paint.setStyle(Paint.Style.STROKE);

        canvas.drawLine(
                left,
                bottom,
                right,
                bottom,
                paint
        );

        canvas.drawLine(
                left,
                top,
                left,
                bottom,
                paint
        );

        float chartWidth = right - left;
        float chartHeight = bottom - top;

        float barWidth = chartWidth / 10;

        for (int i = 0; i < 6; i++) {

            double value = monthlyValues[i];

            float barHeight =
                    (float) (chartHeight *
                            (value / maxValue));

            float centerX =
                    left +
                            (i + 1) * chartWidth / 7;

            float barLeft =
                    centerX - barWidth / 2;

            float barRight =
                    centerX + barWidth / 2;

            float barTop =
                    bottom - barHeight;

            paint.setStyle(Paint.Style.FILL);
            paint.setARGB(255, 63, 81, 181);

            RectF rect = new RectF(
                    barLeft,
                    barTop,
                    barRight,
                    bottom
            );

            canvas.drawRoundRect(
                    rect,
                    12,
                    12,
                    paint
            );

            // Month label

            paint.setTextSize(20);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setARGB(255, 80, 80, 80);

            canvas.drawText(
                    monthLabels[i],
                    centerX,
                    bottom + 35,
                    paint
            );
        }
    }
}