package com.gitprofilemanager.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gitprofilemanager.model.GitProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing Git profiles with encrypted storage
 */
public class ProfileService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProfileService.class);
    private static final String PROFILES_FILE = "profiles.json";
    private static final String AUDIT_FILE = "audit.json";
    
    private final EncryptionService encryptionService;
    private final ObjectMapper objectMapper;
    private final Path dataDirectory;
    private final Path profilesPath;
    private final Path auditPath;
    
    public ProfileService(EncryptionService encryptionService) {
        this.encryptionService = encryptionService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // Create data directory in user's home folder
        this.dataDirectory = Paths.get(System.getProperty("user.home"), ".git-profile-manager");
        this.profilesPath = dataDirectory.resolve(PROFILES_FILE);
        this.auditPath = dataDirectory.resolve(AUDIT_FILE);
        
        initializeDataDirectory();
    }
    
    /**
     * Initializes the data directory and files
     */
    private void initializeDataDirectory() {
        try {
            if (!Files.exists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
                logger.info("Created data directory: {}", dataDirectory);
            }
            
            if (!Files.exists(profilesPath)) {
                Files.createFile(profilesPath);
                saveProfiles(new ArrayList<>());
            }
            
            if (!Files.exists(auditPath)) {
                Files.createFile(auditPath);
                saveAuditLog(new ArrayList<>());
            }
            
        } catch (IOException e) {
            logger.error("Failed to initialize data directory", e);
            throw new RuntimeException("Failed to initialize data directory", e);
        }
    }
    
    /**
     * Saves all profiles to encrypted storage
     */
    private void saveProfiles(List<GitProfile> profiles) {
        try {
            String json = objectMapper.writeValueAsString(profiles);
            String encryptedJson = encryptionService.encrypt(json);
            Files.write(profilesPath, encryptedJson.getBytes());
            logger.debug("Saved {} profiles to storage", profiles.size());
        } catch (IOException e) {
            logger.error("Failed to save profiles", e);
            throw new RuntimeException("Failed to save profiles", e);
        }
    }
    
    /**
     * Loads all profiles from encrypted storage
     */
    private List<GitProfile> loadProfiles() {
        try {
            if (!Files.exists(profilesPath) || Files.size(profilesPath) == 0) {
                return new ArrayList<>();
            }
            
            String encryptedJson = new String(Files.readAllBytes(profilesPath));
            String json = encryptionService.decrypt(encryptedJson);
            return objectMapper.readValue(json, new TypeReference<List<GitProfile>>() {});
            
        } catch (IOException e) {
            logger.error("Failed to load profiles", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Saves audit log to encrypted storage
     */
    private void saveAuditLog(List<AuditEntry> auditLog) {
        try {
            String json = objectMapper.writeValueAsString(auditLog);
            String encryptedJson = encryptionService.encrypt(json);
            Files.write(auditPath, encryptedJson.getBytes());
            logger.debug("Saved {} audit entries", auditLog.size());
        } catch (IOException e) {
            logger.error("Failed to save audit log", e);
            throw new RuntimeException("Failed to save audit log", e);
        }
    }
    
    /**
     * Loads audit log from encrypted storage
     */
    private List<AuditEntry> loadAuditLog() {
        try {
            if (!Files.exists(auditPath) || Files.size(auditPath) == 0) {
                return new ArrayList<>();
            }
            
            String encryptedJson = new String(Files.readAllBytes(auditPath));
            String json = encryptionService.decrypt(encryptedJson);
            return objectMapper.readValue(json, new TypeReference<List<AuditEntry>>() {});
            
        } catch (IOException e) {
            logger.error("Failed to load audit log", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Adds a new profile
     */
    public GitProfile addProfile(String name, String email, String description) {
        GitProfile profile = new GitProfile(name, email);
        profile.setDescription(description);
        
        List<GitProfile> profiles = loadProfiles();
        profiles.add(profile);
        saveProfiles(profiles);
        
        addAuditEntry("CREATE", "Profile created: " + profile.getDisplayName());
        logger.info("Added new profile: {}", profile.getDisplayName());
        
        return profile;
    }
    
    /**
     * Updates an existing profile
     */
    public boolean updateProfile(String id, String name, String email, String description) {
        List<GitProfile> profiles = loadProfiles();
        
        for (GitProfile profile : profiles) {
            if (profile.getId().equals(id)) {
                String oldDisplayName = profile.getDisplayName();
                profile.setName(name);
                profile.setEmail(email);
                profile.setDescription(description);
                
                saveProfiles(profiles);
                addAuditEntry("UPDATE", "Profile updated: " + oldDisplayName + " -> " + profile.getDisplayName());
                logger.info("Updated profile: {}", profile.getDisplayName());
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Deletes a profile
     */
    public boolean deleteProfile(String id) {
        List<GitProfile> profiles = loadProfiles();
        
        Optional<GitProfile> profileToDelete = profiles.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
        
        if (profileToDelete.isPresent()) {
            GitProfile profile = profileToDelete.get();
            profiles.remove(profile);
            saveProfiles(profiles);
            
            addAuditEntry("DELETE", "Profile deleted: " + profile.getDisplayName());
            logger.info("Deleted profile: {}", profile.getDisplayName());
            return true;
        }
        
        return false;
    }
    
    /**
     * Gets all profiles
     */
    public List<GitProfile> getAllProfiles() {
        return loadProfiles();
    }
    
    /**
     * Gets a profile by ID
     */
    public Optional<GitProfile> getProfileById(String id) {
        return loadProfiles().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }
    
    /**
     * Sets a profile as default
     */
    public boolean setDefaultProfile(String id) {
        List<GitProfile> profiles = loadProfiles();
        
        // Clear all default flags
        profiles.forEach(p -> p.setDefault(false));
        
        // Set the specified profile as default
        for (GitProfile profile : profiles) {
            if (profile.getId().equals(id)) {
                profile.setDefault(true);
                saveProfiles(profiles);
                addAuditEntry("SET_DEFAULT", "Profile set as default: " + profile.getDisplayName());
                logger.info("Set default profile: {}", profile.getDisplayName());
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Gets the default profile
     */
    public Optional<GitProfile> getDefaultProfile() {
        return loadProfiles().stream()
                .filter(GitProfile::isDefault)
                .findFirst();
    }
    
    /**
     * Marks a profile as used
     */
    public void markProfileAsUsed(String id) {
        List<GitProfile> profiles = loadProfiles();
        
        for (GitProfile profile : profiles) {
            if (profile.getId().equals(id)) {
                profile.markAsUsed();
                saveProfiles(profiles);
                addAuditEntry("USE", "Profile used: " + profile.getDisplayName());
                break;
            }
        }
    }
    
    /**
     * Exports profiles to JSON
     */
    public String exportProfiles() {
        try {
            List<GitProfile> profiles = loadProfiles();
            return objectMapper.writeValueAsString(profiles);
        } catch (Exception e) {
            logger.error("Failed to export profiles", e);
            throw new RuntimeException("Failed to export profiles", e);
        }
    }
    
    /**
     * Imports profiles from JSON
     */
    public boolean importProfiles(String jsonData) {
        try {
            List<GitProfile> importedProfiles = objectMapper.readValue(jsonData, new TypeReference<List<GitProfile>>() {});
            List<GitProfile> existingProfiles = loadProfiles();
            
            // Generate new IDs for imported profiles to avoid conflicts
            for (GitProfile profile : importedProfiles) {
                profile.setId(UUID.randomUUID().toString());
                profile.setCreatedAt(java.time.LocalDateTime.now());
                profile.setLastUsed(null);
                profile.setDefault(false);
            }
            
            existingProfiles.addAll(importedProfiles);
            saveProfiles(existingProfiles);
            
            addAuditEntry("IMPORT", "Imported " + importedProfiles.size() + " profiles");
            logger.info("Imported {} profiles", importedProfiles.size());
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to import profiles", e);
            return false;
        }
    }
    
    /**
     * Gets audit history
     */
    public List<AuditEntry> getAuditHistory() {
        return loadAuditLog();
    }
    
    /**
     * Adds an audit entry
     */
    private void addAuditEntry(String action, String description) {
        List<AuditEntry> auditLog = loadAuditLog();
        auditLog.add(new AuditEntry(action, description, java.time.LocalDateTime.now()));
        
        // Keep only last 1000 entries
        if (auditLog.size() > 1000) {
            auditLog = auditLog.stream()
                    .skip(auditLog.size() - 1000)
                    .collect(Collectors.toList());
        }
        
        saveAuditLog(auditLog);
    }
    
    /**
     * Audit entry class
     */
    public static class AuditEntry {
        private String action;
        private String description;
        private java.time.LocalDateTime timestamp;
        
        public AuditEntry() {}
        
        public AuditEntry(String action, String description, java.time.LocalDateTime timestamp) {
            this.action = action;
            this.description = description;
            this.timestamp = timestamp;
        }
        
        // Getters and setters
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public java.time.LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(java.time.LocalDateTime timestamp) { this.timestamp = timestamp; }
    }
}
