#!/bin/bash
# Simple Git Profile Manager Launcher
# Usage: git-profile-start

PROJECT_DIR="D:/Personal Projects/git-credential-toggler"

if [ ! -d "$PROJECT_DIR" ]; then
    echo "Error: Git Profile Manager not found at $PROJECT_DIR"
    exit 1
fi

cd "$PROJECT_DIR"
mvn compile >/dev/null 2>&1
mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"
