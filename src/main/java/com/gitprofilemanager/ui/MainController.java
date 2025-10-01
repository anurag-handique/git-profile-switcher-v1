package com.gitprofilemanager.ui;

import com.gitprofilemanager.model.GitProfile;
import com.gitprofilemanager.service.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Main controller for the Git Profile Manager application
 */
public class MainController implements Initializable {
    
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Services
    private EncryptionService encryptionService;
    private ProfileService profileService;
    private GitService gitService;
    private PlatformService platformService;
    
    // UI Components
    @FXML private ListView<GitProfile> profileListView;
    @FXML private Label nameLabel;
    @FXML private Label emailLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label createdLabel;
    @FXML private Label lastUsedLabel;
    @FXML private Label defaultLabel;
    @FXML private Label globalNameLabel;
    @FXML private Label globalEmailLabel;
    @FXML private Label statusLabel;
    @FXML private Label platformLabel;
    @FXML private Label profileCountLabel;
    
    // Buttons
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button applyGlobalButton;
    @FXML private Button applyLocalButton;
    @FXML private Button setDefaultButton;
    
    // Menu Items
    @FXML private MenuItem importMenuItem;
    @FXML private MenuItem exportMenuItem;
    @FXML private MenuItem addProfileMenuItem;
    @FXML private MenuItem editProfileMenuItem;
    @FXML private MenuItem deleteProfileMenuItem;
    @FXML private MenuItem setDefaultMenuItem;
    @FXML private MenuItem applyGlobalMenuItem;
    @FXML private MenuItem applyLocalMenuItem;
    @FXML private MenuItem clearCredentialsMenuItem;
    @FXML private MenuItem auditHistoryMenuItem;
    @FXML private MenuItem refreshMenuItem;
    @FXML private MenuItem aboutMenuItem;
    @FXML private MenuItem exitMenuItem;
    
    private ObservableList<GitProfile> profiles;
    private GitProfile selectedProfile;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize UI components
        profiles = FXCollections.observableArrayList();
        profileListView.setItems(profiles);
        
        // Set up selection listener
        profileListView.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                selectedProfile = newValue;
                updateProfileDetails();
                updateButtonStates();
            }
        );
        
        // Initialize platform label
        platformLabel.setText("Platform: " + System.getProperty("os.name"));
        
        // Update button states
        updateButtonStates();
    }
    
    /**
     * Initializes the services and loads data
     */
    public void initialize() {
        try {
            // Show passphrase dialog
            String passphrase = showPassphraseDialog();
            if (passphrase == null) {
                Platform.exit();
                return;
            }
            
            // Handle reset case
            if ("RESET".equals(passphrase)) {
                // Restart the initialization process
                Platform.runLater(this::initialize);
                return;
            }
            
            // Initialize services
            encryptionService = new EncryptionService(passphrase);
            profileService = new ProfileService(encryptionService);
            gitService = new GitService();
            platformService = new PlatformService();
            
            // Load profiles with error handling
            try {
                loadProfiles();
            } catch (Exception e) {
                logger.error("Failed to decrypt profiles", e);
                showError("Decryption Error", 
                    "Failed to decrypt existing profiles. The passphrase may be incorrect.\n\n" +
                    "Please try again with the correct passphrase, or use 'Reset Data' to start fresh.");
                
                // Restart initialization to allow retry
                Platform.runLater(this::initialize);
                return;
            }
            
            loadCurrentGitConfig();
            statusLabel.setText("Ready");
            
        } catch (Exception e) {
            logger.error("Failed to initialize application", e);
            showError("Initialization Error", "Failed to initialize the application: " + e.getMessage());
            Platform.exit();
        }
    }
    
    /**
     * Shows the passphrase dialog
     */
    private String showPassphraseDialog() {
        try {
            // Check if encrypted data exists
            boolean hasExistingData = checkForExistingData();
            
            // Create a professional passphrase dialog
            Dialog<String> dialog = new Dialog<>();
            
            if (hasExistingData) {
                dialog.setTitle("Enter Passphrase");
                dialog.setHeaderText("Enter your passphrase to decrypt existing Git profiles");
            } else {
                dialog.setTitle("Setup Security");
                dialog.setHeaderText("Create a secure passphrase to protect your Git profiles");
            }
            
            // Create the dialog content with better styling
            javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(20);
            vbox.setPadding(new javafx.geometry.Insets(20));
            
            // Info label
            javafx.scene.control.Label infoLabel = new javafx.scene.control.Label(
                hasExistingData ? 
                "Your profiles are encrypted. Enter the passphrase you used when creating them." :
                "Your profiles will be encrypted using AES-GCM encryption. " +
                "Choose a strong passphrase that you can remember."
            );
            infoLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px; -fx-wrap-text: true;");
            infoLabel.setMaxWidth(400);
            infoLabel.setWrapText(true);
            
            // Passphrase field
            javafx.scene.layout.VBox passBox = new javafx.scene.layout.VBox(8);
            javafx.scene.control.Label passLabel = new javafx.scene.control.Label("Passphrase");
            passLabel.setStyle("-fx-font-weight: 500; -fx-text-fill: #374151;");
            javafx.scene.control.PasswordField passphraseField = new javafx.scene.control.PasswordField();
            passphraseField.setPromptText(hasExistingData ? "Enter your existing passphrase" : "Enter a secure passphrase");
            passphraseField.setPrefHeight(40);
            passBox.getChildren().addAll(passLabel, passphraseField);
            
            // Confirm field (only for new setup)
            final javafx.scene.control.PasswordField confirmField;
            if (!hasExistingData) {
                javafx.scene.layout.VBox confirmBox = new javafx.scene.layout.VBox(8);
                javafx.scene.control.Label confirmLabel = new javafx.scene.control.Label("Confirm Passphrase");
                confirmLabel.setStyle("-fx-font-weight: 500; -fx-text-fill: #374151;");
                confirmField = new javafx.scene.control.PasswordField();
                confirmField.setPromptText("Confirm your passphrase");
                confirmField.setPrefHeight(40);
                confirmBox.getChildren().addAll(confirmLabel, confirmField);
                vbox.getChildren().addAll(infoLabel, passBox, confirmBox);
            } else {
                confirmField = null;
                vbox.getChildren().addAll(infoLabel, passBox);
            }
            
            dialog.getDialogPane().setContent(vbox);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            
            // Add reset button for existing data
            if (hasExistingData) {
                dialog.getDialogPane().getButtonTypes().add(ButtonType.APPLY);
            }
            
            // Style the buttons
            javafx.scene.control.Button okButton = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            okButton.setText(hasExistingData ? "Unlock" : "Create");
            okButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-background-radius: 8px; -fx-padding: 10px 20px;");
            
            javafx.scene.control.Button cancelButton = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
            cancelButton.setStyle("-fx-background-color: #f8fafc; -fx-text-fill: #374151; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-background-radius: 8px; -fx-padding: 10px 20px;");
            
            if (hasExistingData) {
                javafx.scene.control.Button resetButton = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(ButtonType.APPLY);
                resetButton.setText("Reset Data");
                resetButton.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-background-radius: 8px; -fx-padding: 10px 20px;");
            }
            
            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    String passphrase = passphraseField.getText();
                    
                    if (passphrase.isEmpty()) {
                        showError("Validation Error", "Passphrase cannot be empty.");
                        return null;
                    }
                    
                    if (!hasExistingData) {
                        String confirm = confirmField.getText();
                        
                        if (passphrase.length() < 6) {
                            showError("Validation Error", "Passphrase must be at least 6 characters long.");
                            return null;
                        }
                        
                        if (!passphrase.equals(confirm)) {
                            showError("Validation Error", "Passphrases do not match.");
                            return null;
                        }
                    }
                    
                    return passphrase;
                } else if (buttonType == ButtonType.APPLY) {
                    // Reset data
                    Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmAlert.setTitle("Reset Data");
                    confirmAlert.setHeaderText(null);
                    confirmAlert.setContentText("This will permanently delete all encrypted profiles. Are you sure you want to continue?");
                    Optional<ButtonType> confirmResult = confirmAlert.showAndWait();
                    if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
                        resetEncryptedData();
                        return "RESET";
                    }
                    return null;
                }
                return null;
            });
            
            Optional<String> result = dialog.showAndWait();
            return result.orElse(null);
            
        } catch (Exception e) {
            logger.error("Failed to show passphrase dialog", e);
            return null;
        }
    }
    
    /**
     * Checks if encrypted data exists
     */
    private boolean checkForExistingData() {
        try {
            java.nio.file.Path dataDir = java.nio.file.Paths.get(System.getProperty("user.home"), ".git-profile-manager");
            java.nio.file.Path profilesFile = dataDir.resolve("profiles.json");
            return java.nio.file.Files.exists(profilesFile) && java.nio.file.Files.size(profilesFile) > 0;
        } catch (Exception e) {
            logger.error("Failed to check for existing data", e);
            return false;
        }
    }
    
    /**
     * Resets encrypted data
     */
    private void resetEncryptedData() {
        try {
            java.nio.file.Path dataDir = java.nio.file.Paths.get(System.getProperty("user.home"), ".git-profile-manager");
            java.nio.file.Path profilesFile = dataDir.resolve("profiles.json");
            java.nio.file.Path auditFile = dataDir.resolve("audit.json");
            
            if (java.nio.file.Files.exists(profilesFile)) {
                java.nio.file.Files.delete(profilesFile);
            }
            if (java.nio.file.Files.exists(auditFile)) {
                java.nio.file.Files.delete(auditFile);
            }
            
            logger.info("Encrypted data reset successfully");
            Alert notificationAlert = new Alert(Alert.AlertType.INFORMATION);
            notificationAlert.setTitle("Data Reset");
            notificationAlert.setHeaderText(null);
            notificationAlert.setContentText("All encrypted profiles have been deleted. You can now create new profiles.");
            notificationAlert.showAndWait();
            
        } catch (Exception e) {
            logger.error("Failed to reset encrypted data", e);
            showError("Reset Error", "Failed to reset encrypted data: " + e.getMessage());
        }
    }
    
    /**
     * Loads profiles from storage
     */
    private void loadProfiles() {
        try {
            List<GitProfile> profileList = profileService.getAllProfiles();
            profiles.clear();
            profiles.addAll(profileList);
            
            // Update profile count
            updateProfileCount();
            
            if (!profiles.isEmpty()) {
                profileListView.getSelectionModel().selectFirst();
            }
            
        } catch (Exception e) {
            logger.error("Failed to load profiles", e);
            showError("Load Error", "Failed to load profiles: " + e.getMessage());
        }
    }
    
    /**
     * Updates the profile count label
     */
    private void updateProfileCount() {
        int count = profiles.size();
        if (count == 0) {
            profileCountLabel.setText("No profiles");
        } else if (count == 1) {
            profileCountLabel.setText("1 profile");
        } else {
            profileCountLabel.setText(count + " profiles");
        }
    }
    
    /**
     * Loads current Git configuration
     */
    private void loadCurrentGitConfig() {
        try {
            Map<String, String> globalConfig = gitService.getGlobalConfig();
            globalNameLabel.setText(globalConfig.getOrDefault("user.name", "Not set"));
            globalEmailLabel.setText(globalConfig.getOrDefault("user.email", "Not set"));
            
        } catch (Exception e) {
            logger.error("Failed to load Git configuration", e);
            globalNameLabel.setText("Error loading config");
            globalEmailLabel.setText("Error loading config");
        }
    }
    
    /**
     * Updates the profile details panel
     */
    private void updateProfileDetails() {
        if (selectedProfile != null) {
            nameLabel.setText(selectedProfile.getName());
            emailLabel.setText(selectedProfile.getEmail());
            descriptionLabel.setText(selectedProfile.getDescription().isEmpty() ? "No description" : selectedProfile.getDescription());
            createdLabel.setText(selectedProfile.getCreatedAt().format(DATE_FORMATTER));
            lastUsedLabel.setText(selectedProfile.getLastUsed() != null ? 
                selectedProfile.getLastUsed().format(DATE_FORMATTER) : "Never used");
            defaultLabel.setText(selectedProfile.isDefault() ? "Default Profile" : "Regular Profile");
            
            // Update label styles based on status
            if (selectedProfile.isDefault()) {
                defaultLabel.getStyleClass().add("badge");
                defaultLabel.getStyleClass().add("success");
            } else {
                defaultLabel.getStyleClass().removeAll("badge", "success");
            }
        } else {
            nameLabel.setText("Select a profile");
            emailLabel.setText("Select a profile");
            descriptionLabel.setText("Select a profile");
            createdLabel.setText("Select a profile");
            lastUsedLabel.setText("Select a profile");
            defaultLabel.setText("Select a profile");
            defaultLabel.getStyleClass().removeAll("badge", "success");
        }
    }
    
    /**
     * Updates button states based on selection
     */
    private void updateButtonStates() {
        boolean hasSelection = selectedProfile != null;
        
        editButton.setDisable(!hasSelection);
        deleteButton.setDisable(!hasSelection);
        applyGlobalButton.setDisable(!hasSelection);
        applyLocalButton.setDisable(!hasSelection);
        setDefaultButton.setDisable(!hasSelection);
        
        // Menu items
        editProfileMenuItem.setDisable(!hasSelection);
        deleteProfileMenuItem.setDisable(!hasSelection);
        applyGlobalMenuItem.setDisable(!hasSelection);
        applyLocalMenuItem.setDisable(!hasSelection);
        setDefaultMenuItem.setDisable(!hasSelection);
    }
    
    // Event Handlers
    
    @FXML
    private void handleAddProfile() {
        showProfileDialog(null);
    }
    
    @FXML
    private void handleEditProfile() {
        if (selectedProfile != null) {
            showProfileDialog(selectedProfile);
        }
    }
    
    @FXML
    private void handleDeleteProfile() {
        if (selectedProfile != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Profile");
            alert.setHeaderText("Delete Profile");
            alert.setContentText("Are you sure you want to delete the profile '" + selectedProfile.getDisplayName() + "'?");
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (profileService.deleteProfile(selectedProfile.getId())) {
                    loadProfiles();
                    statusLabel.setText("Profile deleted successfully");
                } else {
                    showError("Delete Error", "Failed to delete profile");
                }
            }
        }
    }
    
    @FXML
    private void handleSetDefault() {
        if (selectedProfile != null) {
            if (profileService.setDefaultProfile(selectedProfile.getId())) {
                loadProfiles();
                statusLabel.setText("Default profile set successfully");
            } else {
                showError("Set Default Error", "Failed to set default profile");
            }
        }
    }
    
    @FXML
    private void handleApplyGlobal() {
        if (selectedProfile != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Apply Profile Globally");
            alert.setHeaderText("Apply Profile Globally");
            alert.setContentText("This will update your global Git configuration. Continue?");
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (gitService.setGlobalConfig(selectedProfile.getName(), selectedProfile.getEmail())) {
                    profileService.markProfileAsUsed(selectedProfile.getId());
                    loadCurrentGitConfig();
                    loadProfiles();
                    statusLabel.setText("Profile applied globally successfully");
                } else {
                    showError("Apply Error", "Failed to apply profile globally");
                }
            }
        }
    }
    
    @FXML
    private void handleApplyLocal() {
        if (selectedProfile != null) {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Select Git Repository");
            File selectedDirectory = directoryChooser.showDialog(profileListView.getScene().getWindow());
            
            if (selectedDirectory != null) {
                if (gitService.isGitRepository(selectedDirectory.getAbsolutePath())) {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Apply Profile Locally");
                    alert.setHeaderText("Apply Profile Locally");
                    alert.setContentText("This will update the local Git configuration for the selected repository. Continue?");
                    
                    Optional<ButtonType> result = alert.showAndWait();
                    if (result.isPresent() && result.get() == ButtonType.OK) {
                        if (gitService.setLocalConfig(selectedDirectory.getAbsolutePath(), 
                                selectedProfile.getName(), selectedProfile.getEmail())) {
                            profileService.markProfileAsUsed(selectedProfile.getId());
                            loadProfiles();
                            statusLabel.setText("Profile applied locally successfully");
                        } else {
                            showError("Apply Error", "Failed to apply profile locally");
                        }
                    }
                } else {
                    showError("Invalid Repository", "The selected directory is not a Git repository");
                }
            }
        }
    }
    
    @FXML
    private void handleClearCredentials() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Clear Git Credentials");
        alert.setHeaderText("Clear Git Credentials");
        alert.setContentText("This will clear cached Git credentials. Continue?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (platformService.clearGitCredentials()) {
                statusLabel.setText("Git credentials cleared successfully");
            } else {
                showError("Clear Credentials Error", "Failed to clear Git credentials. " + 
                    platformService.getCredentialClearInstructions());
            }
        }
    }
    
    @FXML
    private void handleImport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Profiles");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        
        File selectedFile = fileChooser.showOpenDialog(profileListView.getScene().getWindow());
        if (selectedFile != null) {
            try {
                String jsonData = new String(java.nio.file.Files.readAllBytes(selectedFile.toPath()));
                if (profileService.importProfiles(jsonData)) {
                    loadProfiles();
                    statusLabel.setText("Profiles imported successfully");
                } else {
                    showError("Import Error", "Failed to import profiles");
                }
            } catch (IOException e) {
                logger.error("Failed to import profiles", e);
                showError("Import Error", "Failed to read file: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Profiles");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        
        File selectedFile = fileChooser.showSaveDialog(profileListView.getScene().getWindow());
        if (selectedFile != null) {
            try {
                String jsonData = profileService.exportProfiles();
                java.nio.file.Files.write(selectedFile.toPath(), jsonData.getBytes());
                statusLabel.setText("Profiles exported successfully");
            } catch (IOException e) {
                logger.error("Failed to export profiles", e);
                showError("Export Error", "Failed to write file: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleAuditHistory() {
        showAuditDialog();
    }
    
    @FXML
    private void handleRefresh() {
        loadProfiles();
        loadCurrentGitConfig();
        statusLabel.setText("Data refreshed");
    }
    
    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Git Profile Manager");
        alert.setHeaderText("Git Profile Manager v1.0.0");
        alert.setContentText("A cross-platform desktop application for managing multiple Git credential profiles.\n\n" +
            "Features:\n" +
            "• Create and manage multiple Git profiles\n" +
            "• Encrypted storage with AES-GCM\n" +
            "• Global and local Git configuration management\n" +
            "• Platform-specific credential clearing\n" +
            "• Import/export functionality\n" +
            "• Audit history tracking");
        alert.showAndWait();
    }
    
    @FXML
    private void handleExit() {
        Platform.exit();
    }
    
    /**
     * Shows the profile dialog for adding/editing profiles
     */
    private void showProfileDialog(GitProfile profile) {
        try {
            // Create a professional dialog
            Dialog<GitProfile> dialog = new Dialog<>();
            dialog.setTitle(profile == null ? "Add New Profile" : "Edit Profile");
            dialog.setHeaderText(profile == null ? "Create a new Git profile" : "Update profile information");
            
            // Create the dialog content with better styling
            javafx.scene.layout.VBox vbox = new javafx.scene.layout.VBox(20);
            vbox.setPadding(new javafx.geometry.Insets(20));
            
            // Name field
            javafx.scene.layout.VBox nameBox = new javafx.scene.layout.VBox(8);
            javafx.scene.control.Label nameLabel = new javafx.scene.control.Label("Profile Name");
            nameLabel.setStyle("-fx-font-weight: 500; -fx-text-fill: #374151;");
            javafx.scene.control.TextField nameField = new javafx.scene.control.TextField();
            nameField.setPromptText("Enter your name (e.g., John Doe)");
            nameField.setPrefHeight(40);
            nameBox.getChildren().addAll(nameLabel, nameField);
            
            // Email field
            javafx.scene.layout.VBox emailBox = new javafx.scene.layout.VBox(8);
            javafx.scene.control.Label emailLabel = new javafx.scene.control.Label("Email Address");
            emailLabel.setStyle("-fx-font-weight: 500; -fx-text-fill: #374151;");
            javafx.scene.control.TextField emailField = new javafx.scene.control.TextField();
            emailField.setPromptText("Enter your email (e.g., john@example.com)");
            emailField.setPrefHeight(40);
            emailBox.getChildren().addAll(emailLabel, emailField);
            
            // Description field
            javafx.scene.layout.VBox descBox = new javafx.scene.layout.VBox(8);
            javafx.scene.control.Label descLabel = new javafx.scene.control.Label("Description (Optional)");
            descLabel.setStyle("-fx-font-weight: 500; -fx-text-fill: #374151;");
            javafx.scene.control.TextArea descriptionField = new javafx.scene.control.TextArea();
            descriptionField.setPromptText("Add a description for this profile (e.g., Work profile, Personal projects)");
            descriptionField.setPrefRowCount(3);
            descriptionField.setWrapText(true);
            descBox.getChildren().addAll(descLabel, descriptionField);
            
            // Pre-fill fields if editing
            if (profile != null) {
                nameField.setText(profile.getName());
                emailField.setText(profile.getEmail());
                descriptionField.setText(profile.getDescription());
            }
            
            vbox.getChildren().addAll(nameBox, emailBox, descBox);
            
            dialog.getDialogPane().setContent(vbox);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            
            // Style the buttons
            javafx.scene.control.Button okButton = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
            okButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-background-radius: 8px; -fx-padding: 10px 20px;");
            
            javafx.scene.control.Button cancelButton = (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
            cancelButton.setStyle("-fx-background-color: #f8fafc; -fx-text-fill: #374151; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-background-radius: 8px; -fx-padding: 10px 20px;");
            
            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    String name = nameField.getText().trim();
                    String email = emailField.getText().trim();
                    String description = descriptionField.getText().trim();
                    
                    if (name.isEmpty() || email.isEmpty()) {
                        showError("Validation Error", "Name and email are required fields.");
                        return null;
                    }
                    
                    if (!email.contains("@") || !email.contains(".")) {
                        showError("Validation Error", "Please enter a valid email address.");
                        return null;
                    }
                    
                    GitProfile newProfile = new GitProfile(name, email);
                    newProfile.setDescription(description);
                    return newProfile;
                }
                return null;
            });
            
            Optional<GitProfile> result = dialog.showAndWait();
            if (result.isPresent()) {
                GitProfile newProfile = result.get();
                if (profile == null) {
                    // Add new profile
                    profileService.addProfile(newProfile.getName(), newProfile.getEmail(), newProfile.getDescription());
                    statusLabel.setText("✓ Profile added successfully");
                } else {
                    // Update existing profile
                    profileService.updateProfile(profile.getId(), newProfile.getName(), newProfile.getEmail(), newProfile.getDescription());
                    statusLabel.setText("✓ Profile updated successfully");
                }
                loadProfiles();
            }
            
        } catch (Exception e) {
            logger.error("Failed to show profile dialog", e);
            showError("Dialog Error", "Failed to open profile dialog: " + e.getMessage());
        }
    }
    
    /**
     * Shows the audit history dialog
     */
    private void showAuditDialog() {
        try {
            // Create a simple dialog without FXML for now
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Audit History");
            dialog.setHeaderText("Profile operation history");
            
            // Create a table view for audit entries
            javafx.scene.control.TableView<ProfileService.AuditEntry> tableView = new javafx.scene.control.TableView<>();
            
            // Create columns
            javafx.scene.control.TableColumn<ProfileService.AuditEntry, String> timestampColumn = new javafx.scene.control.TableColumn<>("Timestamp");
            javafx.scene.control.TableColumn<ProfileService.AuditEntry, String> actionColumn = new javafx.scene.control.TableColumn<>("Action");
            javafx.scene.control.TableColumn<ProfileService.AuditEntry, String> descriptionColumn = new javafx.scene.control.TableColumn<>("Description");
            
            timestampColumn.setCellValueFactory(cellData -> {
                java.time.LocalDateTime timestamp = cellData.getValue().getTimestamp();
                return new javafx.beans.property.SimpleStringProperty(timestamp.format(DATE_FORMATTER));
            });
            actionColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAction()));
            descriptionColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));
            
            tableView.getColumns().addAll(timestampColumn, actionColumn, descriptionColumn);
            
            // Load audit history
            List<ProfileService.AuditEntry> auditHistory = profileService.getAuditHistory();
            javafx.collections.ObservableList<ProfileService.AuditEntry> auditData = javafx.collections.FXCollections.observableArrayList(auditHistory);
            tableView.setItems(auditData);
            
            // Set column widths
            timestampColumn.setPrefWidth(150);
            actionColumn.setPrefWidth(100);
            descriptionColumn.setPrefWidth(300);
            
            dialog.getDialogPane().setContent(tableView);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            
            dialog.showAndWait();
            
        } catch (Exception e) {
            logger.error("Failed to show audit dialog", e);
            showError("Dialog Error", "Failed to open audit dialog: " + e.getMessage());
        }
    }
    
    /**
     * Shows an error dialog
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
