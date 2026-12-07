# Bridge2care — Smart Donation Network

**Bridge2care** is a desktop-based Smart Donation Network built in **Java (Java Swing)** and **MySQL** using **NetBeans 25**.
It connects individuals who want to donate useful items with people who genuinely need them—reducing waste through a privacy-first, organized donation workflow.

---

## Key Features

### 1. User Authentication & Role Selection
* **Registration & Login:** Strong password validation (8–20 characters with uppercase, lowercase, digit, and special character), Gmail validation, 10-digit mobile verification, and Show/Hide password toggles.
* **Session Management:** Tracks the active user across dashboards and blocks suspended accounts automatically.
* **Role-Based Access:** Users can switch seamlessly between **Donor** and **Receiver** portals, while **Administrator** access is protected by a dedicated multi-factor Owner Login (ID + Master Password + 6-Digit PIN with 3-attempt lockout).

### 2. Privacy-First Contact Unlock Workflow
* **Hidden Contact Details:** Donor phone numbers and exact pickup addresses remain hidden while a request is `Pending`.
* **Automatic Unlock on Approval:** Once a Donor approves a Receiver's request, both parties immediately unlock each other's verified phone number and pickup details to coordinate collection safely.

### 3. Donor Portal
* **Publish Donations:** List items with category, quantity, condition, pickup area, and description.
* **Edit / Delete Protection:** Edit or delete listings freely before a request is approved.
* **Request Management:** Approve or reject incoming requests, mark approved items as `Collected`, or cancel with a mandatory reason.
* **Notifications & History:** Real-time activity alerts and a permanent archive of completed and cancelled donations.

### 4. Receiver Portal
* **Live Search & Category Filter:** Instant search and category filtering across all active donations.
* **Request & Track:** Send item requests, view unlocked Donor contact details upon approval, and cancel requests with a mandatory reason.
* **Safety Reporting:** Report suspicious or misleading donation posts directly to the Administrator.

### 5. Administrator Control Panel
* **Live Analytics:** Real-time database counts for **Total Users**, **Total Donations**, **Successful Deliveries**, and **Cancelled Records**, plus a system-wide audit log.
* **User & Post Moderation:** Block/unblock accounts, delete fake profiles, verify or remove flagged listings, and resolve user safety reports.

---

## Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java (JDK 17+) |
| **Frontend UI** | Java Swing (Custom `AppTheme` palette) |
| **Database** | MySQL 8.0 CE |
| **Connectivity** | JDBC (`mysql-connector-j`) |
| **IDE** | Apache NetBeans 25 |
| **Version Control** | Git & GitHub |

---

## Database Schema (`bridge2care`)

The MySQL database consists of 6 normalized tables:
1. **`users`** — Stores registered user profiles, phone numbers, credentials, and `Active`/`Blocked` status.
2. **`donations`** — Stores listed items, categories, pickup addresses, and lifecycle status (`Available`, `Requested`, `Approved`, `Collected`, `Cancelled`, `Flagged`).
3. **`requests`** — Tracks receiver requests linked to `donations` and `users`.
4. **`donation_history`** — Archives all `Collected` and `Cancelled` transactions along with mandatory cancellation reasons.
5. **`notifications`** — Stores event-driven alerts for request updates, contact unlocks, and cancellations.
6. **`reports`** — Stores user-submitted safety reports for Administrator review.

---

## Project Structure

```text
Bridge2care/
├── .gitignore
├── db.properties.example        # Sample database configuration template
├── DBofB2C.sql                  # MySQL database schema & seed script
├── nbproject/                   # NetBeans 25 project configuration
└── src/
    └── bridge2care/
        ├── db/
        │   ├── DBConnection.java
        │   └── UserSession.java
        └── ui/
            ├── AppTheme.java
            ├── Welcomeframe.java
            ├── RegisterFrame.java
            ├── RoleSelectionFrame.java
            ├── AdminLoginFrame.java
            ├── CancellationHelper.java
            ├── DonorDashboard.java
            ├── ReceiverDashboard.java
            └── AdminDashboard.java
```

---

## Setup & Installation

1. **Clone the Repository:**
   ```bash
   git clone https://github.com
   ```
2. **Import the MySQL Database:**
   * Open **MySQL Workbench 8.0 CE** and run the included `DBofB2C.sql` script to create the `bridge2care` schema and tables.
3. **Configure Database Credentials:**
   * Copy `db.properties.example` to `db.properties` in the root project folder and update `db.password` with your local MySQL root password.
4. **Add MySQL JDBC Driver in NetBeans 25:**
   * Open the project in **NetBeans 25** → Right-click Project → **Properties → Libraries → Classpath (+)** → Add `mysql-connector-j`.
5. **Run the Application:**
   * Run `bridge2care.ui.Welcomeframe` (`Shift + F6`).
