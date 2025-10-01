package com.gitprofilemanager.ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the passphrase dialog
 */
public class PassphraseDialogController implements Initializable {
    
    @FXML private PasswordField passphraseField;
    @FXML private PasswordField confirmPassphraseField;
    @FXML private CheckBox showPassphraseCheckBox;
    
    private TextField visiblePassphraseField;
    private TextField visibleConfirmPassphraseField;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Create visible text fields for when passphrase is shown
        visiblePassphraseField = new TextField();
        visibleConfirmPassphraseField = new TextField();
        
        // Copy properties from password fields
        visiblePassphraseField.setPromptText(passphraseField.getPromptText());
        visibleConfirmPassphraseField.setPromptText(confirmPassphraseField.getPromptText());
        
        // Initially hide the visible fields
        visiblePassphraseField.setVisible(false);
        visibleConfirmPassphraseField.setVisible(false);
    }
    
    /**
     * Handles the show passphrase checkbox
     */
    @FXML
    private void handleShowPassphrase() {
        if (showPassphraseCheckBox.isSelected()) {
            // Show passphrase
            visiblePassphraseField.setText(passphraseField.getText());
            visibleConfirmPassphraseField.setText(confirmPassphraseField.getText());
            
            // Replace password fields with text fields
            replaceField(passphraseField, visiblePassphraseField);
            replaceField(confirmPassphraseField, visibleConfirmPassphraseField);
        } else {
            // Hide passphrase
            passphraseField.setText(visiblePassphraseField.getText());
            confirmPassphraseField.setText(visibleConfirmPassphraseField.getText());
            
            // Replace text fields with password fields
            replaceField(visiblePassphraseField, passphraseField);
            replaceField(visibleConfirmPassphraseField, confirmPassphraseField);
        }
    }
    
    /**
     * Replaces one field with another in the same parent
     */
    private void replaceField(javafx.scene.control.Control oldField, javafx.scene.control.Control newField) {
        if (oldField.getParent() != null) {
            javafx.scene.layout.Pane parent = (javafx.scene.layout.Pane) oldField.getParent();
            int index = parent.getChildren().indexOf(oldField);
            parent.getChildren().remove(oldField);
            parent.getChildren().add(index, newField);
        }
    }
    
    /**
     * Gets the entered passphrase
     */
    public String getPassphrase() {
        String passphrase = showPassphraseCheckBox.isSelected() ? 
            visiblePassphraseField.getText() : passphraseField.getText();
        String confirmPassphrase = showPassphraseCheckBox.isSelected() ? 
            visibleConfirmPassphraseField.getText() : confirmPassphraseField.getText();
        
        if (passphrase.isEmpty()) {
            return null;
        }
        
        if (!passphrase.equals(confirmPassphrase)) {
            return null; // Passphrases don't match
        }
        
        return passphrase;
    }
}
