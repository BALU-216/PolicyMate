package com.balu.policymate.services;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Payment;
import com.balu.policymate.models.Policy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class PolicyPdfGenerator {

    private final Context context;

    public PolicyPdfGenerator(Context context) {
        this.context = context;
    }

    public File generatePolicySummary(
            Customer customer,
            Policy policy,
            List<Payment> payments
    ) throws IOException {

        PdfDocument document =
                new PdfDocument();

        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(
                        595,
                        842,
                        1
                ).create();

        PdfDocument.Page page =
                document.startPage(pageInfo);

        Canvas canvas =
                page.getCanvas();

        Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        float x = 40;
        float y = 50;

        // ==============================
        // HEADER
        // ==============================

        paint.setTypeface(
                Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                )
        );

        paint.setTextSize(24);

        canvas.drawText(
                "POLICYMATE",
                x,
                y,
                paint
        );

        y += 25;

        paint.setTypeface(
                Typeface.DEFAULT
        );

        paint.setTextSize(12);

        canvas.drawText(
                "Manage. Remind. Renew.",
                x,
                y,
                paint
        );

        y += 35;

        // ==============================
        // TITLE
        // ==============================

        paint.setTypeface(
                Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                )
        );

        paint.setTextSize(18);

        canvas.drawText(
                "Policy Summary",
                x,
                y,
                paint
        );

        y += 25;

        drawLine(
                canvas,
                paint,
                x,
                y,
                555,
                y
        );

        y += 30;

        // ==============================
        // CUSTOMER INFORMATION
        // ==============================

        y = drawSectionTitle(
                canvas,
                paint,
                "Customer Information",
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Name",
                customer.getName(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Mobile",
                customer.getMobile(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Email",
                customer.getEmail(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Address",
                customer.getAddress(),
                x,
                y
        );

        y += 15;

        // ==============================
        // POLICY INFORMATION
        // ==============================

        y = drawSectionTitle(
                canvas,
                paint,
                "Policy Information",
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Policy Number",
                policy.getPolicyNumber(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Policy Type",
                policy.getPolicyType(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Insurer",
                policy.getInsurer(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Premium",
                String.format(
                        Locale.getDefault(),
                        "₹%.2f",
                        policy.getPremiumAmount()
                ),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Frequency",
                policy.getPremiumFrequency(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Start Date",
                policy.getStartDate(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Next Due Date",
                policy.getNextDueDate(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Policy Term",
                policy.getPolicyTerm(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Status",
                policy.getStatus(),
                x,
                y
        );

        y = drawField(
                canvas,
                paint,
                "Nominee",
                policy.getNominee(),
                x,
                y
        );

        y += 15;

        // ==============================
        // PAYMENT HISTORY
        // ==============================

        y = drawSectionTitle(
                canvas,
                paint,
                "Payment History",
                x,
                y
        );

        if (payments == null ||
                payments.isEmpty()) {

            paint.setTypeface(
                    Typeface.DEFAULT
            );

            paint.setTextSize(11);

            canvas.drawText(
                    "No payment records available.",
                    x,
                    y,
                    paint
            );

            y += 20;

        } else {

            paint.setTypeface(
                    Typeface.create(
                            Typeface.DEFAULT,
                            Typeface.BOLD
                    )
            );

            paint.setTextSize(10);

            canvas.drawText(
                    "Date",
                    x,
                    y,
                    paint
            );

            canvas.drawText(
                    "Amount",
                    x + 190,
                    y,
                    paint
            );

            canvas.drawText(
                    "Mode",
                    x + 340,
                    y,
                    paint
            );

            y += 18;

            paint.setTypeface(
                    Typeface.DEFAULT
            );

            paint.setTextSize(10);

            for (Payment payment : payments) {

                /*
                 * Prevent the payment table from
                 * entering the footer area.
                 */
                if (y > 690) {
                    break;
                }

                canvas.drawText(
                        safeText(
                                payment.getPaymentDate()
                        ),
                        x,
                        y,
                        paint
                );

                canvas.drawText(
                        String.format(
                                Locale.getDefault(),
                                "₹%.2f",
                                payment.getAmount()
                        ),
                        x + 190,
                        y,
                        paint
                );

                canvas.drawText(
                        safeText(
                                payment.getPaymentMode()
                        ),
                        x + 340,
                        y,
                        paint
                );

                y += 18;
            }
        }

        // ==============================
        // FOOTER
        // ==============================

        y = 745;

        drawLine(
                canvas,
                paint,
                x,
                y,
                555,
                y
        );

        y += 18;

        paint.setTypeface(
                Typeface.DEFAULT
        );

        paint.setTextSize(9);

        canvas.drawText(
                "Generated by PolicyMate for informational",
                x,
                y,
                paint
        );

        y += 13;

        canvas.drawText(
                "and management purposes.",
                x,
                y,
                paint
        );

        y += 18;

        canvas.drawText(
                "This document is not an official insurer",
                x,
                y,
                paint
        );

        y += 13;

        canvas.drawText(
                "receipt or policy document.",
                x,
                y,
                paint
        );

        document.finishPage(page);

        // ==============================
        // SAVE PDF
        // ==============================

        File pdfDirectory =
                new File(
                        context.getCacheDir(),
                        "policymate_pdfs"
                );

        if (!pdfDirectory.exists()) {
            pdfDirectory.mkdirs();
        }

        String policyNumber =
                policy.getPolicyNumber();

        if (policyNumber == null ||
                policyNumber.trim().isEmpty()) {

            policyNumber = "policy";
        }

        String fileName =
                "PolicyMate_" +
                        policyNumber +
                        "_Summary.pdf";

        File pdfFile =
                new File(
                        pdfDirectory,
                        fileName
                );

        FileOutputStream outputStream =
                new FileOutputStream(pdfFile);

        document.writeTo(outputStream);

        outputStream.close();

        document.close();

        return pdfFile;
    }

    private float drawSectionTitle(
            Canvas canvas,
            Paint paint,
            String title,
            float x,
            float y
    ) {

        paint.setTypeface(
                Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                )
        );

        paint.setTextSize(14);

        canvas.drawText(
                title,
                x,
                y,
                paint
        );

        return y + 25;
    }

    private float drawField(
            Canvas canvas,
            Paint paint,
            String label,
            String value,
            float x,
            float y
    ) {

        paint.setTypeface(
                Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                )
        );

        paint.setTextSize(10);

        canvas.drawText(
                label + ":",
                x,
                y,
                paint
        );

        paint.setTypeface(
                Typeface.DEFAULT
        );

        canvas.drawText(
                safeText(value),
                x + 130,
                y,
                paint
        );

        return y + 18;
    }

    private void drawLine(
            Canvas canvas,
            Paint paint,
            float startX,
            float startY,
            float stopX,
            float stopY
    ) {

        paint.setStrokeWidth(1);

        canvas.drawLine(
                startX,
                startY,
                stopX,
                stopY,
                paint
        );
    }

    private String safeText(String text) {

        if (text == null ||
                text.trim().isEmpty()) {

            return "Not available";
        }

        return text;
    }
}