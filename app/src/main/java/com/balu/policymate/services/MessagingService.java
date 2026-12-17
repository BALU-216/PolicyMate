package com.balu.policymate.services;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class MessagingService {

    private final Context context;

    public MessagingService(Context context) {
        this.context = context;
    }

    public boolean sendSms(
            String phoneNumber,
            String message
    ) {

        if (phoneNumber == null ||
                phoneNumber.trim().isEmpty()) {

            return false;
        }

        if (message == null ||
                message.trim().isEmpty()) {

            return false;
        }

        try {

            Intent intent =
                    new Intent(
                            Intent.ACTION_SENDTO
                    );

            intent.setData(
                    Uri.parse(
                            "smsto:" +
                                    Uri.encode(
                                            phoneNumber
                                    )
                    )
            );

            intent.putExtra(
                    "sms_body",
                    message
            );

            context.startActivity(intent);

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }

    public boolean sendWhatsApp(
            String phoneNumber,
            String message
    ) {

        if (phoneNumber == null ||
                phoneNumber.trim().isEmpty()) {

            return false;
        }

        if (message == null ||
                message.trim().isEmpty()) {

            return false;
        }

        try {

            String cleanPhoneNumber =
                    phoneNumber.replaceAll(
                            "[^0-9]",
                            ""
                    );

            String url =
                    "https://wa.me/" +
                            cleanPhoneNumber +
                            "?text=" +
                            Uri.encode(message);

            Intent intent =
                    new Intent(
                            Intent.ACTION_VIEW
                    );

            intent.setData(
                    Uri.parse(url)
            );

            context.startActivity(intent);

            return true;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
}