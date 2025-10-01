# Git Profile Manager Launcher Script
# This script can be run from any directory to start the Git Profile Manager application

param(
    [switch]$Help
)

if ($Help) {
    Write-Host "Git Profile Manager Launcher" -ForegroundColor Green
    Write-Host "=============================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Usage: .\start-git-profile-manager.ps1"
    Write-Host "       .\start-git-profile-manager.ps1 -Help"
    Write-Host ""
    Write-Host "This script will:"
    Write-Host "1. Navigate to the Git Profile Manager directory"
    Write-Host "2. Compile the project if needed"
    Write-Host "3. Start the JavaFX application"
    Write-Host ""
    Write-Host "Requirements:"
    Write-Host "- Java 17 or higher"
    Write-Host "- Maven 3.6 or higher"
    Write-Host "- Git Profile Manager project in the expected location"
    exit 0
}

# Define the project directory
$ProjectDir = "D:\Personal Projects\git-credential-toggler"

# Check if the project directory exists
if (-not (Test-Path $ProjectDir)) {
    Write-Error "Project directory not found: $ProjectDir"
    Write-Host "Please update the `$ProjectDir variable in this script to point to your Git Profile Manager project."
    exit 1
}

# Check if Maven is available
try {
    $mvnVersion = mvn -version 2>$null
    if ($LASTEXITCODE -ne 0) {
        throw "Maven not found"
    }
} catch {
    Write-Error "Maven is not installed or not in PATH. Please install Maven and try again."
    exit 1
}

# Check if Java is available
try {
    $javaVersion = java -version 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "Java not found"
    }
} catch {
    Write-Error "Java is not installed or not in PATH. Please install Java 17+ and try again."
    exit 1
}

Write-Host "Starting Git Profile Manager..." -ForegroundColor Green
Write-Host "Project directory: $ProjectDir" -ForegroundColor Yellow

# Navigate to project directory
Set-Location $ProjectDir

# Compile the project
Write-Host "Compiling project..." -ForegroundColor Yellow
mvn compile

if ($LASTEXITCODE -ne 0) {
    Write-Error "Compilation failed. Please check the error messages above."
    exit 1
}

# Start the application
Write-Host "Starting application..." -ForegroundColor Yellow
mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"

if ($LASTEXITCODE -ne 0) {
    Write-Error "Failed to start application. Please check the error messages above."
    exit 1
}
