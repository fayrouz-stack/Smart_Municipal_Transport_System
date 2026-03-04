package alternate.smartbus.utils;

import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import java.time.LocalDate;
import java.util.regex.Pattern;
import java.util.*;

public class ValidationUtils {

    // ==== الأنماط ====
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{8,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@(.+)$"
    );
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]{2,50}$");
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s,.-]{5,100}$");
    private static final Pattern NUMERIC_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");
    private static final Pattern MATRICULE_PATTERN = Pattern.compile("^[0-9]{1,4}TUN[0-9]{1,4}$");

    // ==== التحقق الأساسي ====
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isNumber(String value) {
        return value != null && NUMERIC_PATTERN.matcher(value).matches();
    }

    public static boolean isDecimal(String value) {
        return value != null && DECIMAL_PATTERN.matcher(value).matches();
    }

    public static boolean isTimeValid(String time) {
        return time != null && TIME_PATTERN.matcher(time).matches();
    }

    public static boolean isEmailValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isPhoneValid(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    public static boolean isNameValid(String name) {
        return name != null && NAME_PATTERN.matcher(name).matches();
    }

    public static boolean isAddressValid(String address) {
        return address != null && ADDRESS_PATTERN.matcher(address).matches();
    }

    public static boolean isMatriculeValid(String matricule) {
        return matricule != null && MATRICULE_PATTERN.matcher(matricule).matches();
    }

    // ==== التحقق من النطاق ====
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    public static boolean isPositive(int value) {
        return value > 0;
    }

    public static boolean isPositive(double value) {
        return value > 0;
    }

    public static boolean isNonNegative(int value) {
        return value >= 0;
    }

    public static boolean isNonNegative(double value) {
        return value >= 0;
    }

    // ==== التحقق من صحة المقاعد والسعر ====
    public static boolean isPlacesValid(int places) {
        return isInRange(places, 1, 100);
    }

    public static boolean isPriceValid(double price) {
        return isInRange(price, 0.1, 1000.0);
    }

    // ==== التحقق من التواريخ ====
    public static boolean isDateValid(LocalDate date) {
        return date != null && !date.isBefore(LocalDate.now());
    }

    public static boolean isDateRangeValid(LocalDate start, LocalDate end) {
        return start != null && end != null && !start.isAfter(end);
    }

    public static boolean isDateAfter(LocalDate date, LocalDate reference) {
        return date != null && reference != null && date.isAfter(reference);
    }

    public static boolean isDateBefore(LocalDate date, LocalDate reference) {
        return date != null && reference != null && date.isBefore(reference);
    }

    public static boolean isDateBetween(LocalDate date, LocalDate start, LocalDate end) {
        return date != null && start != null && end != null &&
                !date.isBefore(start) && !date.isAfter(end);
    }

    // ==== التحقق من المجموعات ====
    public static boolean isSelectionValid(ComboBox<?> comboBox) {
        return comboBox != null && comboBox.getValue() != null;
    }

    public static boolean isDateSelectionValid(DatePicker datePicker) {
        return datePicker != null && datePicker.getValue() != null;
    }

    public static boolean isTextFieldValid(TextField textField) {
        return textField != null && isNotEmpty(textField.getText());
    }

    public static boolean isTextFieldNumeric(TextField textField) {
        return textField != null && isNumber(textField.getText());
    }

    public static boolean isTextFieldDecimal(TextField textField) {
        return textField != null && isDecimal(textField.getText());
    }

    // ✅ دالة التحقق من المقاعد في الوقت الحقيقي
    public static void setupPlacesValidation(TextField field) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                try {
                    int places = Integer.parseInt(newValue);
                    if (isPlacesValid(places)) {
                        field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2; -fx-border-radius: 5;");
                    } else {
                        field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2; -fx-border-radius: 5;");
                    }
                } catch (NumberFormatException e) {
                    field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2; -fx-border-radius: 5;");
                }
            } else {
                field.setStyle("");
            }
        });
    }

    // ✅ دالة التحقق من السعر في الوقت الحقيقي
    public static void setupPrixValidation(TextField field) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*\\.?\\d*")) {
                field.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                try {
                    double prix = Double.parseDouble(newValue);
                    if (isPriceValid(prix)) {
                        field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2; -fx-border-radius: 5;");
                    } else {
                        field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2; -fx-border-radius: 5;");
                    }
                } catch (NumberFormatException e) {
                    field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2; -fx-border-radius: 5;");
                }
            } else {
                field.setStyle("");
            }
        });
    }

    // ✅ دالة التحقق من الأرقام في الوقت الحقيقي
    public static void setupNumericValidation(TextField field, int min, int max) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                field.setText(oldValue);
            } else if (!newValue.isEmpty()) {
                try {
                    int value = Integer.parseInt(newValue);
                    if (value >= min && value <= max) {
                        field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2; -fx-border-radius: 5;");
                    } else {
                        field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2; -fx-border-radius: 5;");
                    }
                } catch (NumberFormatException e) {
                    field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2; -fx-border-radius: 5;");
                }
            } else {
                field.setStyle("");
            }
        });
    }

    // ==== التحقق المتقدم ====
    public static boolean isAgeValid(int age) {
        return isInRange(age, 18, 70);
    }

    public static boolean isCapacityValid(int capacity) {
        return isInRange(capacity, 10, 100);
    }

    public static boolean isKilometrageValid(int km) {
        return isNonNegative(km) && km <= 1000000;
    }

    public static boolean isYearValid(int year) {
        int currentYear = LocalDate.now().getYear();
        return isInRange(year, 2000, currentYear);
    }

    // ==== رسائل التحقق ====
    public static String getRequiredMessage(String fieldName) {
        return fieldName + " مطلوب";
    }

    public static String getNumberMessage(String fieldName) {
        return fieldName + " يجب أن يكون رقماً";
    }

    public static String getDecimalMessage(String fieldName) {
        return fieldName + " يجب أن يكون رقماً عشرياً";
    }

    public static String getRangeMessage(String fieldName, int min, int max) {
        return fieldName + " يجب أن يكون بين " + min + " و " + max;
    }

    public static String getRangeMessage(String fieldName, double min, double max) {
        return fieldName + " يجب أن يكون بين " + min + " و " + max;
    }

    public static String getPositiveMessage(String fieldName) {
        return fieldName + " يجب أن يكون موجباً";
    }

    public static String getNonNegativeMessage(String fieldName) {
        return fieldName + " يجب أن يكون غير سالب";
    }

    public static String getEmailMessage() {
        return "البريد الإلكتروني غير صحيح";
    }

    public static String getPhoneMessage() {
        return "رقم الهاتف يجب أن يحتوي على 8 إلى 15 رقم";
    }

    public static String getNameMessage() {
        return "الاسم يجب أن يحتوي على 2 إلى 50 حرفاً";
    }

    public static String getAddressMessage() {
        return "العنوان يجب أن يحتوي على 5 إلى 100 حرف";
    }

    public static String getTimeMessage() {
        return "الوقت يجب أن يكون بالتنسيق HH:mm";
    }

    public static String getDateMessage() {
        return "التاريخ يجب أن يكون في المستقبل";
    }

    public static String getSelectionMessage(String fieldName) {
        return "الرجاء اختيار " + fieldName;
    }

    // ==== التحقق مع إرجاع الرسالة ====
    public static ValidationResult validateNotEmpty(String value, String fieldName) {
        if (!isNotEmpty(value)) {
            return new ValidationResult(false, getRequiredMessage(fieldName));
        }
        return new ValidationResult(true, "");
    }

    public static ValidationResult validateNumber(String value, String fieldName) {
        ValidationResult required = validateNotEmpty(value, fieldName);
        if (!required.isValid()) return required;

        if (!isNumber(value)) {
            return new ValidationResult(false, getNumberMessage(fieldName));
        }
        return new ValidationResult(true, "");
    }

    public static ValidationResult validateDecimal(String value, String fieldName) {
        ValidationResult required = validateNotEmpty(value, fieldName);
        if (!required.isValid()) return required;

        if (!isDecimal(value)) {
            return new ValidationResult(false, getDecimalMessage(fieldName));
        }
        return new ValidationResult(true, "");
    }

    public static ValidationResult validatePlaces(String value) {
        ValidationResult numberResult = validateNumber(value, "عدد المقاعد");
        if (!numberResult.isValid()) return numberResult;

        int places = Integer.parseInt(value);
        if (!isPlacesValid(places)) {
            return new ValidationResult(false, getRangeMessage("عدد المقاعد", 1, 100));
        }
        return new ValidationResult(true, "");
    }

    public static ValidationResult validatePrice(String value) {
        ValidationResult decimalResult = validateDecimal(value, "السعر");
        if (!decimalResult.isValid()) return decimalResult;

        double price = Double.parseDouble(value);
        if (!isPriceValid(price)) {
            return new ValidationResult(false, getRangeMessage("السعر", 0.1, 1000.0));
        }
        return new ValidationResult(true, "");
    }

    // ==== فئة نتيجة التحقق ====
    public static class ValidationResult {
        private boolean valid;
        private String message;

        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return valid ? "Valid" : "Invalid: " + message;
        }
    }

    // ==== التحقق في الوقت الحقيقي لـ JavaFX ====
    public static void addRealTimeValidation(TextField field, ValidationType type) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                field.setStyle("");
                return;
            }

            boolean isValid = false;

            switch (type) {
                case NUMERIC:
                    isValid = isNumber(newValue);
                    break;
                case DECIMAL:
                    isValid = isDecimal(newValue);
                    break;
                case EMAIL:
                    isValid = isEmailValid(newValue);
                    break;
                case PHONE:
                    isValid = isPhoneValid(newValue);
                    break;
                case NAME:
                    isValid = isNameValid(newValue);
                    break;
                case TIME:
                    isValid = isTimeValid(newValue);
                    break;
            }

            if (isValid) {
                field.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 2px; -fx-border-radius: 5;");
            } else {
                field.setStyle("-fx-border-color: #F44336; -fx-border-width: 2px; -fx-border-radius: 5;");
            }
        });
    }

    public enum ValidationType {
        NUMERIC, DECIMAL, EMAIL, PHONE, NAME, TIME
    }

    // ==== التحقق من نموذج كامل ====
    public static Map<String, ValidationResult> validateVoyageForm(
            String places, String price, String chauffeur,
            LocalDate date, String ligne, String vehicule) {

        Map<String, ValidationResult> results = new HashMap<>();

        results.put("places", validatePlaces(places));
        results.put("price", validatePrice(price));
        results.put("chauffeur", validateNotEmpty(chauffeur, "السائق"));
        results.put("date", validateDate(date, "التاريخ"));
        results.put("ligne", validateNotEmpty(ligne, "الخط"));
        results.put("vehicule", validateNotEmpty(vehicule, "المركبة"));

        return results;
    }

    public static ValidationResult validateDate(LocalDate date, String fieldName) {
        if (date == null) {
            return new ValidationResult(false, getRequiredMessage(fieldName));
        }

        if (!isDateValid(date)) {
            return new ValidationResult(false, getDateMessage());
        }
        return new ValidationResult(true, "");
    }

    public static boolean isFormValid(Map<String, ValidationResult> results) {
        return results.values().stream().allMatch(ValidationResult::isValid);
    }

    public static String getFormErrors(Map<String, ValidationResult> results) {
        return results.entrySet().stream()
                .filter(entry -> !entry.getValue().isValid())
                .map(entry -> entry.getValue().getMessage())
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    // ==== توليد أرقام التحقق ====
    public static String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    public static String generateTicketNumber() {
        long timestamp = System.currentTimeMillis();
        int random = new Random().nextInt(1000);
        return "TKT" + timestamp % 100000 + String.format("%03d", random);
    }

    public static String generateReservationCode() {
        return "RES" + System.currentTimeMillis() % 100000;
    }
}