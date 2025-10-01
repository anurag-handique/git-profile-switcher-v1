@echo off
REM Simple Git Profile Manager Launcher
REM Usage: git-profile-start

set "PROJECT_DIR=D:\Personal Projects\git-credential-toggler"

if not exist "%PROJECT_DIR%" (
    echo Error: Git Profile Manager not found at %PROJECT_DIR%
    pause
    exit /b 1
)

echo Starting Git Profile Manager...
cd /d "%PROJECT_DIR%"
echo Running: mvn compile
mvn compile >nul 2>&1
if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)
echo Compilation successful!
echo Running: mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"
mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"