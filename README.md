# MediFlow: Clinic Appointment and Patient Access System

A Java desktop application (Swing) that helps patients book clinic appointments, find nearby clinics, and track appointment updates, while clinics, staff, and doctors manage the workflow behind it. It uses a shared **MySQL** database, so several computers running the same version of the app see the same live data at the same time.

Built as a group project for our Information Technology course at Cebu Technological University.

## Screenshots

| Main menu | Login | Sign up |
|---|---|---|
| ![Main menu](docs/screenshots/01-main-menu.png) | ![Login](docs/screenshots/02-login.png) | ![Sign up](docs/screenshots/03-sign-up.png) |

> Screens after login (the dashboards) need a connected database. Add more screenshots in `docs/screenshots/` and link them here.

## Features

- **Patients:** sign up, complete a profile, set a location, choose symptoms, book for yourself or for a child, view appointment history, prescriptions, and notifications
- **Nearby clinics:** clinics sorted by distance, with a map picker to set your location
- **Clinic and hospital accounts:** manage profile, services, equipment, events, doctors, staff, and records
- **Clinic staff and doctor staff:** review pending appointments, forward or return them, reschedule, and manage doctor schedules
- **Doctors:** verification, schedule and availability, daily patient load, appointment history, and prescriptions
- **Programmer (admin) dashboard:** create and manage clinic accounts, payments, reports, and help messages
- **Notifications** across all roles, plus video consultation support
- **Multi-user:** many computers can use the app at once through the shared MySQL server

## Tech Stack

- Java (Swing) for the desktop interface
- MySQL for the shared database
- MySQL Connector/J 9.6.0 (included in `lib/`)
- JavaFX WebView, used only for the map picker
- NetBeans (Ant) project

## Project Structure

```
src/medflow/
├── auth/          Main menu, login, sign up
├── patient/       Patient dashboard and profile forms
├── staff/         Clinic staff dashboard
├── doctorstaff/   Doctor staff dashboard
├── doctor/        Doctor dashboard and verification
├── facility/      Clinic and hospital dashboards
├── admin/         Programmer (admin) dashboard
├── services/      Account, notification, reschedule, video services
├── database/      Database connection
├── components/    Shared dialogs and UI theme
├── session/       Logged-in user session
├── utils/         Helpers
└── assets/        Images and icons
lib/               MySQL connector
docs/screenshots/  App screenshots
```

## Setup

### 1. Requirements
- JDK 21 or newer
- A MySQL server that every computer can reach (local, or hosted online such as Railway)
- The database schema (see **Database** below)
- *(Optional, only for the map picker)* the [JavaFX SDK](https://openjfx.io/)

### 2. Connect to the database
Your password is never stored in the code.

1. Copy `db.properties.example` to `db.properties`
2. Fill in your own values:
   ```properties
   db.host=YOUR_MYSQL_HOST
   db.port=3306
   db.name=medflow
   db.user=root
   db.password=YOUR_PASSWORD
   ```
3. `db.properties` is in `.gitignore`, so it will not be uploaded to GitHub.

You can also use environment variables instead: `MEDFLOW_DB_HOST`, `MEDFLOW_DB_PORT`, `MEDFLOW_DB_NAME`, `MEDFLOW_DB_USER`, `MEDFLOW_DB_PASSWORD`.

### 3. Run it

**NetBeans:** open the project, add `lib/mysql-connector-j-9.6.0.jar` (and the JavaFX jars if you use the map picker) under *Libraries*, then run `medflow.auth.MainMenu`.

**Command line** (from the project folder, Windows uses `;` instead of `:`):
```bash
mkdir out
javac -encoding UTF-8 -cp lib/mysql-connector-j-9.6.0.jar \
  --module-path /path/to/javafx-sdk/lib --add-modules javafx.web,javafx.swing \
  -d out $(find src -name "*.java")
cp -r src/medflow/assets out/medflow/
java -cp "out:lib/mysql-connector-j-9.6.0.jar" \
  --module-path /path/to/javafx-sdk/lib --add-modules javafx.web,javafx.swing \
  medflow.auth.MainMenu
```

To check the connection, run `medflow.database.TestConnection`.

## Database

The app expects a MySQL database named `medflow`. It uses these main tables: `users`, `patient_profiles`, `clinics`, `hospitals`, `doctor_profiles`, `staff_profiles`, `appointments`, `appointment_pending`, `appointment_history`, `appointment_reschedule_requests`, `doctor_availability`, `doctor_unavailability`, `medical_prescriptions`, `medical_receipts`, `system_notifications`, `help_messages`, and others.

> The SQL schema file is not included yet. Export it from your MySQL server (`mysqldump --no-data medflow > schema.sql`) and add it to the repo so others can set up their own database.

## Team

Alvarez, Belarma, Dosdos, Emperial, Sigara, Sagarino

## License

For educational purposes only.
