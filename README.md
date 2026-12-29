# Commission-Based Sales Staff Tracker

CGB1201 — Java Programming Project Review
Automates retail sales logging and tiered monthly commission calculation for
store managers and sales staff.

## Architecture

```
Frontend (HTML5 + CSS3 + JavaScript)
        │  HTTP / REST (JSON) + JWT
        ▼
Application Layer — Java (Spring Boot REST Controllers + Service Layer)
        │
Commission Processing Engine — tiered slab calculator (3% / 5% / 8%)
        │
Security & Authentication — JWT, Role-Based Access Control
        │  JDBC / JPA
        ▼
Data Layer — MySQL (staff, products, sales, commission_slabs, users, monthly_payroll)
```

## Project Structure

```
sales-tracker/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/salestracker/
│       ├── SalesTrackerApplication.java
│       ├── config/          SecurityConfig, AsyncConfig
│       ├── controller/      Auth, Staff, Product, Sale, Commission, Leaderboard, Payroll
│       ├── dto/              request/response objects
│       ├── exception/        custom exceptions + GlobalExceptionHandler
│       ├── model/             Person(abstract) -> User, Staff; Product, Sale, CommissionSlab, MonthlyPayroll
│       ├── repository/       Spring Data JPA repositories
│       ├── security/          JwtUtil, JwtAuthFilter, AuthenticatedUser, CurrentUserProvider
│       └── service/           business logic (CommissionService is the core engine)
│   └── src/main/resources/application.properties
├── database/
│   ├── schema.sql
│   └── seed.sql
├── frontend/
│   ├── index.html            login page
│   ├── css/style.css
│   ├── js/api.js              fetch wrapper + session/JWT handling
│   ├── js/nav.js               sidebar/topbar shell, role-aware navigation
│   └── pages/
│       ├── manager-dashboard.html, staff-management.html, product-management.html,
│       │   sales-management.html, commission-settings.html, payroll.html
│       └── staff-dashboard.html, add-sale.html, my-sales.html, my-commission.html
│       └── leaderboard.html    (shared by both roles)
└── README.md
```

## Java Concepts Used

- **OOP**: `Person` is an abstract base class extended by `User` and `Staff` (Inheritance);
  every field is private with getters/setters (Encapsulation).
- **Collections Framework**: `ArrayList` builds the commission slab-by-slab breakdown;
  `HashMap` aggregates per-staff monthly totals for the leaderboard.
- **Exception Handling**: `InvalidSalesAmountException`, `StaffNotFoundException`,
  `ProductNotFoundException`, `UnauthorizedActionException`, `InvalidCredentialsException`,
  `DuplicateRecordException`, all routed through a `GlobalExceptionHandler` that returns
  clean JSON — never a raw stack trace.
- **JDBC / JPA**: Spring Data JPA repositories over a hand-written, normalized MySQL schema
  (`spring.jpa.hibernate.ddl-auto=validate` — Hibernate never overwrites the SQL schema).
- **Multithreading**: `AuditLogService` writes an audit-trail entry after every sale on a
  background thread pool (`@Async`, `ThreadPoolTaskExecutor`), using a thread-safe
  `ConcurrentLinkedQueue`, so logging never blocks the staff member's request.

## Running the Project

### 1. Create the MySQL database

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

This creates the `sales_tracker` database with all tables, the default 3%/5%/8%
commission slabs, one manager account, three sales-staff accounts, 8 products, and
a handful of sample sales transactions.

### 2. Configure database credentials

Edit `backend/src/main/resources/application.properties` if your MySQL username/password
differ from the default `root` / `root`.

### 3. Start the Java backend

```bash
cd backend
mvn spring-boot:run
```

The API starts on **http://localhost:8080**. Health check: `GET http://localhost:8080/api/auth/login`
should return a 400/405 (not a connection error) once it's up.

### 4. Start the frontend

The frontend is static HTML/CSS/JS — serve the `frontend/` folder with any static
file server, for example:

```bash
cd frontend
python3 -m http.server 8000
```

Then open **http://localhost:8000** in your browser.

> If you serve the frontend on a different port, add it to
> `app.cors.allowed-origins` in `application.properties` and restart the backend.

### 5. Log in and test the full workflow

**Test credentials** (also shown on the login screen):

| Role         | Username   | Password    |
|--------------|------------|-------------|
| Manager      | `manager1` | `manager123`|
| Sales Staff  | `tharun`   | `staff123`  |
| Sales Staff  | `vijay`    | `staff123`  |
| Sales Staff  | `yaswanth` | `staff123`  |

**Suggested test flow:**

1. Log in as `manager1` → view the Dashboard, Staff/Product Management, Commission
   Settings (edit a slab), Leaderboard, and generate this month's Payroll → open a payslip.
2. Log out, log in as `tharun` → go to **Add Sale**, log a new transaction (pick a
   product, quantity auto-computes the amount) → check **My Sales**, **My Commission**
   (see the exact tier-by-tier breakdown), and **Leaderboard** (your rank updates live).
3. Log back in as `manager1` → the new sale appears instantly in **Sales Records** and
   the dashboard's **Recent Sales** — no page-specific caching, no dummy data.

## API Endpoints

```
POST   /api/auth/login

GET    /api/staff                      (manager)
POST   /api/staff                      (manager)
PUT    /api/staff/{id}                 (manager)
DELETE /api/staff/{id}                 (manager)

GET    /api/products/active            (both roles)
GET    /api/products                   (manager)
POST   /api/products                   (manager)
PUT    /api/products/{id}              (manager)
DELETE /api/products/{id}              (manager)

POST   /api/sales                      (sales staff — logs under their own ID)
GET    /api/sales                      (manager — all transactions)
GET    /api/sales/mine                 (sales staff — their own history)

GET    /api/commission/slabs           (both roles)
POST   /api/commission/slabs           (manager)
DELETE /api/commission/slabs/{id}      (manager)
GET    /api/commission/my-current-month (sales staff)

GET    /api/leaderboard?month=YYYY-MM  (both roles)

POST   /api/payroll/generate?month=YYYY-MM        (manager — all staff)
POST   /api/payroll/generate/{staffId}?month=...  (manager — one staff)
GET    /api/payroll/{staffId}                     (manager — history)
```

## Notes

- The staff ID on a logged sale is **always** taken from the authenticated JWT, never from
  the request body — a sales staff member cannot log a transaction under someone else's name.
- Commission is calculated **only** on the backend (`CommissionService`); the frontend's
  "live preview" on Add Sale and Commission Settings is a display estimate only — the
  authoritative number always comes from the API.
- Passwords are stored as BCrypt hashes and are never returned in any API response.
