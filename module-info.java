module com.gitprofilemanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.eclipse.jgit;
    requires com.fasterxml.jackson.databind;
    requires org.slf4j;
    requires ch.qos.logback.classic;
    requires ch.qos.logback.core;
    requires java.desktop;
    
    exports com.gitprofilemanager;
    exports com.gitprofilemanager.model;
    exports com.gitprofilemanager.service;
    exports com.gitprofilemanager.ui;
    
    opens com.gitprofilemanager.ui to javafx.fxml;
    opens com.gitprofilemanager.model to com.fasterxml.jackson.databind;
}
