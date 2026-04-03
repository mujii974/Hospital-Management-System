````markdown
# Hospital Management System (HMS)

A robust, desktop-based Hospital Management System built with **Java** and **JavaFX**. This application is designed to streamline hospital operations by providing dedicated interfaces for different roles such as Administrators, Receptionists, Medical Staff, and Patients. 

It implements a secure, **Role-Based Access Control (RBAC)** architecture to ensure sensitive medical records and user data remain protected.

## 🚀 Features

### General Security & Architecture
* **Role-Based Access Control (RBAC):** Strict permission checks restricting UI access and data manipulation based on the user's role.
* **Secure Authentication:** Password hashing and verification using `jBCrypt`.
* **Session Management:** Secure tracking of active user logins.
* **Audit Logging:** System-level tracking for important database interactions and user actions.

### 👑 Admin Module
* Full overview of the hospital system.
* Manage user accounts (Add, Update, Delete system users and assign roles).
* System monitoring.

### 📝 Receptionist Module
* **Patient Management:** Register new patients and update basic information.
* **Appointment Management:** Schedule, update, and cancel patient appointments with respective doctors.

### 🩺 Medical Staff Module
* View assigned upcoming appointments.
* Access and update detailed **Medical Records** and patient histories.

### 🏥 Patient Module
* View personal upcoming appointments.
* View personal medical history and records.

---

## 🛠️ Technology Stack

* **Programming Language:** Java 
* **User Interface:** JavaFX (FXML)
* **Database:** SQLite (via JDBC)
* **Security:** jBCrypt (Password Hashing)
* **Architecture Pattern:** MVC (Model-View-Controller) & DAO (Data Access Object)

---

## 📂 Project Structure

```text
Hospital-Management-System/
├── bin/                 # Compiled class files
├── lib/                 # External dependencies (JavaFX, JDBC drivers, jBCrypt)
├── resources/           # JavaFX FXML layout files
├── sql/                 # Database schema and initial seed scripts
│   ├── schema.sql
│   └── seed.sql
├── src/com/hms/         # Main Java Source Code
│   ├── dao/             # Data Access Objects (DB operations)
│   ├── db/              # Database connection management
│   ├── model/           # Core entity classes (User, Patient, Appointment, etc.)
│   ├── security/        # RBAC and Password utilities
│   ├── service/         # Business logic layer
│   ├── session/         # User session tracking
│   └── ui/              # JavaFX Controllers
├── HMS-main.iml         # IntelliJ IDEA module file
└── hms.db               # Local SQLite Database file
````

-----

## ⚙️ Setup and Installation

### Prerequisites

  * **Java Development Kit (JDK):** Version 11 or higher (Java 17+ recommended).
  * **IDE:** IntelliJ IDEA (Recommended), Eclipse, or VS Code.
  * **Git:** To clone the repository.

### Installation Steps

1.  **Clone the Repository:**

    ```bash
    git clone [https://github.com/mujii974/Hospital-Management-System.git](https://github.com/mujii974/Hospital-Management-System.git)
    cd Hospital-Management-System
    ```

2.  **Open in IDE:**

      * Open the folder as a project in your IDE (e.g., IntelliJ).

3.  **Configure Dependencies:**

      * Ensure that all `.jar` files in the `lib/` directory are added to your project's **Classpath/Module-path**.
      * This includes JavaFX libraries, `sqlite-jdbc`, and `jbcrypt`.

4.  **Database Configuration:**

      * The project currently uses a local SQLite database (`hms.db`).
      * If you need to reset the database to its default state, you can execute the scripts provided in the `sql/` folder (`schema.sql` to build the tables, and `seed.sql` to populate initial demo data).

5.  **Run the Application:**

      * Locate `Main.java` in `src/com/hms/Main.java`.
      * Run the file. The JavaFX Login window should appear.

-----

## 🔑 Default Login Credentials

*(Note: If you reset the database using `seed.sql`, check the file for the exact default credentials to access the system for the first time).*

  * **Admin:** Check `seed.sql` for admin credentials.
  * After logging in, it is highly recommended to use the **Change Password** feature.

-----

## 🤝 Contributing

Contributions, issues, and feature requests are welcome\!
Feel free to check the [issues page](https://www.google.com/search?q=https://github.com/mujii974/Hospital-Management-System/issues).

1.  Fork the Project
2.  Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3.  Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4.  Push to the Branch (`git push origin feature/AmazingFeature`)
5.  Open a Pull Request

<!-- end list -->

```
```
