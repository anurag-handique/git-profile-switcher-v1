package com.gitprofilemanager;

import com.gitprofilemanager.ui.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

/**
 * Main application class for Git Profile Manager
 */
public class GitProfileManagerApp extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(GitProfileManagerApp.class);
    
    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Starting Git Profile Manager application");
            
            FXMLLoader fxmlLoader = new FXMLLoader(GitProfileManagerApp.class.getResource("/fxml/main.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 900, 700);
            
            // Set application icon
            try {
                Image icon = new Image(Objects.requireNonNull(
                    GitProfileManagerApp.class.getResourceAsStream("/images/icon.png")));
                primaryStage.getIcons().add(icon);
            } catch (Exception e) {
                logger.warn("Could not load application icon", e);
            }
            
            primaryStage.setTitle("Git Profile Manager");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            
            // Initialize the main controller
            MainController controller = fxmlLoader.getController();
            controller.initialize();
            
            primaryStage.show();
            
            logger.info("Application started successfully");
            
        } catch (IOException e) {
            logger.error("Failed to start application", e);
            throw new RuntimeException("Failed to start application", e);
        }
    }
    
    @Override
    public void stop() {
        logger.info("Shutting down Git Profile Manager application");
    }
    
    public static void main(String[] args) {
        // Display startup banner
        displayStartupBanner();
        launch(args);
    }
    
    private static void displayStartupBanner() {
        System.out.println("===============================================");
        System.out.println("           GIT PROFILE MANAGER v1.0.0");
        System.out.println("===============================================");
        System.out.println();
        System.out.println("FEATURES:");
        System.out.println("• Manage multiple Git credential profiles");
        System.out.println("• Secure profile encryption with passphrase");
        System.out.println("• Cross-platform support (Windows, macOS, Linux)");
        System.out.println("• Easy profile switching with one click");
        System.out.println("• Profile audit and activity tracking");
        System.out.println("• Modern JavaFX user interface");
        System.out.println();
        System.out.println("DEVELOPER: ANurag Handique");
        System.out.println("VERSION: 1.0.0");
        System.out.println("BUILD: Java 17 + JavaFX 21");
        System.out.println();
        System.out.println("Starting application...");
        System.out.println("===============================================");
        System.out.println();
    }
}
