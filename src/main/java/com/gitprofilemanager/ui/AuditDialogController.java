package com.gitprofilemanager.ui;

import com.gitprofilemanager.service.ProfileService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the audit history dialog
 */
public class AuditDialogController implements Initializable {
    
    @FXML private TableView<AuditEntry> auditTableView;
    @FXML private TableColumn<AuditEntry, String> timestampColumn;
    @FXML private TableColumn<AuditEntry, String> actionColumn;
    @FXML private TableColumn<AuditEntry, String> descriptionColumn;
    
    private ObservableList<AuditEntry> auditEntries;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        auditEntries = FXCollections.observableArrayList();
        auditTableView.setItems(auditEntries);
        
        // Set up table columns
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("formattedTimestamp"));
        actionColumn.setCellValueFactory(new PropertyValueFactory<>("action"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
    }
    
    /**
     * Loads audit history from the profile service
     */
    public void loadAuditHistory(List<ProfileService.AuditEntry> auditLog) {
        auditEntries.clear();
        
        for (ProfileService.AuditEntry entry : auditLog) {
            auditEntries.add(new AuditEntry(entry));
        }
    }
    
    /**
     * Wrapper class for audit entries with formatted timestamp
     */
    public static class AuditEntry {
        private String action;
        private String description;
        private String formattedTimestamp;
        
        public AuditEntry(ProfileService.AuditEntry entry) {
            this.action = entry.getAction();
            this.description = entry.getDescription();
            this.formattedTimestamp = entry.getTimestamp().format(DATE_FORMATTER);
        }
        
        // Getters
        public String getAction() { return action; }
        public String getDescription() { return description; }
        public String getFormattedTimestamp() { return formattedTimestamp; }
    }
}
