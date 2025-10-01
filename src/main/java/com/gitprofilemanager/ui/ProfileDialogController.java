package com.gitprofilemanager.ui;

import com.gitprofilemanager.model.GitProfile;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the profile dialog
 */
public class ProfileDialogController implements Initializable {
    
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextArea descriptionField;
    
    private GitProfile profile;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize any UI components if needed
    }
    
    /**
     * Sets the profile to edit
     */
    public void setProfile(GitProfile profile) {
        this.profile = profile;
        if (profile != null) {
            nameField.setText(profile.getName());
            emailField.setText(profile.getEmail());
            descriptionField.setText(profile.getDescription());
        }
    }
    
    /**
     * Gets the profile from the form
     */
    public GitProfile getProfile() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String description = descriptionField.getText().trim();
        
        if (name.isEmpty() || email.isEmpty()) {
            return null;
        }
        
        if (profile != null) {
            // Update existing profile
            profile.setName(name);
            profile.setEmail(email);
            profile.setDescription(description);
            return profile;
        } else {
            // Create new profile
            return new GitProfile(name, email);
        }
    }
}
