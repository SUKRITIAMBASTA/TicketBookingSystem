# Railway Ticket Booking System

A robust and intuitive Railway Ticket Booking System featuring both a command-line interface (CLI) and a graphical user interface (GUI). Built with Java, MySQL, and Swing.

## 🚀 Features

-   **Multi-Interface Experience**: Choose between a high-efficiency CLI or a modern Swing-based GUI.
-   **Admin Dashboard**: Manage trains, track bookings, and update journey details.
-   **User Management**: Secure signup and login system for passengers.
-   **Dynamic Booking**: Real-time seat availability checks for AC and General coaches.
-   **Ticket Management**: View upcoming journeys, print e-tickets, and cancel bookings with automatic seat recovery.
-   **Database Integration**: Robust storage using MySQL for data integrity.

## 🛠️ Technology Stack

-   **Language**: Java 17+
-   **Database**: MySQL
-   **JDBC Driver**: MySQL Connector/J 9.4.0
-   **Libraries**: Java Swing (for GUI)

## 🏗️ Prerequisites

-   Java JDK 17 or higher.
-   MySQL Server installed and running.
-   MySQL Connector/J JAR file.

## ⚙️ Configuration

1.  **Database Setup**: Create a database named `TicketSystem` in MySQL.
2.  **Connection**: Update the `URL`, `USER`, and `PASSWORD` in `src/util/DBConnection.java` with your local MySQL credentials (the password has been removed for security).
3.  **Drivers**: Ensure the MySQL JDBC driver path is correctly set in your environment or project classpath.

## 🏃 How to Run

For convenience, a PowerShell script is provided to automate compilation and execution on Windows.

### Using PowerShell
1.  Open the project directory.
2.  Run the following command:
    ```powershell
    .\run.ps1
    ```
    *This will compile the project and launch both the Console and UI interfaces.*

### Manual Run
If you prefer manual execution:
```bash
# Compile
javac -encoding UTF-8 -d bin -cp "path/to/mysql-connector.jar" src/**/*.java

# Run Console
java -cp "bin;path/to/mysql-connector.jar" app.Main

# Run UI
java -cp "bin;path/to/mysql-connector.jar" ui.MainMenuUI
```

## 📂 Project Structure

-   `src/app`: Entry point for CLI.
-   `src/ui`: Entry point and components for Swing GUI.
-   `src/dao`: Data Access Objects for database persistence.
-   `src/models`: Core data entities.
-   `src/services`: Business logic and orchestration.
-   `src/util`: Helper classes for database connection and input.

---
*Developed as a personal project to demonstrate JDBC and Swing capabilities.*
