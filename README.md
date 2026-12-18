# WSU Staff Management (HR) System

A desktop application for managing academic and administrative staff records at **Wolaita Sodo University** — departments, positions and salary grades, leave requests, user accounts, and exportable staff reports.

- **Course:** Java Programming (CoSc3053), Department of Computer Science
- **Team:** Group 7
- **Stack:** Java 21, JavaFX 21 (FXML + CSS), MySQL, JDBC, Apache Maven, jBCrypt

## Features

- **Secure login** with BCrypt-hashed passwords and role-based access (`ADMIN` / `STAFF`)
- **Dashboard** with live counts: total staff, active staff, staff on leave, pending leave requests
- **Staff management:** register, search, update and delete staff records
- **Departments and positions:** manage departments and positions with base salaries and employment types
- **Leave requests:** submit requests; admins approve or reject them, and the staff member's status updates automatically (done inside a database transaction)
- **User accounts (admin only):** create and manage system users
- **Reports:** filter staff data and export it as **CSV** or **TXT** (saved to `exports/`)

### Roles

| Action | ADMIN | STAFF |
|---|:---:|:---:|
| View, add and update staff, departments, positions | ✅ | ✅ |
| Submit leave requests | ✅ | ✅ |
| Export reports | ✅ | ✅ |
| Delete records | ✅ | ❌ |
| Approve / reject leave | ✅ | ❌ |
| Manage user accounts | ✅ | ❌ |

## Screenshots

<!-- Add your own screenshots to a docs/screenshots/ folder and link them here. -->
| Login | Dashboard |
|---|---|
| ![Login](docs/screenshots/login.png) | ![Dashboard](docs/screenshots/dashboard.png) |

| Staff Management | Leave Requests |
|---|---|
| ![Staff](docs/screenshots/staff.png) | ![Leaves](docs/screenshots/leaves.png) |

## Requirements

- JDK **21**
- Apache Maven 3.9+
- MySQL Server 8+ (or XAMPP with MySQL)

## Setup

### 1. Create the database

Run `database/wsu_hr_db.sql` in MySQL (MySQL CLI, phpMyAdmin/XAMPP, or the VS Code Database Client):

```bash
mysql -u root -p < database/wsu_hr_db.sql
```

This creates the `wsu_hr_db` database with its tables and sample data.

### 2. Configure the connection

Copy the example file and enter your own MySQL password:

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Then edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://127.0.0.1:3306/wsu_hr_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Addis_Ababa
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

> `db.properties` is listed in `.gitignore`, so your real password is never committed.
> የግል ፓስዋርድ እዚህ ጋር ማስገባት ግዴታ ነው።

### 3. Build and run

```bash
mvn clean package        # compiles and copies dependencies to target/lib
mvn javafx:run           # launches the app
```

On Windows you can also double-click **`run-app.bat`** (it builds first if needed).
To create a desktop shortcut with the project icon, run `scripts/setup-desktop-app.ps1` in PowerShell.

## Demo accounts

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `staff1` | `staff123` | STAFF |

The SQL file stores placeholder hashes; on first launch the app replaces them with real BCrypt hashes (`PasswordInitializer`). **Change these passwords before any real use.**

## Project structure

```
wsu-staff-management/
├── database/wsu_hr_db.sql        # schema + sample data
├── Documentation/                # technical report (.docx) and presentation (.pptx)
├── exports/                      # generated CSV / TXT reports
├── scripts/setup-desktop-app.ps1 # desktop shortcut + icon (Windows)
├── run-app.bat                   # Windows launcher
├── pom.xml
└── src/main/
    ├── java/edu/wsu/hr/
    │   ├── app/          # Main (JavaFX Application) and Launcher
    │   ├── controller/   # FXML controllers (Login, Dashboard, Staff, Department, Position, Leave, User, Report)
    │   ├── dao/          # JDBC data access (one DAO per table)
    │   ├── model/        # Person, Staff, User, Department, Position, LeaveRequest
    │   ├── service/      # AuthService, StaffService, LeaveService (transactions)
    │   ├── report/       # ReportGenerator (CSV / TXT)
    │   └── util/         # DBConnection, SceneSwitcher, SessionManager, PasswordUtil, AlertUtil
    └── resources/
        ├── fxml/         # login, dashboard, staff, departments, positions, leaves, users, reports
        ├── css/style.css # shared theme
        └── images/       # application icon
```

## Architecture

The app follows a layered design: **FXML view → Controller → Service → DAO → MySQL**. `SceneSwitcher` loads each FXML screen and keeps the window size and maximized state when moving between screens. `SessionManager` holds the signed-in user for role checks.

## Project status

- [x] Phase 1: Database setup (`database/wsu_hr_db.sql`)
- [x] Phase 2: Maven configuration, `DBConnection`, security and session utilities
- [x] Phase 3: OOP models, DAO layer, and service layer (transactions)
- [x] Phase 4: JavaFX FXML views, controllers, CSS styling, and CSV reports
- [ ] Phase 5: Testing and final report polish

## Documentation

The full technical report and presentation are in the [`Documentation/`](Documentation/) folder.

## Troubleshooting

- **"Database Connection Error" on start:** make sure MySQL is running and `db.properties` exists with the correct password.
- **`JavaFX runtime components are missing`:** start the app through `Launcher`, `mvn javafx:run`, or `run-app.bat`, not `Main` directly.
- **`run-app.bat` cannot find `target\lib`:** run `mvn clean package` once first.