@echo off
REM Git Profile Manager Launcher Script
REM This script can be run from any directory to start the Git Profile Manager application

if "%1"=="--help" goto :help
if "%1"=="-h" goto :help
if "%1"=="/?" goto :help

REM Define the project directory
set "PROJECT_DIR=D:\Personal Projects\git-credential-toggler"

REM Check if the project directory exists
if not exist "%PROJECT_DIR%" (
    echo Error: Project directory not found: %PROJECT_DIR%
    echo Please update the PROJECT_DIR variable in this script to point to your Git Profile Manager project.
    pause
    exit /b 1
)

REM Check if Maven is available
mvn -version >nul 2>&1
if errorlevel 1 (
    echo Error: Maven is not installed or not in PATH. Please install Maven and try again.
    pause
    exit /b 1
)

REM Check if Java is available
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH. Please install Java 17+ and try again.
    pause
    exit /b 1
)

echo ===============================================
echo           GIT PROFILE MANAGER v1.0.0
echo ===============================================
echo.
echo FEATURES:
echo • Manage multiple Git credential profiles
echo • Secure profile encryption with passphrase
echo • Cross-platform support (Windows, macOS, Linux)
echo • Easy profile switching with one click
echo • Profile audit and activity tracking
echo • Modern JavaFX user interface
echo.
echo DEVELOPER: ANurag Handique
echo VERSION: 1.0.0
echo BUILD: Java 17 + JavaFX 21
echo.
echo Project directory: %PROJECT_DIR%
echo Starting application...
echo ===============================================
echo.

REM Navigate to project directory
cd /d "%PROJECT_DIR%"

REM Compile the project
echo Compiling project...
mvn compile
if errorlevel 1 (
    echo Error: Compilation failed. Please check the error messages above.
    pause
    exit /b 1
)

REM Start the application
echo Starting application...
mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"
if errorlevel 1 (
    echo Error: Failed to start application. Please check the error messages above.
    pause
    exit /b 1
)

goto :eof

:help
echo Git Profile Manager Launcher
echo =============================
echo.
echo Usage: start-git-profile-manager.bat
echo        start-git-profile-manager.bat --help
echo.
echo This script will:
echo 1. Navigate to the Git Profile Manager directory
echo 2. Compile the project if needed
echo 3. Start the JavaFX application
echo.
echo Requirements:
echo - Java 17 or higher
echo - Maven 3.6 or higher
echo - Git Profile Manager project in the expected location
echo.
pause
exit /b 0
