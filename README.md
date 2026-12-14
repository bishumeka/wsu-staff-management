# WSU Staff Management (HR) System

- **Course:** Java Programming (CoSc3053)
- **Group:** Group 7
- **Stack:** Java, JavaFX (FXML & CSS), MySQL, JDBC, Apache Maven

## Project Status
- [ ] Phase 1: Database setup (`database/wsu_hr_db.sql`)
- [ ] Phase 2: Maven configuration, `DBConnection`, security & session utilities
- [ ] Phase 3: OOP models, DAO layer, and service layer (transactions)
- [ ] Phase 4: JavaFX FXML views, controllers, CSS styling, and CSV reports
- [ ] Phase 5: Testing, desktop launcher icon, and final report

## Notes
- Run `database/wsu_hr_db.sql` in MySQL (VS Code Database Client, MySQL CLI, or XAMPP/phpMyAdmin).
- Keep your real database password inside `src/main/resources/db.properties` (ignored by Git).


## Git Commit Reminder
- Commit after every completed screen or feature (`git add .` -> `git commit -m "Phase X: <short summary>"` -> `git push`).
- Keep `src/main/resources/db.properties` untracked; update `db.properties.example` if new config keys are added.
- Suggested upcoming commits:
  - `Phase 4.1: Add CSS theme and CSV ReportGenerator`
  - `Phase 4.2: Implement Login and role-aware Dashboard screens`
  - `Phase 4.3: Implement Staff CRUD and Search module`
  - `Phase 4.4: Implement Departments, Positions, Leave, and User modules`
  - `Phase 4.5: Implement Staff Information Report and CSV export`
  - `Phase 5: Complete testing checklist, desktop launcher, and final report`