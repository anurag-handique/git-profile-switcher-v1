#!/bin/bash
# Git Profile Manager Launcher Script
# This script can be run from any directory to start the Git Profile Manager application

# Define the project directory
PROJECT_DIR="D:/Personal Projects/git-credential-toggler"

# Function to show help
show_help() {
    echo "Git Profile Manager Launcher"
    echo "============================="
    echo ""
    echo "Usage: ./start-git-profile-manager.sh"
    echo "       ./start-git-profile-manager.sh --help"
    echo ""
    echo "This script will:"
    echo "1. Navigate to the Git Profile Manager directory"
    echo "2. Compile the project if needed"
    echo "3. Start the JavaFX application"
    echo ""
    echo "Requirements:"
    echo "- Java 17 or higher"
    echo "- Maven 3.6 or higher"
    echo "- Git Profile Manager project in the expected location"
    exit 0
}

# Check for help flag
if [[ "$1" == "--help" || "$1" == "-h" ]]; then
    show_help
fi

# Check if the project directory exists
if [ ! -d "$PROJECT_DIR" ]; then
    echo "Error: Project directory not found: $PROJECT_DIR"
    echo "Please update the PROJECT_DIR variable in this script to point to your Git Profile Manager project."
    exit 1
fi

# Check if Maven is available
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed or not in PATH. Please install Maven and try again."
    exit 1
fi

# Check if Java is available
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH. Please install Java 17+ and try again."
    exit 1
fi

echo "Starting Git Profile Manager..."
echo "Project directory: $PROJECT_DIR"

# Navigate to project directory
cd "$PROJECT_DIR"

# Compile the project
echo "Compiling project..."
mvn compile

if [ $? -ne 0 ]; then
    echo "Error: Compilation failed. Please check the error messages above."
    exit 1
fi

# Start the application
echo "Starting application..."
mvn exec:java "-Dexec.mainClass=com.gitprofilemanager.GitProfileManagerApp"

if [ $? -ne 0 ]; then
    echo "Error: Failed to start application. Please check the error messages above."
    exit 1
fi
