# Ndagani Agrovet Point of Sale System

This is my CAT 1 project for ACSC 332 at Chuka University — a desktop POS system I built for Ndagani Agrovet. It handles sales at the till, keeps track of products and stock, and gives supervisors and admins a back-office for reports and management.

## What it's built with

- **Java** (JDK 25) — the whole app is written in Java
- **JavaFX** — the POS and login screens the cashier sees
- **Java Swing** — the Back-Office window for supervisors/admins
- **Java RMI** — lets remote clients talk to the shop's Head-Office service
- **MySQL 8** — where users, products, sales and sale items live
- **JDBC** — how the app actually talks to MySQL
- **Maven** — for building the project
- **IntelliJ IDEA** — the IDE I developed it in

## Who uses it

The system has three roles, and what you can do depends on who you log in as:

**Cashier** — this is the person at the counter. They ring up sales in the POS, take cash or M-Pesa, and that's mostly it. They don't see the back-office at all.

a**Supervisor** — can do everything a cashier does, plus check stock levels and use the Back-Office to manage products. They also sync data with Head Office through the RMI service.

**Administrator** — basically a supervisor with extra powers: managing products, managing user accounts, viewing sales reports and keeping an eye on low stock.

The role check happens in a few places — the dashboard only shows the buttons a role is allowed to use, and the RMI `updateStock` call re-checks credentials and refuses anyone who isn't a Supervisor or Admin.

## How the pieces fit together

There are four main components:

- **JavaFX POS Client** — the sales screen: product selection, cart, payments, receipts.
- **Swing Back-Office** — product and user management plus sales reports.
- **RMI Head-Office Service** (`HeadOfficeService`) — remote clients call `getPriceUpdates()` to pull the latest product prices and `submitDailyTotal(branchCode, date, total)` to send the day's sales total back to Head Office. Price updates travel as `PriceUpdate` objects — immutable and `Serializable`. A second service (`AgrovetService`) exposes product lookups and role-checked stock updates. Both run on the shop's side and reach MySQL through the same DAO classes the rest of the app uses.
- **MySQL Database** — four tables: `users`, `products`, `sales`, `sale_items`.

```mermaid
flowchart TD
    A[JavaFX POS Client] --> D[(MySQL Database)]
    B[Swing Back-Office Application] --> D
    C[RMI Head-Office Service] --> D
    B <-->|RMI calls| C
    A <-->|RMI calls| C
```

## Setting up the database

1. Install MySQL Server 8.x and MySQL Workbench.
2. Create a database called `ndagani_pos`.
3. Run `schema.sql` (it's in `src/main/resources/`) — it creates the `users`, `products`, `sales` and `sale_items` tables.
4. Point the app at your database in `src/main/resources/db.properties`:

   ```properties
   db.url=jdbc:mysql://localhost:3306/ndagani_pos?serverTimezone=Africa/Nairobi
   db.username=your_username
   db.password=your_password
   ```

   Keep real passwords out of git.

## Running it

1. Install JDK 25 (17+ works too) and IntelliJ IDEA.
2. Get MySQL running, create `ndagani_pos`, run `schema.sql`.
3. Open the project in IntelliJ and let Maven download the dependencies.
4. Fill in `db.properties` with your MySQL login.
5. Reload the Maven project.
6. Start the RMI server first — run `com.ndagani.rmi.RMIServer`. It registers `AgrovetService` and `HeadOfficeService` on port 1099.
7. Run `com.ndagani.app.MainApp` for the JavaFX login + POS.
8. Run `com.ndagani.app.BackOfficeFrame` when you need the Swing Back-Office.
9. Log in with an account that has the role you want to test.

## Why JDBC instead of an ORM?

I used plain **JDBC** — SQL queries and `PreparedStatement`s — rather than something like Hibernate or JPA.

An ORM maps Java objects to tables for you and saves you from writing SQL by hand. That's nice, but for this project JDBC made more sense: there are only four tables, and the important operations (saving a sale, inserting its items, updating stock) need to happen inside one transaction that I control directly. If the schema grew into lots of related entities with complicated relationships, an ORM would probably be the better call — but here JDBC keeps things lightweight and explicit.

## Package layout

- `com.ndagani.app` — entry points and the main windows
- `com.ndagani.config` — `DBConnection`, reads `db.properties` and hands out connections
- `com.ndagani.controller` — JavaFX controllers for login and POS
- `com.ndagani.dao` — `UserDAO`, `ProductDAO`, `SaleDAO`, `SalesDAO`
- `com.ndagani.model` — the data classes (User, Product, Sale, etc.)
- `com.ndagani.payment` — `CashPayment`, `MpesaPayment`, `Receipt`
- `com.ndagani.rmi` — the remote interface, its implementation and the server
- `com.ndagani.security` — `PasswordHasher`
- `com.ndagani.viewmodel` — view models backing the FXML screens

## Security notes

- Passwords aren't stored in plain text — they're hashed with salted **PBKDF2** in `PasswordHasher`.
- All database access goes through `PreparedStatement`s, so SQL injection isn't a concern.
- What you can do is limited by your role.
- Sales run inside transactions so a sale and its stock updates either both succeed or both roll back.
- Remote stock updates over RMI need valid Supervisor/Admin credentials.

## Author

- **Project:** ACSC 332 CAT 1 — EB3-74731-24_ACSC332_CAT1
- **Institution:** Chuka University
- **System:** Ndagani Agrovet Point of Sale System

