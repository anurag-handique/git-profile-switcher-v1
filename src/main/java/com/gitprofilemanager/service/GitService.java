package com.gitprofilemanager.service;

import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.StoredConfig;
import org.eclipse.jgit.storage.file.FileBasedConfig;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.util.FS;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service for Git operations using JGit with CLI fallback
 */
public class GitService {
    
    private static final Logger logger = LoggerFactory.getLogger(GitService.class);
    
    /**
     * Reads the current global Git configuration
     */
    public Map<String, String> getGlobalConfig() {
        Map<String, String> config = new HashMap<>();
        
        try {
            // Try JGit first
            File globalConfigFile = getGlobalGitConfigFile();
            FileBasedConfig fileBasedConfig = new FileBasedConfig(globalConfigFile, FS.DETECTED);
            fileBasedConfig.load();
            
            config.put("user.name", fileBasedConfig.getString("user", null, "name"));
            config.put("user.email", fileBasedConfig.getString("user", null, "email"));
            config.put("core.editor", fileBasedConfig.getString("core", null, "editor"));
            config.put("init.defaultBranch", fileBasedConfig.getString("init", null, "defaultBranch"));
            
        } catch (Exception e) {
            logger.warn("Failed to read global config with JGit, falling back to CLI", e);
            config = getGlobalConfigFromCLI();
        }
        
        return config;
    }
    
    /**
     * Reads the current local Git configuration for a repository
     */
    public Map<String, String> getLocalConfig(String repositoryPath) {
        Map<String, String> config = new HashMap<>();
        
        try {
            // Try JGit first
            FileRepositoryBuilder builder = new FileRepositoryBuilder();
            Repository repository = builder.setGitDir(new File(repositoryPath, ".git")).readEnvironment().build();
            StoredConfig storedConfig = repository.getConfig();
            
            config.put("user.name", storedConfig.getString("user", null, "name"));
            config.put("user.email", storedConfig.getString("user", null, "email"));
            config.put("core.editor", storedConfig.getString("core", null, "editor"));
            config.put("init.defaultBranch", storedConfig.getString("init", null, "defaultBranch"));
            
            repository.close();
            
        } catch (Exception e) {
            logger.warn("Failed to read local config with JGit, falling back to CLI", e);
            config = getLocalConfigFromCLI(repositoryPath);
        }
        
        return config;
    }
    
    /**
     * Sets global Git configuration
     */
    public boolean setGlobalConfig(String name, String email) {
        try {
            // Use JGit's FileBasedConfig for global config
            File globalConfigFile = getGlobalGitConfigFile();
            
            // Ensure parent directory exists
            File parentDir = globalConfigFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            FileBasedConfig config = new FileBasedConfig(globalConfigFile, FS.DETECTED);
            config.load();
            
            config.setString("user", null, "name", name);
            config.setString("user", null, "email", email);
            config.save();
            
            return true;
            
        } catch (Exception e) {
            logger.warn("Failed to set global config with JGit, falling back to CLI", e);
            return setGlobalConfigFromCLI(name, email);
        }
    }
    
    /**
     * Sets local Git configuration for a repository
     */
    public boolean setLocalConfig(String repositoryPath, String name, String email) {
        try {
            // Try JGit first
            FileRepositoryBuilder builder = new FileRepositoryBuilder();
            Repository repository = builder.setGitDir(new File(repositoryPath, ".git")).readEnvironment().build();
            StoredConfig storedConfig = repository.getConfig();
            
            storedConfig.setString("user", null, "name", name);
            storedConfig.setString("user", null, "email", email);
            storedConfig.save();
            
            repository.close();
            return true;
            
        } catch (Exception e) {
            logger.warn("Failed to set local config with JGit, falling back to CLI", e);
            return setLocalConfigFromCLI(repositoryPath, name, email);
        }
    }
    
    /**
     * Checks if a directory is a Git repository
     */
    public boolean isGitRepository(String path) {
        try {
            FileRepositoryBuilder builder = new FileRepositoryBuilder();
            Repository repository = builder.setGitDir(new File(path, ".git")).readEnvironment().build();
            boolean isValid = repository.getObjectDatabase().exists();
            repository.close();
            return isValid;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Gets the current Git repository path from a given directory
     */
    public Optional<String> getRepositoryPath(String directory) {
        try {
            FileRepositoryBuilder builder = new FileRepositoryBuilder();
            Repository repository = builder.setGitDir(new File(directory)).readEnvironment().findGitDir().build();
            String repoPath = repository.getDirectory().getParent();
            repository.close();
            return Optional.of(repoPath);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    
    /**
     * Fallback method to read global config using Git CLI
     */
    private Map<String, String> getGlobalConfigFromCLI() {
        Map<String, String> config = new HashMap<>();
        
        try {
            ProcessBuilder pb = new ProcessBuilder("git", "config", "--global", "--list");
            Process process = pb.start();
            
            String output = new String(process.getInputStream().readAllBytes());
            String[] lines = output.split("\n");
            
            for (String line : lines) {
                if (line.contains("=")) {
                    String[] parts = line.split("=", 2);
                    config.put(parts[0], parts[1]);
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to read global config from CLI", e);
        }
        
        return config;
    }
    
    /**
     * Fallback method to read local config using Git CLI
     */
    private Map<String, String> getLocalConfigFromCLI(String repositoryPath) {
        Map<String, String> config = new HashMap<>();
        
        try {
            ProcessBuilder pb = new ProcessBuilder("git", "config", "--local", "--list");
            pb.directory(new File(repositoryPath));
            Process process = pb.start();
            
            String output = new String(process.getInputStream().readAllBytes());
            String[] lines = output.split("\n");
            
            for (String line : lines) {
                if (line.contains("=")) {
                    String[] parts = line.split("=", 2);
                    config.put(parts[0], parts[1]);
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to read local config from CLI", e);
        }
        
        return config;
    }
    
    /**
     * Fallback method to set global config using Git CLI
     */
    private boolean setGlobalConfigFromCLI(String name, String email) {
        try {
            ProcessBuilder pb1 = new ProcessBuilder("git", "config", "--global", "user.name", name);
            ProcessBuilder pb2 = new ProcessBuilder("git", "config", "--global", "user.email", email);
            
            Process process1 = pb1.start();
            Process process2 = pb2.start();
            
            int exitCode1 = process1.waitFor();
            int exitCode2 = process2.waitFor();
            
            return exitCode1 == 0 && exitCode2 == 0;
            
        } catch (Exception e) {
            logger.error("Failed to set global config from CLI", e);
            return false;
        }
    }
    
    /**
     * Fallback method to set local config using Git CLI
     */
    private boolean setLocalConfigFromCLI(String repositoryPath, String name, String email) {
        try {
            ProcessBuilder pb1 = new ProcessBuilder("git", "config", "--local", "user.name", name);
            ProcessBuilder pb2 = new ProcessBuilder("git", "config", "--local", "user.email", email);
            
            pb1.directory(new File(repositoryPath));
            pb2.directory(new File(repositoryPath));
            
            Process process1 = pb1.start();
            Process process2 = pb2.start();
            
            int exitCode1 = process1.waitFor();
            int exitCode2 = process2.waitFor();
            
            return exitCode1 == 0 && exitCode2 == 0;
            
        } catch (Exception e) {
            logger.error("Failed to set local config from CLI", e);
            return false;
        }
    }
    
    /**
     * Gets the global Git config file path
     */
    private File getGlobalGitConfigFile() {
        String homeDir = System.getProperty("user.home");
        return new File(homeDir, ".gitconfig");
    }
}
