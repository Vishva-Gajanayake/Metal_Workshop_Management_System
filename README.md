# Gajanayake Engineering Works — Metal Workshop Management System

[![Java](https://img.shields.io/badge/Java-SE%2025%20%2F%20JDK%2021%2B-orange.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/GUI-JavaFX%2017.0.2-blue.svg)](https://openjfx.io/)
[![Database](https://img.shields.io/badge/Database-MySQL%208.0-4479A1.svg)](https://www.mysql.com/)
[![Reporting](https://img.shields.io/badge/Reports-JasperReports%207.0.3-green.svg)](https://community.jaspersoft.com/)
[![Build](https://img.shields.io/badge/Build-Apache%20Maven-C71A36.svg)](https://maven.apache.org/)

An offline-first desktop management system built with **JavaFX**, **JDBC**, **MySQL**, and **JasperReports** for **Gajanayake Engineering Works** (Nugegoda, Sri Lanka). Developed as the final project for **ITS1066: Professional Software Project in IT** (Higher Diploma in Software Engineering — Batch 77, IJSE), the system replaces manual paper logbooks across 15 integrated modules covering site estimation, reusable steel off-cut tracking, job lifecycle management, workforce payroll, billing, PDF reporting, and database backup/recovery.

---

## Table of Contents

1. [Business Context & Problem Solved](#business-context--problem-solved)
2. [Key Features & Modules](#key-features--modules)
3. [Technology Stack](#technology-stack)
4. [System Architecture](#system-architecture)
5. [Database Schema (3NF)](#database-schema-3nf)
6. [Prerequisites & Installation](#prerequisites--installation)
7. [Configuration & Running the Application](#configuration--running-the-application)
8. [Default User Roles & Access Control](#default-user-roles--access-control)
9. [Author & Academic Information](#author--academic-information)

---

## Business Context & Problem Solved

Gajanayake Engineering Works manufactures custom structural and architectural metal products across five divisions:
- Custom sliding, swing, and folding gates
- Security window grills and mesh frames
- Steel staircases and safety handrails
- Amano roofing and sheet metal assemblies
- Aluminium gutters and downspouts (plus structural welding repairs)

Previously, all inquiries, stock balances, off-cut scraps, worker daily advances, and client receipts were recorded in physical notebooks—leading to estimation errors, wasted steel off-cuts, forgotten payroll advances, and lack of financial visibility. This application digitizes the entire workshop workflow on a single offline PC.

---

## Key Features & Modules

The system implements **15 functional modules**:

| ID | Module | Description |
| :--- | :--- | :--- |
| **M01** | **User & Access Management** | Role-based authentication (`OWNER` vs. `ASSISTANT`), account activation/deactivation, and dynamic sidebar menu filtering. |
| **M02** | **Client & Inquiry Management** | Customer directory with Sri Lankan phone validation and inquiry tracking with site visit scheduling. |
| **M03** | **Service Category Management** | Configurable workshop divisions with units of measure, labour rates, and default wastage percentages. |
| **M04** | **Supplier Management** | Steel and aluminium vendor directory and contact management. |
| **M05** | **Raw Material & Stock Control** | Real-time inventory catalogue with automatic low-stock alerts when `quantity_on_hand <= reorder_level`. |
| **M06** | **Goods Received (GRN)** | Transactional supplier delivery logging that atomically increments raw material stock. |
| **M07** | **Off-Cut & Scrap Management** | Tracks reusable metal cut-offs by material, length, storage rack location, source job, and status (`AVAILABLE`, `USED`, `DISCARDED`). |
| **M08** | **Cost Estimator Engine** | Converts site dimensions into material, wastage, labour, and overhead costs while suggesting matching rack off-cuts first. |
| **M09** | **Quotation & Margin Control** | Applies profit margins and discounts to estimates, tracks status, and generates printable JasperReports PDF quotations. |
| **M10** | **Job Order Lifecycle** | Converts accepted quotations into active jobs and tracks stages (`PENDING` → `CUTTING` → `FABRICATION` → `PAINTING` → `READY` → `INSTALLATION` → `COMPLETED`) with stock deduction. |
| **M11** | **Task & Sub-Job Assignment** | Assigns workshop tasks to staff and tracks daily task completion. |
| **M12** | **Workers, Attendance & Wages** | Staff profiles, single-entry daily attendance + overtime tracking, cash advance ledger, and automated net wage settlement. |
| **M13** | **Client Payments & Invoicing** | Records advance deposits and final balance payments against jobs and generates PDF invoices/receipts. |
| **M14** | **Analytics Dashboard & Reports** | Live KPI cards, Revenue vs. Cost bar chart, Jobs by Category pie chart, and 6 JasperReports PDF outputs. |
| **M15** | **Database Backup & Restore** | On-demand `mysqldump` backup and `mysql` restore utility with a persistent audit history (`backup_log`). |

---

## Technology Stack

- **Language:** Java SE 25 (compatible with JDK 21 LTS+)
- **GUI Framework:** JavaFX 17.0.2 with FXML & custom Dark Theme CSS (`dark-theme.css`)
- **UI Controls:** ControlsFX 11.1.1
- **Database:** MySQL 8.0 (InnoDB, 3NF relational schema)
- **Connectivity:** JDBC (`mysql-connector-j`) with `PreparedStatement` and explicit transaction management
- **Reporting Engine:** JasperReports 7.0.3 (`jaspersoft` `.jrxml` templates)
- **Build & Dependency Management:** Apache Maven
- **Logging:** SLF4J 2.0.16

---

## System Architecture

The codebase follows a strict **Model–View–Controller (MVC)** layered architecture under `lk.ijse.metalworkshopmanagementsystem`:

```text
src/
├── main/
│   ├── java/lk/ijse/metalworkshopmanagementsystem/
│   │   ├── App.java                  # JavaFX application entry point
│   │   ├── controller/               # 23 FXML controllers (validation, transactions, UI logic)
│   │   ├── db/
│   │   │   └── DBConnection.java     # Singleton JDBC connection manager
│   │   └── model/
│   │       ├── *.java                # Domain entity classes & 14 status/role enums
│   │       └── tbl/*Tbl.java         # 21 TableView projection DTOs
│   └── resources/
│       ├── view/*.fxml               # 23 declarative JavaFX views
│       ├── styles/dark-theme.css     # Unified dark-mode stylesheet
│       └── reports/*.jrxml           # JasperReports templates (Quotations, Invoices, Ledgers)
└── test/                             # Unit & integration verification
```

---

## Database Schema (3NF)

The MySQL database (`metal_workshop_db`) comprises **22 normalized tables** in Third Normal Form with `ON DELETE RESTRICT` foreign keys and unique business identifiers:

- **Core & Master Data:** `users`, `clients`, `service_categories`, `suppliers`, `materials`
- **Inventory & Scrap:** `goods_received`, `goods_received_items`, `off_cuts`
- **Estimation & Sales:** `inquiries`, `estimates`, `estimate_items`, `quotations`
- **Production & Tasks:** `job_orders`, `job_materials`, `job_tasks`
- **Workforce & Payroll:** `workers`, `attendance`, `worker_advances`, `wage_payments`
- **Billing & Administration:** `payments`, `invoices`, `backup_log`

---

## Prerequisites & Installation

1. **Java Development Kit (JDK):** Install **JDK 21 LTS** or **JDK 25**.
2. **Apache Maven:** Install Maven 3.8+ (or use the bundled Maven wrapper / IDE integration).
3. **MySQL Server 8.0:** Ensure MySQL is running locally on port `3306` and that `mysql` / `mysqldump` binaries are available in your system `PATH` (required for Module M15 Backup & Restore).

---

## Configuration & Running the Application

1. **Clone the repository:**
   ```bash
   git clone https://github.com/vishvagajanayake/metal-workshop-management-system.git
   cd metal-workshop-management-system
   ```

2. **Initialize the MySQL Database:**
   - Open MySQL Workbench or the MySQL CLI.
   - Create the database and execute the provided schema SQL script:
     ```sql
     CREATE DATABASE IF NOT EXISTS metal_workshop_db;
     USE metal_workshop_db;
     SOURCE database/schema.sql;
     ```

3. **Configure Database Credentials:**
   - Update your MySQL username and password in `DBConnection.java` (or `db.properties` if externalized):
     ```java
     private static final String URL = "jdbc:mysql://localhost:3306/metal_workshop_db";
     private static final String USER = "root";
     private static final String PASSWORD = "your_mysql_password";
     ```

4. **Build and Launch via Maven:**
   ```bash
   mvn clean javafx:run
   ```

---

## Default User Roles & Access Control

| Role | Access Scope |
| :--- | :--- |
| **`OWNER`** | Full access to all 15 modules, pricing margins, financial summaries, payroll settlements, user management, and database backups. |
| **`ASSISTANT`** | Restricted workshop-floor view: Dashboard overview, Assigned Tasks (status updates), Off-Cut recording, and read-only Stock levels. |

---

## Author & Academic Information

- **Developer:** V. V. H. Gajanayake
- **Student ID:** `252771023`
- **Batch:** HDSE Batch 77
- **Institution:** Institute of Software Engineering (IJSE)
- **Module:** `ITS1066` — Professional Software Project in IT
