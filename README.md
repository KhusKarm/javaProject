# ShopManager — Java Full-Stack Shop Management System

A **100% Java-based** full-stack web application for managing shop inventory, incoming stock, customer billing/sales, returns, suppliers, financial calculations, and role-based user access.

---

## Features

- **Dashboard (`/`):** Real-time overview of total & today's revenue, net profit, stock spend, inventory valuation (cost & retail), low-stock alerts, and recent sales.
- **Product & Inventory Management (`/products`):** Add, edit, search, and delete products with SKU, category, cost price, selling price, unit margin, and low-stock threshold alerts.
- **Stock In (`/stock-in`):** Record incoming stock batches from suppliers, automatically update inventory quantities, calculate total purchase cost, and optionally update default cost prices.
- **Supplier Directory (`/suppliers`):** Save and manage wholesale suppliers with autocomplete selection in Stock In.
- **Sales & Billing (`/sales/new`):** Create multi-item customer bills with live subtotal, discount (%), tax/GST (%), and grand total previews, server-side stock validation, automatic stock deduction, and net profit calculation.
- **Invoices & PDF Export (`/sales/{id}`, `/sales/{id}/pdf`):** View printable receipts or download `.pdf` invoices generated with OpenPDF.
- **Sale Returns / Refunds (`/sales/{id}/return`):** Mark an invoice as `RETURNED`, automatically restoring sold quantities back into inventory and excluding it from revenue/profit totals.
- **Reports & CSV Export (`/reports`):** Filter sales by date range, view completed/returned counts, revenue, cost of goods, net profit, top-selling products, and export to `.csv`.
- **Role-Based Authentication (`/login`, `/users`):** Spring Security form login with BCrypt password hashing and two roles:
  - **`ADMIN`:** Full access (Products add/edit/delete, Stock In, Suppliers, Reports, User Management, Sale Returns).
  - **`CASHIER`:** View dashboard/products, create sales, view/print/download invoices.

---

## Tech Stack

- **Language:** Java 21
- **Backend:** Spring Boot 4.2.0 (Spring WebMVC, Spring Data JPA, Spring Security, Bean Validation)
- **Frontend:** Thymeleaf + Bootstrap 5.3 + Bootstrap Icons
- **Database:** H2 (file-based persistence at `./data/shopdb`)
- **PDF Generation:** OpenPDF 2.0.3
- **Build Tool:** Maven Wrapper (`mvnw.cmd` / `mvnw`)

---

## Prerequisites

- **Java JDK 21** or newer (`java -version`)
- **Git** (optional, for cloning)
- *No separate Maven or database installation is required* — the Maven Wrapper and H2 database are included.

---

## How to Run on Your System

1. **Clone the repository:**
   ```bash
   git clone https://github.com/KhusKarm/javaProject.git
   cd javaProject
   ```

2. **Start the application:**
   - **Windows (PowerShell / CMD):**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - **macOS / Linux:**
     ```bash
     ./mvnw spring-boot:run
     ```

3. **Open in your browser:**
   Go to [http://localhost:8080](http://localhost:8080)

---

## Default Login Accounts

On first startup, sample products, suppliers, a sample invoice, and two default user accounts are automatically created:

| Role | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` |
| **Cashier** | `cashier` | `cashier123` |

> **Tip:** Log in as `admin` and open **Users** (`/users`) to create new accounts, disable users, or change passwords.

---

## Running Tests

- **Windows:**
  ```powershell
  .\mvnw.cmd test
  ```
- **macOS / Linux:**
  ```bash
  ./mvnw test
  ```

---

## H2 Database Console (Optional)

While the app is running, you can inspect the database at [http://localhost:8080/h2-console](http://localhost:8080/h2-console):

- **JDBC URL:** `jdbc:h2:file:./data/shopdb`
- **Username:** `sa`
- **Password:** *(leave blank)*

---

## Project Structure

```text
src/main/java/com/shop/management/
├── config/          # SecurityConfig, DataInitializer
├── controller/      # Dashboard, Product, StockIn, Supplier, Sale, Report, User, Auth
├── model/           # Product, StockIn, Supplier, Sale, SaleItem, AppUser
├── repository/      # Spring Data JPA repositories
└── service/         # Business logic, calculations, PDF & CSV generation
src/main/resources/
├── application.properties
└── templates/       # Thymeleaf HTML views (dashboard, products, stock-in, sales, reports, users, suppliers, login)
```
