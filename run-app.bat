@echo off
cd /d "%~dp0"
if not exist "target\wsu-staff-management-1.0.0.jar" (
    call mvn clean package
)
start "" javaw --module-path "target\lib" --add-modules javafx.controls,javafx.fxml -cp "target\wsu-staff-management-1.0.0.jar;target\lib\*" edu.wsu.hr.app.Launcher
