package alternate.smartbus.service;

import javafx.scene.control.TextField;
import java.time.LocalDate;

public class ValidationService {

    // ==== التحقق من الحقول ====
    public static boolean validatePlaces(int places) {
        return places > 0 && places <= 100;
    }

    public static boolean validatePrix(double prix) {
        return prix > 0 && prix <= 1000;
    }

    public static boolean validateDate(LocalDate date) {
        return date != null && !date.isBefore(LocalDate.now());
    }

    public static boolean validateChauffeur(String nomComplet) {
        return nomComplet != null && nomComplet.trim().length() >= 3;
    }

    public static boolean validateEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean validatePhone(String phone) {
        return phone != null && phone.matches("^[0-9]{8,15}$");
    }

    // ==== رسائل الخطأ ====
    public static String getPlacesErrorMessage() {
        return "عدد المقاعد يجب أن يكون بين 1 و 100";
    }

    public static String getPrixErrorMessage() {
        return "السعر يجب أن يكون بين 0.1 و 1000 دينار";
    }

    public static String getDateErrorMessage() {
        return "التاريخ يجب أن يكون اليوم أو في المستقبل";
    }

    public static String getChauffeurErrorMessage() {
        return "اسم السائق يجب أن يكون على الأقل 3 أحرف";
    }

    public static String getEmailErrorMessage() {
        return "البريد الإلكتروني غير صحيح";
    }

    public static String getPhoneErrorMessage() {
        return "رقم الهاتف يجب أن يحتوي على 8 إلى 15 رقم";
    }

    // ==== التحقق في الوقت الحقيقي ====
    public static void setupPlacesValidation(TextField field) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                try {
                    int places = Integer.parseInt(newValue);
                    if (validatePlaces(places)) {
                        field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2;");
                    } else {
                        field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2;");
                    }
                } catch (NumberFormatException e) {
                    field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2;");
                }
            } else {
                field.setStyle("");
            }
        });
    }

    public static void setupPrixValidation(TextField field) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*\\.?\\d*")) {
                field.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                try {
                    double prix = Double.parseDouble(newValue);
                    if (validatePrix(prix)) {
                        field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2;");
                    } else {
                        field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2;");
                    }
                } catch (NumberFormatException e) {
                    field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2;");
                }
            } else {
                field.setStyle("");
            }
        });
    }

    public static void setupNumericValidation(TextField field, int min, int max) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                try {
                    int value = Integer.parseInt(newValue);
                    if (value >= min && value <= max) {
                        field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2;");
                    } else {
                        field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2;");
                    }
                } catch (NumberFormatException e) {
                    field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2;");
                }
            } else {
                field.setStyle("");
            }
        });
    }
}