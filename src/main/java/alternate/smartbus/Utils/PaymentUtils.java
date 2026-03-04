package alternate.smartbus.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class PaymentUtils {

    // ==== توليد رقم تذكرة فريد ====
    public static String generateTicketNumber() {
        long timestamp = System.currentTimeMillis();
        int random = new Random().nextInt(10000);
        return "TKT-" + (timestamp % 1000000) + "-" + String.format("%04d", random);
    }

    // ==== توليد رقم مرجعي للدفع ====
    public static String generatePaymentReference() {
        long timestamp = System.currentTimeMillis();
        int random = new Random().nextInt(1000);
        return "PAY-" + (timestamp % 100000) + "-" + String.format("%03d", random);
    }

    // ==== توليد رمز QR للتذكرة ====
    public static String generateQRCodeData(int voyageId, String ticketNumber,
                                            String passengerName, double amount) {
        return String.format(
                "SMARTBUS\n" +
                        "Ticket: %s\n" +
                        "Voyage: %d\n" +
                        "Passager: %s\n" +
                        "Montant: %.2f DT\n" +
                        "Date: %s",
                ticketNumber, voyageId, passengerName, amount,
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        );
    }

    // ==== حساب إجمالي السعر ====
    public static double calculateTotal(double unitPrice, int quantity) {
        return unitPrice * quantity;
    }

    // ==== التحقق من صحة رقم البطاقة (خوارزمية Luhn) ====
    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isEmpty()) return false;

        String digits = cardNumber.replaceAll("\\s", "");
        if (!digits.matches("\\d{16}")) return false;

        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(digits.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) n = (n % 10) + 1;
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }

    // ==== التحقق من صحة CVV ====
    public static boolean isValidCVV(String cvv) {
        return cvv != null && cvv.matches("\\d{3,4}");
    }

    // ==== التحقق من صحة تاريخ انتهاء البطاقة ====
    public static boolean isValidExpiryDate(String expiry) {
        if (expiry == null || !expiry.matches("\\d{2}/\\d{2}")) return false;

        try {
            String[] parts = expiry.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt("20" + parts[1]);

            java.time.YearMonth expiryYearMonth = java.time.YearMonth.of(year, month);
            java.time.YearMonth currentYearMonth = java.time.YearMonth.now();

            return expiryYearMonth.isAfter(currentYearMonth) ||
                    expiryYearMonth.equals(currentYearMonth);
        } catch (Exception e) {
            return false;
        }
    }

    // ==== إخفاء رقم البطاقة ====
    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        String digits = cardNumber.replaceAll("\\s", "");
        return "**** **** **** " + digits.substring(digits.length() - 4);
    }

    // ==== تنسيق المبلغ ====
    public static String formatAmount(double amount) {
        return String.format("%.3f DT", amount);
    }

    // ==== الحصول على أيقونة طريقة الدفع ====
    public static String getPaymentMethodIcon(String method) {
        switch (method.toLowerCase()) {
            case "carte bancaire":
            case "credit card":
            case "carte":
                return "💳";
            case "espèces":
            case "cash":
                return "💰";
            case "chèque":
            case "cheque":
                return "📝";
            case "paiement mobile":
            case "mobile payment":
                return "📱";
            default:
                return "💵";
        }
    }

    // ==== الحصول على اسم طريقة الدفع المترجم ====
    public static String getPaymentMethodName(String method) {
        switch (method.toLowerCase()) {
            case "carte bancaire":
            case "credit card":
            case "carte":
                return "Carte Bancaire";
            case "espèces":
            case "cash":
                return "Espèces";
            case "chèque":
            case "cheque":
                return "Chèque";
            case "paiement mobile":
            case "mobile payment":
                return "Paiement Mobile";
            default:
                return method;
        }
    }

    // ==== إنشاء بيانات التذكرة ====
    public static Map<String, String> createTicketData(String ticketNumber,
                                                       String passengerName,
                                                       String voyageInfo,
                                                       String date,
                                                       String time,
                                                       String price,
                                                       String seats) {
        Map<String, String> data = new HashMap<>();
        data.put("ticketNumber", ticketNumber);
        data.put("passenger", passengerName);
        data.put("voyage", voyageInfo);
        data.put("date", date);
        data.put("time", time);
        data.put("price", price);
        data.put("seats", seats);
        data.put("paymentMethod", "Carte Bancaire");
        return data;
    }
}