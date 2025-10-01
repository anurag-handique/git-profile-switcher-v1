# Setup Git Profile Manager Command

## Quick Setup Instructions

### Option 1: Add to PATH (Recommended)

1. **Copy the script** to a directory in your PATH:
   ```cmd
   copy git-profile-start.bat C:\Windows\System32\
   ```

2. **Or create a scripts directory** and add it to PATH:
   ```cmd
   mkdir C:\Scripts
   copy git-profile-start.bat C:\Scripts\
   ```

3. **Add to PATH** (Windows 10/11):
   - Press `Win + R`, type `sysdm.cpl`, press Enter
   - Click "Environment Variables"
   - Under "System Variables", find "Path", click "Edit"
   - Click "New" and add `C:\Scripts`
   - Click "OK" on all dialogs

### Option 2: PowerShell Profile (PowerShell only)

1. **Create/edit PowerShell profile**:
   ```powershell
   notepad $PROFILE
   ```

2. **Add this line**:
   ```powershell
   function git-profile-start { & "D:\Personal Projects\git-credential-toggler\git-profile-start.ps1" }
   ```

3. **Reload profile**:
   ```powershell
   . $PROFILE
   ```

### Option 3: Batch File Alias

1. **Create a batch file** in a PATH directory:
   ```cmd
   echo @echo off > C:\Windows\System32\git-profile-start.bat
   echo cd /d "D:\Personal Projects\git-credential-toggler" >> C:\Windows\System32\git-profile-start.bat
   echo mvn compile ^>nul 2^>^&1 >> C:\Windows\System32\git-profile-start.bat
   echo mvn exec:java -Dexec.mainClass="com.gitprofilemanager.GitProfileManagerApp" >> C:\Windows\System32\git-profile-start.bat
   ```

## Usage

After setup, you can use the command from anywhere:

```cmd
git-profile-start
```

```powershell
git-profile-start
```

## Troubleshooting

- **Command not found**: Make sure the script is in your PATH
- **Permission denied**: Run as administrator or check file permissions
- **Project not found**: Update the PROJECT_DIR in the script to match your installation
