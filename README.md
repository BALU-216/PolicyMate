# PolicyMate – Insurance Agent Management Application

PolicyMate is an Android-based insurance management application designed to help insurance agents efficiently manage customers, insurance policies, premium installments, payment records and reminders through a centralized application interface.

The application focuses on simplifying day-to-day insurance management activities, organizing policy-related information and making customer and payment records easier to access.

## Features

- **Agent Authentication:** Agent registration and login.
- **Customer Management:** Add, view, update and manage customer information.
- **Policy Management:** Maintain insurance policy details and customer-policy relationships.
- **Premium Tracking:** Manage premium installments and upcoming payment schedules.
- **Payment Management:** Record payments, including partial payments, and maintain payment history.
- **Collection Targets:** Track collection targets and progress.
- **Smart Reminders:** Generate reminders for upcoming and overdue premium payments.
- **Dashboard:** View important insurance management information.
- **Reports:** Access customer, policy and payment-related reports.
- **PDF Generation:** Generate PDF documents for relevant application records.
- **Data Export:** Export supported records in CSV format.
- **WhatsApp/SMS Integration:** Prepare customer reminder messages for communication.
- **Synchronization Foundation:** Includes an initial synchronization implementation.

## Technology Stack

| Component | Technology |
|---|---|
| Platform | Android |
| Programming Language | Java |
| UI Development | XML |
| IDE | Android Studio |
| Database | SQLite |
| UI Components | Material Components |
| Layouts | ConstraintLayout |
| Background Reminders | AlarmManager, BroadcastReceivers |
| Architecture | Repository-based data access |
| Build System | Gradle |

## Application Modules

1. Agent Authentication
2. Dashboard
3. Customer Management
4. Insurance Policy Management
5. Premium Installment Management
6. Payment Records and History
7. Collection Targets
8. Reminder Management
9. Reports and Data Export
10. PDF Generation

## Project Structure

```text
PolicyMate/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/balu/policymate/
│           │       ├── activities/
│           │       ├── database/
│           │       ├── models/
│           │       ├── repositories/
│           │       ├── notifications/
│           │       └── ...
│           ├── res/
│           │   ├── drawable/
│           │   ├── layout/
│           │   ├── mipmap/
│           │   └── values/
│           └── AndroidManifest.xml
├── gradle/
├── build.gradle
├── settings.gradle
└── README.md
```

## Getting Started

### Prerequisites

- Android Studio
- JDK compatible with the project's Gradle configuration
- Android SDK
- Android emulator or physical Android device

### Installation

1. Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/PolicyMate.git
```

2. Open Android Studio.

3. Select **Open** and choose the cloned PolicyMate project folder.

4. Allow Gradle synchronization to complete.

5. Run the application using an emulator or connected Android device.

## Database

The current implementation uses SQLite for local data persistence.

The database manages agent, customer, policy, installment, payment, reminder and collection-target information through structured tables and repository classes.

## Screenshots

## Application Screenshots

### Dashboard
![Dashboard](screenshots/dashboard.png)

### Customer Management
![Customers](screenshots/customers.png)

### Policy Management
![Policies](screenshots/policies.png)

### Payment Management
![Payments](screenshots/payments.png)

### Reminders
![Reminders](screenshots/reminders.png)

## Future Enhancements

- Cloud-based PostgreSQL database integration.
- Firebase Authentication and password recovery.
- Secure multi-agent data isolation.
- Reliable cloud synchronization and multi-device data recovery.
- Firebase Cloud Messaging notifications.
- Advanced policy duplicate validation.
- Automated WhatsApp Business API integration.
- Enhanced analytics and reporting.

## Project Status

Completed Android application with a local database implementation. Cloud backend and production multi-agent synchronization are planned enhancements.

## Author

**Bala Durga Sesha Sai Thummalacheruvu**

GitHub: https://github.com/YOUR_USERNAME

