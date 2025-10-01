package com.gitprofilemanager.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Service for handling notifications and system tray functionality
 */
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    private boolean systemTraySupported;
    
    public NotificationService() {
        this.systemTraySupported = java.awt.SystemTray.isSupported();
        
        if (systemTraySupported) {
            initializeSystemTray();
        } else {
            logger.warn("System tray is not supported on this platform");
        }
    }
    
    /**
     * Initializes the system tray icon
     */
    private void initializeSystemTray() {
        try {
            // System tray functionality would be implemented here
            // For now, we'll just log that it's supported
            logger.info("System tray is supported on this platform");
            
        } catch (Exception e) {
            logger.error("Failed to initialize system tray", e);
            systemTraySupported = false;
        }
    }
    
    // Icon creation method removed for now
    
    /**
     * Shows a notification
     */
    public void showNotification(String title, String message) {
        if (systemTraySupported) {
            Platform.runLater(() -> {
                try {
                    // System tray notification would be implemented here
                    logger.info("Notification: {} - {}", title, message);
                } catch (Exception e) {
                    logger.error("Failed to show system tray notification", e);
                    showAlertNotification(title, message);
                }
            });
        } else {
            showAlertNotification(title, message);
        }
    }
    
    /**
     * Shows an alert notification as fallback
     */
    private void showAlertNotification(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    /**
     * Shows a confirmation dialog
     */
    public boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    /**
     * Shows an error notification
     */
    public void showError(String title, String message) {
        if (systemTraySupported) {
            Platform.runLater(() -> {
                try {
                    // System tray error notification would be implemented here
                    logger.error("Error Notification: {} - {}", title, message);
                } catch (Exception e) {
                    logger.error("Failed to show system tray error notification", e);
                    showAlertError(title, message);
                }
            });
        } else {
            showAlertError(title, message);
        }
    }
    
    /**
     * Shows an alert error as fallback
     */
    private void showAlertError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    // Window management methods removed for now
    
    /**
     * Checks if system tray is supported
     */
    public boolean isSystemTraySupported() {
        return systemTraySupported;
    }
    
    /**
     * Hides the system tray icon
     */
    public void hideSystemTray() {
        if (systemTraySupported) {
            // System tray hide functionality would be implemented here
            logger.info("System tray hidden");
        }
    }
    
    /**
     * Shows the system tray icon
     */
    public void showSystemTray() {
        if (systemTraySupported) {
            // System tray show functionality would be implemented here
            logger.info("System tray shown");
        }
    }
}
