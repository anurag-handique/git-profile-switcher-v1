package com.gitprofilemanager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for platform-specific operations
 */
public class PlatformService {
    
    private static final Logger logger = LoggerFactory.getLogger(PlatformService.class);
    
    /**
     * Clears Git credentials based on the current platform
     */
    public boolean clearGitCredentials() {
        String os = System.getProperty("os.name").toLowerCase();
        
        if (os.contains("windows")) {
            return clearWindowsCredentials();
        } else if (os.contains("mac")) {
            return clearMacCredentials();
        } else if (os.contains("linux")) {
            return clearLinuxCredentials();
        } else {
            logger.warn("Unsupported operating system: {}", os);
            return false;
        }
    }
    
    /**
     * Clears Windows Git credentials from Credential Manager
     */
    private boolean clearWindowsCredentials() {
        try {
            List<String> commands = new ArrayList<>();
            commands.add("cmdkey");
            commands.add("/list:target=git:https://github.com");
            
            ProcessBuilder pb = new ProcessBuilder(commands);
            Process process = pb.start();
            
            String output = new String(process.getInputStream().readAllBytes());
            int exitCode = process.waitFor();
            
            if (exitCode == 0 && output.contains("git:https://github.com")) {
                // Delete the credential
                List<String> deleteCommands = new ArrayList<>();
                deleteCommands.add("cmdkey");
                deleteCommands.add("/delete:target=git:https://github.com");
                
                ProcessBuilder deletePb = new ProcessBuilder(deleteCommands);
                Process deleteProcess = deletePb.start();
                int deleteExitCode = deleteProcess.waitFor();
                
                if (deleteExitCode == 0) {
                    logger.info("Successfully cleared Windows Git credentials");
                    return true;
                }
            }
            
            logger.info("No Windows Git credentials found to clear");
            return true; // Not an error if no credentials exist
            
        } catch (Exception e) {
            logger.error("Failed to clear Windows Git credentials", e);
            return false;
        }
    }
    
    /**
     * Clears macOS Git credentials from Keychain
     */
    private boolean clearMacCredentials() {
        try {
            List<String> commands = new ArrayList<>();
            commands.add("security");
            commands.add("delete-internet-password");
            commands.add("-s");
            commands.add("github.com");
            
            ProcessBuilder pb = new ProcessBuilder(commands);
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                logger.info("Successfully cleared macOS Git credentials");
                return true;
            } else {
                logger.info("No macOS Git credentials found to clear");
                return true; // Not an error if no credentials exist
            }
            
        } catch (Exception e) {
            logger.error("Failed to clear macOS Git credentials", e);
            return false;
        }
    }
    
    /**
     * Clears Linux Git credentials from credential helper
     */
    private boolean clearLinuxCredentials() {
        try {
            // Try to clear using git credential helper
            List<String> commands = new ArrayList<>();
            commands.add("git");
            commands.add("credential");
            commands.add("reject");
            
            ProcessBuilder pb = new ProcessBuilder(commands);
            Process process = pb.start();
            
            // Send the credential information
            process.getOutputStream().write("protocol=https\nhost=github.com\n".getBytes());
            process.getOutputStream().close();
            
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                logger.info("Successfully cleared Linux Git credentials");
                return true;
            } else {
                logger.info("No Linux Git credentials found to clear");
                return true; // Not an error if no credentials exist
            }
            
        } catch (Exception e) {
            logger.error("Failed to clear Linux Git credentials", e);
            return false;
        }
    }
    
    /**
     * Gets platform-specific instructions for clearing credentials
     */
    public String getCredentialClearInstructions() {
        String os = System.getProperty("os.name").toLowerCase();
        
        if (os.contains("windows")) {
            return "Windows: Use 'cmdkey /delete:target=git:https://github.com' to clear credentials from Credential Manager";
        } else if (os.contains("mac")) {
            return "macOS: Use 'security delete-internet-password -s github.com' to clear credentials from Keychain";
        } else if (os.contains("linux")) {
            return "Linux: Use 'git credential reject' and enter 'protocol=https\\nhost=github.com\\n' to clear credentials";
        } else {
            return "Unsupported platform: " + os;
        }
    }
    
    /**
     * Checks if the current platform supports automatic credential clearing
     */
    public boolean supportsAutomaticCredentialClearing() {
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("windows") || os.contains("mac") || os.contains("linux");
    }
    
    /**
     * Gets the platform name
     */
    public String getPlatformName() {
        String os = System.getProperty("os.name").toLowerCase();
        
        if (os.contains("windows")) {
            return "Windows";
        } else if (os.contains("mac")) {
            return "macOS";
        } else if (os.contains("linux")) {
            return "Linux";
        } else {
            return "Unknown";
        }
    }
}
