module alternate.smartbus {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    // requires javafx.web;
    //requires javafx.swing;
    requires java.sql;
    requires java.desktop;

    // حذف المكتبات الخارجية مؤقتاً
    requires com.google.zxing;
    requires com.google.zxing.javase;
    // requires org.apache.pdfbox;

    // For BootstrapFX - تأكد أن لديك هذه المكتبة
    requires org.kordamp.bootstrapfx.core;

    // Open packages for JavaFX
    opens alternate.smartbus to javafx.fxml;
    opens alternate.smartbus.ui to javafx.fxml;
    opens alternate.smartbus.entity to javafx.base;

    // Exports
    exports alternate.smartbus;
    exports alternate.smartbus.controller;
    exports alternate.smartbus.service;
    exports alternate.smartbus.entity;
    exports alternate.smartbus.ui;
    exports alternate.smartbus.utils;
}