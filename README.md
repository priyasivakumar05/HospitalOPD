# 🏥 Hospital OPD Billing \& Patient Flow System

[!\[Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[!\[MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[!\[JDBC](https://img.shields.io/badge/JDBC-Driver-green.svg)](https://dev.mysql.com/downloads/connector/j/)
[!\[License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A desktop application built with **Java Swing + JDBC + MySQL** that automates
Out-Patient Department (OPD) operations — from patient registration to billing.

\---

## 📋 Features

|Module|Description|
|-|-|
|🔐 Patient Registration \& Login|Secure sign-up with email/phone validation|
|🎫 Token Generation|Auto-incremented daily OPD token numbers|
|📋 Queue Management|Real-time queue with status tracking|
|👨‍⚕️ Doctor Panel|Call next patient, update consultation status|
|💳 OPD Billing|Live total calculation + itemized receipt|
|🛡️ Admin Dashboard|View all patients, queue, billing reports|
|👤 Patient Profile|View personal registration details|

\---

## 🖥️ Screenshots

> \_Run the application to see the UI — includes Login, Dashboard, Token, Billing, and Admin panels.\_

\---

## 🛠️ Tech Stack

* **Language:** Java 17+
* **UI Framework:** Java Swing (Nimbus L\&F)
* **Database:** MySQL 8.0
* **Connectivity:** JDBC (MySQL Connector/J)
* **Architecture:** MVC + DAO Pattern
* **IDE:** IntelliJ IDEA

\---

## 📁 Project Structure

```
HospitalOPD/
├── src/
│   └── com/hospital/
│       ├── Main.java               ← Entry point
│       ├── model/
│       │   ├── Patient.java
│       │   └── Bill.java
│       ├── dao/
│       │   ├── PatientDAO.java
│       │   ├── QueueDAO.java
│       │   └── BillingDAO.java
│       ├── ui/
│       │   ├── LoginUI.java
│       │   ├── RegisterUI.java
│       │   ├── DashboardUI.java
│       │   ├── TokenUI.java
│       │   ├── QueueStatusUI.java
│       │   ├── DoctorUI.java
│       │   ├── BillingUI.java
│       │   ├── ProfileUI.java
│       │   ├── AdminLoginUI.java
│       │   └── AdminDashboardUI.java
│       └── util/
│           ├── DBConnection.java
│           └── UITheme.java
└── database/
    └── hospital\_opd.sql            ← Run this first
```

\---

## ⚙️ Setup \& Run

### 1\. Prerequisites

* Java JDK 17+
* MySQL 8.0+
* MySQL Connector/J JAR (download from [mysql.com](https://dev.mysql.com/downloads/connector/j/))
* IntelliJ IDEA (recommended)

### 2\. Database Setup

```sql
-- Open MySQL Workbench or terminal
-- Run the SQL file:
source database/hospital\_opd.sql;
```

### 3\. Configure DB Password

Open `src/com/hospital/util/DBConnection.java` and update:

```java
private static final String PASSWORD = "your\_mysql\_password";
```

### 4\. Add MySQL Connector JAR

In IntelliJ IDEA:

* `File → Project Structure → Libraries → + → Java`
* Add the `mysql-connector-j-x.x.x.jar` file

### 5\. Run the Application

Run `src/com/hospital/Main.java`

\---

## 🔑 Default Admin Credentials

|Field|Value|
|-|-|
|Username|`admin`|
|Password|`admin123`|

> ⚠️ Change the admin password after first login for security.

\---

## 🔄 Workflow

```
Patient Registration
      ↓
Patient Login
      ↓
Get Token Number (join OPD queue)
      ↓
Doctor Panel (consultation)
      ↓
OPD Billing (receipt generated)
      ↓
Admin Dashboard (reports \& management)
```

\---

## 🚀 Future Enhancements

* \[ ] Password hashing (BCrypt)
* \[ ] Appointment booking system
* \[ ] PDF receipt export
* \[ ] SMS/email notifications
* \[ ] Report charts and analytics
* \[ ] Multi-branch hospital support

\---

## 👨‍💻 Author

**Priya S**  
B.E. Electronics and Communication Engineering  
Sona College of Technology, Salem  
Academic Year: 2023–2027

\---

## 📄 License

This project is licensed under the [MIT License](LICENSE).

