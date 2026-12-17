package com.balu.policymate.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.balu.policymate.R;
import com.balu.policymate.models.Customer;
import com.balu.policymate.models.Policy;
import com.balu.policymate.repositories.CustomerRepository;
import com.balu.policymate.repositories.AgentRepository;
import com.balu.policymate.repositories.PremiumInstallmentRepository;
import com.balu.policymate.models.Agent;
import com.balu.policymate.utils.SessionManager;
import com.balu.policymate.repositories.PolicyRepository;
import com.balu.policymate.repositories.ReminderRepository;
import com.balu.policymate.services.MessagingService;
import com.balu.policymate.services.ReminderMessageBuilder;
import com.google.android.material.button.MaterialButton;

public class SendReminderActivity
        extends AppCompatActivity {

    public static final String EXTRA_POLICY_ID =
            "policy_id";

    public static final String EXTRA_REMINDER_ID =
            "reminder_id";

    private TextView tvCustomerName;
    private TextView tvPolicyNumber;
    private TextView tvPremiumAmount;
    private TextView tvDueDate;

    private EditText etMessage;

    private MaterialButton btnSendSms;
    private MaterialButton btnSendWhatsApp;

    private long policyId;
    private long reminderId;

    private PolicyRepository policyRepository;
    private CustomerRepository customerRepository;
    private ReminderRepository reminderRepository;
    private AgentRepository agentRepository;
    private PremiumInstallmentRepository installmentRepository;
    private SessionManager sessionManager;

    private MessagingService messagingService;

    private Policy policy;
    private Customer customer;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_send_reminder
        );

        initializeViews();

        policyRepository =
                new PolicyRepository(this);

        customerRepository =
                new CustomerRepository(this);

        reminderRepository =
                new ReminderRepository(this);
        agentRepository = new AgentRepository(this);
        installmentRepository = new PremiumInstallmentRepository(this);
        sessionManager = new SessionManager(this);

        messagingService =
                new MessagingService(this);

        policyId =
                getIntent().getLongExtra(
                        EXTRA_POLICY_ID,
                        -1
                );

        reminderId =
                getIntent().getLongExtra(
                        EXTRA_REMINDER_ID,
                        -1
                );

        if (policyId == -1) {

            Toast.makeText(
                    this,
                    "Invalid policy",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        if (reminderId == -1) {

            Toast.makeText(
                    this,
                    "Invalid reminder",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        loadPolicyDetails();

        setupListeners();
    }

    private void initializeViews() {

        tvCustomerName =
                findViewById(
                        R.id.tvReminderCustomerName
                );

        tvPolicyNumber =
                findViewById(
                        R.id.tvReminderPolicyNumber
                );

        tvPremiumAmount =
                findViewById(
                        R.id.tvReminderPremium
                );

        tvDueDate =
                findViewById(
                        R.id.tvReminderDueDate
                );

        etMessage =
                findViewById(
                        R.id.etReminderMessage
                );

        btnSendSms =
                findViewById(
                        R.id.btnSendSms
                );

        btnSendWhatsApp =
                findViewById(
                        R.id.btnSendWhatsApp
                );
    }

    private void loadPolicyDetails() {

        policy =
                policyRepository.getPolicyById(
                        policyId
                );

        if (policy == null) {

            Toast.makeText(
                    this,
                    "Policy not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        customer =
                customerRepository.getCustomerById(
                        policy.getCustomerId()
                );

        if (customer == null) {

            Toast.makeText(
                    this,
                    "Customer not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        tvCustomerName.setText(
                customer.getName()
        );

        tvPolicyNumber.setText(
                "Policy Number: " +
                        policy.getPolicyNumber()
        );

        com.balu.policymate.models.PremiumInstallment installment =
                installmentRepository.getOrCreateCurrentInstallment(policy);
        double outstandingAmount = installment != null
                ? installment.getOutstandingAmount()
                : policy.getPremiumAmount();

        tvPremiumAmount.setText(
                String.format(
                        java.util.Locale.US,
                        "Outstanding: ₹%.2f (%s)",
                        outstandingAmount,
                        policy.getPremiumFrequency()
                )
        );

        tvDueDate.setText(
                "Due Date: " +
                        policy.getNextDueDate()
        );

        Agent loggedInAgent = agentRepository.getAgentById(sessionManager.getAgentId());
        String agentName = loggedInAgent == null ? sessionManager.getAgentName() : loggedInAgent.getName();
        String agentMobile = loggedInAgent == null ? "" : loggedInAgent.getMobile();

        String message = ReminderMessageBuilder.buildPremiumReminder(
                customer,
                policy,
                outstandingAmount,
                agentName,
                agentMobile
        );

        etMessage.setText(message);
    }

    private void setupListeners() {

        btnSendSms.setOnClickListener(
                v -> sendSms()
        );

        btnSendWhatsApp.setOnClickListener(
                v -> sendWhatsApp()
        );
    }

    private void sendSms() {

        if (customer == null) {
            return;
        }

        String phoneNumber =
                customer.getMobile();

        String message =
                etMessage.getText()
                        .toString()
                        .trim();

        if (phoneNumber == null ||
                phoneNumber.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Customer mobile number is not available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (message.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please enter a message",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        boolean opened =
                messagingService.sendSms(
                        phoneNumber,
                        message
                );

        if (opened) {

            updateReminderStatus(
                    "Initiated",
                    "SMS"
            );

        } else {

            updateReminderStatus(
                    "Failed",
                    "SMS"
            );

            Toast.makeText(
                    this,
                    "SMS application is not available",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void sendWhatsApp() {

        if (customer == null) {
            return;
        }

        String phoneNumber =
                customer.getMobile();

        String message =
                etMessage.getText()
                        .toString()
                        .trim();

        if (phoneNumber == null ||
                phoneNumber.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Customer mobile number is not available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (message.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please enter a message",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        boolean opened =
                messagingService.sendWhatsApp(
                        phoneNumber,
                        message
                );

        if (opened) {

            updateReminderStatus(
                    "Initiated",
                    "WhatsApp"
            );

        } else {

            updateReminderStatus(
                    "Failed",
                    "WhatsApp"
            );

            Toast.makeText(
                    this,
                    "Unable to open WhatsApp",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void updateReminderStatus(
            String status,
            String channel
    ) {

        if (reminderId == -1) {
            return;
        }

        reminderRepository.updateReminderStatus(
                reminderId,
                status,
                channel
        );
    }
}