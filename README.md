# Athena Library Management System

Repository: `library-management-system`

A full-stack Library Management System with a **JavaFX** desktop frontend (FXML + CSS) and a **Spring Boot** REST API backend backed by **MySQL** and **Spring Data JPA / Hibernate**.

## Project Structure

```text
library-management-app/
├── backend/                 # Spring Boot 3.4 + Spring Security (JWT + BCrypt) + JPA
├── frontend/                # JavaFX 21 Desktop App (FXML, CSS, HttpClient API layer)
├── database/                # MySQL schema.sql & seed.sql
├── API_DOCS.md              # REST API reference & curl examples
└── README.md                # Setup and run instructions
```

## Features

- **Authentication & RBAC**: Admin, Librarian, and Member roles with JWT security and BCrypt passwords.
- **Book Catalogue**: Search, filters, categories, live copy availability status, and pagination.
- **Physical Copy Management**: Barcodes, conditions, statuses (Available, Issued, Reserved, Maintenance, Lost).
- **Circulation Management**: Issue, return, renew loans with configurable loan duration and limits.
- **Fines Tracking**: Automatic overdue fine calculation on late return + manual fines, payment, and waiver.
- **Reservation System**: Queue positions, hold deadlines, and automatic reservation promotion on book return.
- **Feedback & Reviews**: Members submit ratings (1-5★), suggestions, and complaints by category; Admins/Librarians review, respond, and resolve them.
- **Real-Time Reports**: Overdue item alerts, borrowing activity log, and dashboard counters.


- **Java Development Kit (JDK) 21+**
- **Apache Maven 3.9+** (or Maven Wrapper)
- **MySQL Server 8.0+**

## 1. Database Setup (MySQL)

1. Start your MySQL server.
2. Run the schema and sample data scripts (or let Spring Boot auto-create tables and seed data on startup):
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```

## 2. Environment Variables

Configure database and JWT settings via environment variables (defaults are provided for local development in `backend/src/main/resources/application.yml`):

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/library_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(empty)* |
| `JWT_SECRET` | HS256 secret (32+ chars) | Dev key in `application.yml` |
| `SERVER_PORT` | Backend HTTP port | `8080` |
| `SEED_ENABLED` | Seed demo users & books | `true` |
| `LIBRARY_API_URL` | Backend API base URL for JavaFX | `http://localhost:8080/api` |

## 3. Quick Run (One-Click or VS Code)

You can launch using any of the following methods:

### Method A: In VS Code (Recommended)
1. Open this folder in VS Code:
   ```powershell
   code C:\Users\DELL\.gemini\antigravity\scratch\library-management-app
   ```
2. Open **Terminal** menu -> **Run Task...**
3. Select **Run Backend (Spring Boot)**, then run **Run Frontend (JavaFX)**.

### Method B: Double-Click Batch Files or PowerShell Scripts
- **Backend**: Double-click `run-backend.bat` (or run `./run-backend.ps1` in PowerShell).
- **Frontend**: Double-click `run-frontend.bat` (or run `./run-frontend.ps1` in PowerShell).

*(The scripts automatically detect Maven from your system or IntelliJ IDEA without manual PATH configuration.)*

### Method C: Manual Terminal Commands
Terminal 1 (Backend):
```powershell
cd backend
mvn spring-boot:run
```

Terminal 2 (Frontend):
```powershell
cd frontend
mvn javafx:run
```

### Running Backend Tests
The test suite uses an H2 in-memory database in MySQL compatibility mode (`application-test.yml`):
```powershell
cd backend
mvn test
```

## Default Demo Accounts

When `SEED_ENABLED=true`, `DataInitializer` automatically ensures demo accounts with active BCrypt-hashed credentials:

| Role | Email | Password | Details |
|---|---|---|---|
| **Admin** | `admin@library.com` | `admin123` | Full system settings, reports, staff management |
| **Librarian** | `librarian@library.com` | `librarian123` | Circulation, catalogue, fines, reservations |
| **Student** | `student@library.com` | `student123` | Student portal, borrow books, reservations, feedback |
| **Faculty** | `faculty@library.com` | `faculty123` | Faculty portal, borrowing, recommendations |

---

## 5. Push to GitHub

This repository is already configured with a `.gitignore` and ready for GitHub:

1. Create a new repository on [GitHub](https://github.com/new) (e.g. `library-management-system`).
2. Run the following commands in the project folder:
   ```powershell
   cd C:\Users\DELL\.gemini\antigravity\scratch\library-management-app

   # Add your GitHub repository URL:
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git

   # Push to main branch:
   git branch -M main
   git push -u origin main
   ```
# library-management-system
