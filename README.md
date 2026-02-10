# University Payroll Management System

A Java web application for managing university employee payroll, built with Servlets/JSP on Apache Tomcat with a MySQL backend. The system handles employee hiring, contract management, salary calculations with complex bonus/allowance rules, payroll processing, and reporting.

---

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [Salary Calculation Rules](#salary-calculation-rules)
- [Installation & Setup](#installation--setup)
- [Usage Guide](#usage-guide)
- [API Endpoints](#api-endpoints)
- [Architecture](#architecture)
- [Sample Data](#sample-data)

---

## Features

### Employee Management
- Hire **permanent** and **contract** employees
- View, edit, and terminate employees
- Track employee dependents (children) for family allowance calculations
- Automatic active/inactive status based on employment dates

### Salary Management
- Configurable base salaries per staff category and employment type
- Automated salary calculations with multiple components:
  - Base salary
  - Seniority bonus (permanent staff)
  - Family allowance (spouse + minor children)
  - Special allowances (research / library)
- Business rule enforcement (salaries can never decrease)

### Payroll Processing
- Monthly batch payroll processing
- Full payment history with detailed breakdowns
- Retroactive computation of historical payroll on first startup

### Reporting
- Salary overview with min/max/avg statistics
- Salary history with trends and period comparisons
- Payroll costs per category

---

## Technology Stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Frontend   | JSP (Java Server Pages), HTML, CSS      |
| Backend    | Java 8+, Servlets (Java EE)             |
| Database   | MySQL 5.7+                              |
| Server     | Apache Tomcat 8.5+                      |
| JDBC       | mysql-connector-j 8.0.33                |
| IDE        | IntelliJ IDEA (Smart Tomcat plugin)     |

---

## Project Structure

```
src_final/
├── src/
│   ├── dao/                        # Data Access Object interfaces
│   │   ├── ChildDAO.java
│   │   ├── ContractDAO.java
│   │   ├── EmployeeDAO.java
│   │   ├── PaymentDAO.java
│   │   ├── SalaryConfigDAO.java
│   │   └── impl/                   # JDBC implementations
│   │       ├── ChildDAOImpl.java
│   │       ├── ContractDAOImpl.java
│   │       ├── EmployeeDAOImpl.java
│   │       ├── PaymentDAOImpl.java
│   │       └── SalaryConfigDAOImpl.java
│   ├── database/
│   │   ├── DatabaseConnection.java # Singleton DB connection & schema init
│   │   ├── db.properties           # MySQL connection configuration
│   │   └── schema.sql              # Full database schema with views
│   ├── enums/
│   │   ├── EmploymentType.java     # PERMANENT, CONTRACT
│   │   ├── MaritalStatus.java      # SINGLE, MARRIED
│   │   └── StaffCategory.java      # ADMINISTRATIVE, FACULTY
│   ├── exceptions/                 # Custom business rule exceptions
│   │   ├── ContractCreationException.java
│   │   ├── EmployeeNotFoundException.java
│   │   ├── InvalidDateException.java
│   │   ├── InvalidEmployeeDataException.java
│   │   ├── InvalidSalaryConfigException.java
│   │   ├── MissingContractException.java
│   │   ├── PayrollProcessingException.java
│   │   └── SalaryDecreaseException.java
│   ├── model/                      # Domain entities
│   │   ├── Child.java
│   │   ├── Contract.java
│   │   ├── Employee.java
│   │   ├── Payment.java
│   │   └── SalaryConfig.java
│   ├── payroll/
│   │   ├── PayrollReport.java      # Aggregated payroll results
│   │   └── PayrollService.java     # Core payroll processing logic
│   ├── service/
│   │   └── ReportService.java      # Report generation utilities
│   ├── util/
│   │   ├── Constants.java          # Salary percentages & rules
│   │   ├── DateUtil.java           # Date helper methods
│   │   └── ValidationUtil.java     # Input validation
│   └── web/                        # Servlet controllers
│       ├── ActiveEmployeesWithPayServlet.java
│       ├── AppStartupListener.java
│       ├── EmployeeDetailServlet.java
│       ├── EmployeeEditServlet.java
│       ├── EmployeeListServlet.java
│       ├── EmployeePayServlet.java
│       ├── EmployeeService.java
│       ├── HireContractEmployeeServlet.java
│       ├── HireEmployeeServlet.java
│       ├── SalaryCalculator.java
│       ├── SalaryConfigServlet.java
│       ├── SalaryHistoryServlet.java
│       └── SalaryOverviewServlet.java
├── web/
│   ├── WEB-INF/
│   │   ├── web.xml                             # Deployment descriptor
│   │   ├── employee-list.jsp
│   │   ├── employee-view.jsp
│   │   ├── employee-edit.jsp
│   │   ├── employee-hire.jsp
│   │   ├── employee-hire-contract.jsp
│   │   ├── employee-terminate.jsp
│   │   ├── employee-active-with-pay.jsp
│   │   ├── employee-pay.jsp
│   │   ├── salary-config.jsp
│   │   ├── salary-overview.jsp
│   │   └── salary-history.jsp
│   └── index.jsp                               # Homepage
└── lib/                                        # External JARs
    ├── javax.annotation.jar
    ├── javax.servlet.jar
    ├── javax.servlet.jsp.jar
    └── javax.servlet.jsp.jstl.jar
```

---

## Database Schema

The application uses a MySQL database named **`hy360_payroll`**. The schema is automatically created on first startup via `schema.sql`.

### Entity-Relationship Overview

```
┌──────────────┐       ┌──────────────┐
│   employee   │1─────*│    child     │
│              │       └──────────────┘
│              │1─────*┌──────────────┐
│              │       │   contract   │
│              │       └──────────────┘
│              │1─────*┌──────────────┐
│              │       │   payment    │
└──────────────┘       └──────────────┘

┌─────────────────┐
│  salary_config   │  (standalone config table)
└─────────────────┘
```

### Tables

#### `employee`

| Column               | Type                                   | Description                        |
|----------------------|----------------------------------------|------------------------------------|
| `employee_id`        | INT, AUTO_INCREMENT, PK                | Unique identifier                  |
| `first_name`         | VARCHAR(50), NOT NULL                  | First name                         |
| `last_name`          | VARCHAR(50), NOT NULL                  | Last name                          |
| `phone`              | VARCHAR(20)                            | Phone number                       |
| `address`            | VARCHAR(200)                           | Address                            |
| `bank_account_number`| VARCHAR(34), NOT NULL                  | Bank account (IBAN)                |
| `bank_name`          | VARCHAR(100), NOT NULL                 | Bank name                          |
| `marital_status`     | ENUM('single','married'), DEFAULT 'single' | Marital status                 |
| `start_date`         | DATE, NOT NULL                         | Employment start (must be 1st of month) |
| `end_date`           | DATE, nullable                         | Employment end date                |
| `department`         | VARCHAR(100)                           | Department name                    |
| `employment_type`    | ENUM('permanent','contract'), NOT NULL | Employment type                    |
| `staff_category`     | ENUM('administrative','faculty'), NOT NULL | Staff category                  |
| `is_active`          | TINYINT, DEFAULT 1                     | Active status flag                 |

**Constraints:**
- `start_date` must be the 1st of a month
- `end_date` must be >= `start_date` (if set)

#### `child`

| Column        | Type                    | Description                         |
|---------------|-------------------------|-------------------------------------|
| `child_id`    | INT, AUTO_INCREMENT, PK | Unique identifier                   |
| `employee_id` | INT, NOT NULL, FK       | References `employee.employee_id`   |
| `birth_date`  | DATE, NOT NULL          | Child's date of birth               |

Used for calculating family allowance (5% of base salary per minor child under 18).

#### `contract`

| Column               | Type                    | Description                         |
|----------------------|-------------------------|-------------------------------------|
| `contract_id`        | INT, AUTO_INCREMENT, PK | Unique identifier                   |
| `employee_id`        | INT, NOT NULL, FK       | References `employee.employee_id`   |
| `contract_start_date`| DATE, NOT NULL          | Contract start (must be 1st of month)|
| `contract_end_date`  | DATE, NOT NULL          | Contract end date                   |
| `fixed_salary`       | DECIMAL(10,2), NOT NULL | Monthly salary for this contract    |
| `is_active`          | TINYINT, DEFAULT 1      | Active contract flag                |

**Constraints:**
- `contract_end_date` must be after `contract_start_date`
- `contract_start_date` must be the 1st of a month
- `fixed_salary` must be >= 0

#### `payment`

| Column              | Type                    | Description                          |
|---------------------|-------------------------|--------------------------------------|
| `payment_id`        | INT, AUTO_INCREMENT, PK | Unique identifier                    |
| `employee_id`       | INT, NOT NULL, FK       | References `employee.employee_id`    |
| `payment_date`      | DATE, NOT NULL          | Payment date (last day of month)     |
| `base_amount`       | DECIMAL(10,2)           | Base salary component                |
| `years_service_bonus`| DECIMAL(10,2)          | Seniority bonus component            |
| `family_allowance`  | DECIMAL(10,2)           | Family allowance component           |
| `special_allowance` | DECIMAL(10,2)           | Research or library allowance        |

Each row stores a complete monthly payment breakdown for audit purposes.

#### `salary_config`

| Column              | Type                                        | Description                         |
|---------------------|---------------------------------------------|-------------------------------------|
| `config_id`         | INT, AUTO_INCREMENT, PK                     | Unique identifier                   |
| `staff_category`    | ENUM('administrative','faculty')            | Staff category                      |
| `employment_type`   | ENUM('permanent','contract')                | Employment type                     |
| `base_salary`       | DECIMAL(10,2), NOT NULL                     | Base monthly salary                 |
| `research_allowance`| DECIMAL(10,2), nullable                     | Research allowance (permanent faculty)|
| `library_allowance` | DECIMAL(10,2), nullable                     | Library allowance (contract faculty) |
| `effective_date`    | DATE, NOT NULL                              | Date this config takes effect        |
| `is_current`        | TINYINT, DEFAULT 0                          | Whether this is the active config    |

### Database Views

| View                       | Purpose                                                       |
|----------------------------|---------------------------------------------------------------|
| `employee_basic_details`   | Employee data joined with salary config and minor children count |
| `active_employee_salaries` | Active employees with their base salary and special allowances |
| `employee_payment_summary` | Aggregated payment history (min, max, avg, total per employee) |

---

## Salary Calculation Rules

### Formula

```
Total Monthly Salary = Base Salary
                     + Seniority Bonus
                     + Family Allowance
                     + Special Allowance
```

### Component Breakdown

| Component            | Rule                                                                 |
|----------------------|----------------------------------------------------------------------|
| **Base Salary**      | Permanent staff: from `salary_config` table. Contract staff: from `contract.fixed_salary` |
| **Seniority Bonus**  | Permanent staff only. `base_salary x 0.15 x (years_of_service - 1)`. Applies after 1st year. |
| **Family Allowance** | 5% of base salary if married (spouse). + 5% of base salary per minor child (under 18). |
| **Special Allowance**| Permanent Faculty: `research_allowance`. Contract Faculty: `library_allowance`. Administrative: none. |

### Business Rules

- Salaries **can never decrease** between periods
- Start dates must always be the **1st of a month**
- End dates must be the **last day of a month**
- Contract employees must have an **active contract** to receive payment
- No retroactive hiring (cannot hire in past months)

---

## Installation & Setup

### Prerequisites

- **Java JDK 8** or higher
- **Apache Tomcat 8.5+**
- **MySQL 5.7+** (or MySQL 8.x)
- **IntelliJ IDEA** (recommended, with Smart Tomcat plugin)

### Step 1: Clone the Repository

```bash
git clone https://github.com/<your-username>/hy360-payroll.git
cd hy360-payroll/src_final
```

### Step 2: Set Up MySQL

1. Install and start MySQL server.
2. Create a database user (or use `root`):

```sql
CREATE DATABASE IF NOT EXISTS hy360_payroll
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

> The application will automatically create the database and all tables on first startup, but you can create it manually if preferred.

3. Update the database connection settings in `src/database/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/hy360_payroll?useSSL=false&serverTimezone=UTC
db.user=root
db.password=your_password_here
db.driver=com.mysql.cj.jdbc.Driver
```

### Step 3: Add MySQL JDBC Driver

Download the [MySQL Connector/J 8.0.33](https://dev.mysql.com/downloads/connector/j/) JAR and place it in the `lib/` directory (or ensure it is on Tomcat's classpath).

### Step 4: Configure Tomcat

#### Option A: IntelliJ IDEA with Smart Tomcat (Recommended)

1. Open the project in IntelliJ IDEA.
2. Install the **Smart Tomcat** plugin (Settings > Plugins).
3. Go to **Run > Edit Configurations > + > Smart Tomcat**.
4. Set:
   - **Tomcat Server**: Point to your local Tomcat installation
   - **Deployment Directory**: `web/`
   - **Context Path**: `/` (or `/hy360`)
   - **Classpath**: Ensure `src/` and all JARs in `lib/` are included
5. Click **Run**.

#### Option B: Manual Tomcat Deployment

1. Compile the Java sources in `src/` against the JARs in `lib/`.
2. Package the application as a WAR file with:
   - Compiled `.class` files in `WEB-INF/classes/`
   - JARs (including MySQL connector) in `WEB-INF/lib/`
   - JSP files and `web.xml` in `WEB-INF/`
3. Deploy the WAR to Tomcat's `webapps/` directory.
4. Start Tomcat.

### Step 5: Access the Application

Open your browser and navigate to:

```
http://localhost:8080/
```

On first startup the application will:
1. Create all database tables and views from `schema.sql`
2. Insert sample employees and salary configurations
3. Compute historical payroll records for all employees from their start dates to the present month

---

## Usage Guide

### Homepage

The homepage (`index.jsp`) provides navigation links to all major sections of the application.

### Managing Employees

#### Hire a Permanent Employee
1. Navigate to **Hire Permanent Employee**
2. Fill in personal details (name, phone, address, bank info)
3. Select department, staff category, and marital status
4. Set the start date (must be the 1st of a month)
5. Optionally add children (for family allowance)
6. Submit the form

#### Hire a Contract Employee
1. Navigate to **Hire Contract Employee**
2. Fill in personal details
3. Set contract start date, end date, and fixed salary
4. Submit the form

#### View / Edit Employee
1. Go to **Employee List** to see all employees
2. Click an employee name to view their full details and current salary breakdown
3. Use the **Edit** button to modify employee information
4. Use the **Terminate** button to set an end date

### Salary Configuration

1. Navigate to **Salary Configuration**
2. View current base salaries for each category/type combination:
   - Administrative Permanent
   - Administrative Contract
   - Faculty Permanent (includes research allowance)
   - Faculty Contract (includes library allowance)
3. Update values and set an effective date
4. Submit to save changes

### Viewing Salaries

#### Salary Overview
- Shows all active employees with their calculated total salary
- Displays min, max, and average salary statistics

#### Active Employees with Pay
- View active employees for a specific date
- See full salary breakdown per employee

#### Individual Employee Pay
- Select an employee to see their detailed salary calculation
- View complete payment history with all components

### Salary History
- Compare salaries across different time periods
- View monthly trends and changes
- Analyze payroll costs per category

---

## API Endpoints

All endpoints are served by Java Servlets mapped in `web.xml`.

| Method | URL Pattern              | Servlet                          | Description                                |
|--------|--------------------------|----------------------------------|--------------------------------------------|
| GET    | `/`                      | `index.jsp`                      | Homepage with navigation                   |
| GET    | `/employees`             | `EmployeeListServlet`            | List all employees                         |
| GET    | `/employees/hire`        | `HireEmployeeServlet`            | Show permanent hire form                   |
| POST   | `/employees/hire`        | `HireEmployeeServlet`            | Process permanent hire                     |
| GET    | `/employees/hire-contract`| `HireContractEmployeeServlet`   | Show contract hire form                    |
| POST   | `/employees/hire-contract`| `HireContractEmployeeServlet`   | Process contract hire                      |
| GET    | `/employees/view`        | `EmployeeDetailServlet`          | View employee details (`?id=`)             |
| GET    | `/employees/edit`        | `EmployeeEditServlet`            | Show edit form (`?id=`)                    |
| POST   | `/employees/edit`        | `EmployeeEditServlet`            | Process employee edit                      |
| GET    | `/employees/active`      | `ActiveEmployeesWithPayServlet`  | Active employees with salary for a date    |
| GET    | `/employees/pay`         | `EmployeePayServlet`             | Salary breakdown & payment history (`?id=`)|
| GET    | `/salary/config`         | `SalaryConfigServlet`            | View salary configuration                  |
| POST   | `/salary/config`         | `SalaryConfigServlet`            | Update salary configuration                |
| GET    | `/salary/history`        | `SalaryHistoryServlet`           | Salary history and trends                  |
| GET    | `/salaries/overview`     | `SalaryOverviewServlet`          | Salary overview with statistics            |

---

## Architecture

The application follows the **MVC (Model-View-Controller)** pattern with a clear layered architecture:

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                     │
│              JSP Pages (web/WEB-INF/*.jsp)               │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                    Controller Layer                       │
│               Servlets (src/web/*Servlet.java)           │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                    Service Layer                          │
│  EmployeeService, SalaryCalculator, PayrollService,      │
│  ReportService                                           │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                 Data Access Layer (DAO)                   │
│    EmployeeDAO, ContractDAO, ChildDAO, PaymentDAO,       │
│    SalaryConfigDAO  (interfaces + JDBC implementations)  │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                      Database                            │
│               MySQL (hy360_payroll)                       │
└─────────────────────────────────────────────────────────┘
```

### Key Design Decisions

- **DAO Pattern**: Interfaces separate business logic from data access, making the persistence layer swappable.
- **Singleton Database Connection**: `DatabaseConnection` uses the singleton pattern for centralized connection management and automatic schema initialization.
- **Custom Exceptions**: Dedicated exception classes (`SalaryDecreaseException`, `MissingContractException`, etc.) provide clear error semantics for business rule violations.
- **Auto-initialization**: On first startup, `AppStartupListener` triggers full database setup and historical payroll computation.
- **Constants class**: All salary percentages (seniority bonus rate, family allowance rate, etc.) are centralized in `Constants.java` for easy adjustment.

---

## Sample Data

The application ships with sample data inserted on first run:

### Employees

| ID | Name                    | Type      | Category       | Status  | Start Date  |
|----|-------------------------|-----------|----------------|---------|-------------|
| 1  | Giorgos Papadopoulos    | Permanent | Administrative | Married | 2020-01-01  |
| 2  | Maria Ioannidou         | Contract  | Faculty        | Single  | 2024-09-01  |
| 3  | Nikos Kazantzakis       | Permanent | Faculty        | Married | 2015-01-01  |

### Default Salary Configuration (effective 2025-01-01)

| Category       | Type      | Base Salary | Research Allowance | Library Allowance |
|----------------|-----------|------------:|-------------------:|------------------:|
| Administrative | Permanent |    1,200.00 |                  - |                 - |
| Administrative | Contract  |    1,000.00 |                  - |                 - |
| Faculty        | Permanent |    1,800.00 |             300.00 |                 - |
| Faculty        | Contract  |    1,500.00 |                  - |            200.00 |

---

## License

- This project was developed as part of the **HY360 course** (Files and Databases) at the University of Crete, Department of Computer Science.

