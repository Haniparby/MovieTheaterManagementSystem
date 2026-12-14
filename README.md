# 🎬 Movie Theater Management System

An Android-based movie theater management application developed using **Java, XML, and Firebase**. This application allows customers to browse movies, view schedules, select seats, and book movie tickets. Administrators can manage movies, schedules, seats, and customer records through a dedicated admin dashboard.

## 📱 Features

### Customer Features
- **User Registration & Login** – Register and authenticate using Firebase Authentication.
- **Browse Movies** – View available movies and their details.
- **Movie Details** – View movie descriptions, genres, duration, and ticket prices.
- **View Schedules** – Browse available movie schedules.
- **Seat Selection** – Select available seats for a movie schedule.
- **Ticket Booking** – Review selected seats and booking information.
- **Payment** – Choose a payment method:
  - Cash
  - E-Wallet
  - Bank Transfer
- **Booking Confirmation** – View booking confirmation after completing payment.
- **My Bookings** – View personal booking history.

### Admin Features
- **Admin Dashboard** – Access administrative features.
- **Manage Movies** – Add, view, edit, and delete movie records.
- **Manage Schedules** – Add, view, edit, and delete movie schedules.
- **Manage Seats** – Manage seat availability and status.
- **Automatic Seat Generation** – Generate up to 56 seats for each schedule (7 rows × 8 seats).
- **Manage Customers** – View customer records, edit customer names, and delete customer records.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application programming language |
| XML | Android user interface design |
| Android Studio | Development environment |
| Firebase Authentication | User registration and login |
| Cloud Firestore | Cloud database |
| Android Intents | Navigation between activities |

## 🎨 UI Design

The application uses a dark purple-to-rose gradient theme with translucent panels and a consistent interface across customer and admin screens.

## 🗄️ Firebase Collections

The application uses Cloud Firestore with the following main collections:

- `users` – Stores customer and administrator information.
- `movies` – Stores movie information.
- `schedules` – Stores movie schedules.
- `seats` – Stores seat information and availability.
- `bookings` – Stores customer booking and payment records.

## 🚀 Installation & Setup

1. Clone or download this repository.
2. Open the project using **Android Studio**.
3. Create or select a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
4. Register your Android application in Firebase using the package name:

   `com.example.movietheatermanagementsystem`

5. Download `google-services.json` and place it inside the project's `app/` directory.
6. Enable **Firebase Authentication** and configure the sign-in method used by the application.
7. Create a **Cloud Firestore** database and configure the appropriate security rules.
8. Sync the project with Gradle.
9. Run the application using an Android emulator or physical Android device.

## 👤 Admin Account Setup

To create an administrator account:

1. Register an account through the application.
2. Open Firebase Authentication and locate the registered account.
3. Copy the account's UID.
4. Open the Firestore `users` collection.
5. Set the document ID to the account UID.
6. Set the following fields:

| Field | Value |
|---|---|
| `email` | Administrator email |
| `role` | `admin` |
| `createdAt` | Firebase server timestamp |

The administrator can then log in through the application.

## 💳 Payment Information

The payment feature is implemented as an application-level payment simulation for academic project purposes. It supports selecting Cash, E-Wallet, and Bank Transfer payment methods.

**No real financial transactions are processed.**

## 📌 Project Purpose

This project was developed as part of a Mobile Application Development (MAD) assignment. It demonstrates Android application development, Firebase integration, user authentication, database operations, activity navigation, and basic movie ticket booking workflows.

## 👨‍💻 Developer

Developed as an academic project for Mobile Application Development.

---

**Note:** Do not upload private Firebase configuration files, credentials, or sensitive account information to a public repository.
