module alternate.smartbus {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    // For JavaFX UI
    exports alternate.smartbus;
    exports alternate.smartbus.controller;
    exports alternate.smartbus.service;
    exports alternate.smartbus.entity;

    // 🔴 VERY IMPORTANT FOR FXML
    opens alternate.smartbus.ui to javafx.fxml;
}