# Simple Git Profile Manager Launcher
# Usage: git-profile-start

$ProjectDir = "D:\Personal Projects\git-credential-toggler"

if (-not (Test-Path $ProjectDir)) {
    Write-Error "Git Profile Manager not found at $ProjectDir"
    exit 1
}

Set-Location $ProjectDir
mvn compile *>$null
mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"
