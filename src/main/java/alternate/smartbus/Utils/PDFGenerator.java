package alternate.smartbus.utils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class PDFGenerator {

    // ==== توليد تقرير نصي ====
    public static void generateTextReport(String filePath, String title,
                                          List<String[]> data, String[] headers,
                                          Map<String, Object> statistics) throws IOException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=".repeat(80));
            writer.newLine();
            writer.write(centerText(title, 80));
            writer.newLine();
            writer.write("=".repeat(80));
            writer.newLine();
            writer.newLine();

            writer.write("Date de génération: " + LocalDate.now());
            writer.newLine();
            writer.newLine();

            // الإحصائيات
            if (statistics != null && !statistics.isEmpty()) {
                writer.write("STATISTIQUES");
                writer.newLine();
                writer.write("-".repeat(40));
                writer.newLine();

                for (Map.Entry<String, Object> entry : statistics.entrySet()) {
                    writer.write(String.format("%-30s: %s",
                            entry.getKey(), entry.getValue()));
                    writer.newLine();
                }
                writer.newLine();
            }

            // البيانات
            writer.write("DONNÉES DÉTAILLÉES");
            writer.newLine();
            writer.write("-".repeat(80));
            writer.newLine();

            // الرؤوس
            if (headers != null && headers.length > 0) {
                for (int i = 0; i < headers.length; i++) {
                    writer.write(String.format("%-15s", headers[i]));
                    if (i < headers.length - 1) writer.write(" | ");
                }
                writer.newLine();
                writer.write("-".repeat(80));
                writer.newLine();
            }

            // الصفوف
            for (String[] row : data) {
                for (int i = 0; i < row.length; i++) {
                    writer.write(String.format("%-15s", truncate(row[i], 15)));
                    if (i < row.length - 1) writer.write(" | ");
                }
                writer.newLine();
            }

            writer.newLine();
            writer.write("=".repeat(80));
            writer.newLine();
            writer.write(centerText("Fin du rapport", 80));
            writer.newLine();
            writer.write("=".repeat(80));
        }
    }

    private static String centerText(String text, int width) {
        if (text.length() >= width) return text;

        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }

    private static String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    // ==== توليد تقرير CSV ====
    public static void generateCSVReport(String filePath, String title,
                                         List<String[]> data, String[] headers) throws IOException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // العنوان والتاريخ
            writer.write("# " + title);
            writer.newLine();
            writer.write("# Date: " + LocalDate.now());
            writer.newLine();
            writer.newLine();

            // الرؤوس
            if (headers != null && headers.length > 0) {
                writer.write(String.join(",", headers));
                writer.newLine();
            }

            // البيانات
            for (String[] row : data) {
                // الهروب من الفواصل داخل النص
                String[] escapedRow = new String[row.length];
                for (int i = 0; i < row.length; i++) {
                    if (row[i] != null && row[i].contains(",")) {
                        escapedRow[i] = "\"" + row[i] + "\"";
                    } else {
                        escapedRow[i] = row[i] != null ? row[i] : "";
                    }
                }
                writer.write(String.join(",", escapedRow));
                writer.newLine();
            }

            writer.newLine();
            writer.write("# End of report");
        }
    }

    // ==== توليد تقرير HTML ====
    public static void generateHTMLReport(String filePath, String title,
                                          List<String[]> data, String[] headers,
                                          Map<String, Object> statistics) throws IOException {

        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>\n");
        html.append("<html lang='fr'>\n");
        html.append("<head>\n");
        html.append("    <meta charset='UTF-8'>\n");
        html.append("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n");
        html.append("    <title>").append(title).append("</title>\n");
        html.append("    <style>\n");
        html.append("        * { margin: 0; padding: 0; box-sizing: border-box; }\n");
        html.append("        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333; background-color: #f8f9fa; padding: 20px; }\n");
        html.append("        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 20px rgba(0,0,0,0.1); }\n");
        html.append("        .header { text-align: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 3px solid #3498db; }\n");
        html.append("        h1 { color: #2c3e50; margin-bottom: 10px; }\n");
        html.append("        .subtitle { color: #7f8c8d; font-size: 14px; }\n");
        html.append("        .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px; }\n");
        html.append("        .stat-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; border-radius: 8px; text-align: center; }\n");
        html.append("        .stat-value { font-size: 32px; font-weight: bold; margin-bottom: 5px; }\n");
        html.append("        .stat-label { font-size: 14px; opacity: 0.9; }\n");
        html.append("        table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n");
        html.append("        th { background-color: #3498db; color: white; padding: 15px; text-align: left; font-weight: 600; }\n");
        html.append("        td { padding: 12px 15px; border-bottom: 1px solid #ddd; }\n");
        html.append("        tr:nth-child(even) { background-color: #f9f9f9; }\n");
        html.append("        tr:hover { background-color: #f1f8ff; }\n");
        html.append("        .footer { margin-top: 40px; text-align: center; padding-top: 20px; border-top: 1px solid #ddd; color: #7f8c8d; font-size: 12px; }\n");
        html.append("        .logo { font-size: 24px; font-weight: bold; color: #3498db; margin-bottom: 10px; }\n");
        html.append("        .print-btn { background: #3498db; color: white; border: none; padding: 10px 20px; border-radius: 5px; cursor: pointer; margin-top: 20px; }\n");
        html.append("        .print-btn:hover { background: #2980b9; }\n");
        html.append("    </style>\n");
        html.append("</head>\n");
        html.append("<body>\n");

        html.append("<div class='container'>\n");

        // الرأس
        html.append("<div class='header'>\n");
        html.append("    <div class='logo'>🚌 SMARTBUS</div>\n");
        html.append("    <h1>").append(title).append("</h1>\n");
        html.append("    <div class='subtitle'>\n");
        html.append("        Généré le ").append(LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        html.append("    </div>\n");
        html.append("</div>\n");

        // الإحصائيات
        if (statistics != null && !statistics.isEmpty()) {
            html.append("<div class='stats-grid'>\n");
            for (Map.Entry<String, Object> entry : statistics.entrySet()) {
                html.append("<div class='stat-card'>\n");
                html.append("    <div class='stat-value'>").append(entry.getValue()).append("</div>\n");
                html.append("    <div class='stat-label'>").append(entry.getKey()).append("</div>\n");
                html.append("</div>\n");
            }
            html.append("</div>\n");
        }

        // الجدول
        html.append("<table>\n");
        html.append("<thead>\n");
        html.append("<tr>\n");
        if (headers != null) {
            for (String header : headers) {
                html.append("<th>").append(header).append("</th>\n");
            }
        }
        html.append("</tr>\n");
        html.append("</thead>\n");
        html.append("<tbody>\n");

        for (String[] row : data) {
            html.append("<tr>\n");
            for (String cell : row) {
                html.append("<td>").append(cell != null ? cell : "").append("</td>\n");
            }
            html.append("</tr>\n");
        }

        html.append("</tbody>\n");
        html.append("</table>\n");

        // زر الطباعة
        html.append("<div style='text-align: center; margin-top: 30px;'>\n");
        html.append("<button class='print-btn' onclick='window.print()'>🖨️ Imprimer le rapport</button>\n");
        html.append("</div>\n");

        // التذييل
        html.append("<div class='footer'>\n");
        html.append("    <p>© 2024 SmartBus - Système de Transport Intelligent</p>\n");
        html.append("    <p>Ce rapport a été généré automatiquement</p>\n");
        html.append("</div>\n");

        html.append("</div>\n");
        html.append("</body>\n");
        html.append("</html>\n");

        Files.write(Paths.get(filePath), html.toString().getBytes());
    }

    // ==== توليد تذكرة HTML ====
    public static void generateHTMLTicket(String filePath, Map<String, String> ticketData)
            throws IOException {

        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>\n");
        html.append("<html>\n");
        html.append("<head>\n");
        html.append("<meta charset='UTF-8'>\n");
        html.append("<title>Ticket SmartBus</title>\n");
        html.append("<style>\n");
        html.append("@media print {\n");
        html.append("    @page { size: auto; margin: 0; }\n");
        html.append("    body { margin: 0; padding: 0; }\n");
        html.append("}\n");
        html.append(".ticket {\n");
        html.append("    width: 300px;\n");
        html.append("    margin: 20px auto;\n");
        html.append("    border: 2px solid #000;\n");
        html.append("    padding: 20px;\n");
        html.append("    font-family: 'Courier New', monospace;\n");
        html.append("    background: white;\n");
        html.append("}\n");
        html.append(".header {\n");
        html.append("    text-align: center;\n");
        html.append("    border-bottom: 2px dashed #000;\n");
        html.append("    padding-bottom: 10px;\n");
        html.append("    margin-bottom: 15px;\n");
        html.append("}\n");
        html.append(".header h1 {\n");
        html.append("    margin: 0;\n");
        html.append("    font-size: 24px;\n");
        html.append("}\n");
        html.append(".info {\n");
        html.append("    margin: 8px 0;\n");
        html.append("}\n");
        html.append(".label {\n");
        html.append("    font-weight: bold;\n");
        html.append("    display: inline-block;\n");
        html.append("    width: 100px;\n");
        html.append("}\n");
        html.append(".barcode {\n");
        html.append("    text-align: center;\n");
        html.append("    margin: 20px 0;\n");
        html.append("    font-family: 'Libre Barcode 128', cursive;\n");
        html.append("    font-size: 40px;\n");
        html.append("}\n");
        html.append(".footer {\n");
        html.append("    text-align: center;\n");
        html.append("    font-size: 10px;\n");
        html.append("    margin-top: 20px;\n");
        html.append("    border-top: 1px dashed #000;\n");
        html.append("    padding-top: 10px;\n");
        html.append("}\n");
        html.append("</style>\n");
        html.append("</head>\n");
        html.append("<body>\n");

        html.append("<div class='ticket'>\n");
        html.append("<div class='header'>\n");
        html.append("<h1>🚌 SMARTBUS</h1>\n");
        html.append("<div>BILLET DE VOYAGE</div>\n");
        html.append("</div>\n");

        if (ticketData.containsKey("ticketNumber")) {
            html.append("<div class='info'><span class='label'>N°:</span>")
                    .append(ticketData.get("ticketNumber")).append("</div>\n");
        }

        if (ticketData.containsKey("passenger")) {
            html.append("<div class='info'><span class='label'>Passager:</span>")
                    .append(ticketData.get("passenger")).append("</div>\n");
        }

        if (ticketData.containsKey("ligne")) {
            html.append("<div class='info'><span class='label'>Ligne:</span>")
                    .append(ticketData.get("ligne")).append("</div>\n");
        }

        if (ticketData.containsKey("date")) {
            html.append("<div class='info'><span class='label'>Date:</span>")
                    .append(ticketData.get("date")).append("</div>\n");
        }

        if (ticketData.containsKey("time")) {
            html.append("<div class='info'><span class='label'>Heure:</span>")
                    .append(ticketData.get("time")).append("</div>\n");
        }

        if (ticketData.containsKey("seats")) {
            html.append("<div class='info'><span class='label'>Places:</span>")
                    .append(ticketData.get("seats")).append("</div>\n");
        }

        if (ticketData.containsKey("price")) {
            html.append("<div class='info'><span class='label'>Prix:</span>")
                    .append(ticketData.get("price")).append(" DT</div>\n");
        }

        // الباركود
        html.append("<div class='barcode'>\n");
        if (ticketData.containsKey("ticketNumber")) {
            html.append("*").append(ticketData.get("ticketNumber")).append("*");
        }
        html.append("</div>\n");

        html.append("<div class='footer'>\n");
        html.append("Présentez ce billet au chauffeur<br>\n");
        html.append("Merci de voyager avec SmartBus<br>\n");
        html.append(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        html.append("</div>\n");

        html.append("</div>\n");
        html.append("</body>\n");
        html.append("</html>\n");

        Files.write(Paths.get(filePath), html.toString().getBytes());
    }

    // ==== توليد تقرير مالي ====
    public static void generateFinancialReport(String filePath,
                                               Map<String, Double> dailyRevenue,
                                               Map<String, Integer> ticketCount,
                                               LocalDate startDate,
                                               LocalDate endDate) throws IOException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=".repeat(80));
            writer.newLine();
            writer.write(centerText("RAPPORT FINANCIER - SMARTBUS", 80));
            writer.newLine();
            writer.write("=".repeat(80));
            writer.newLine();
            writer.newLine();

            writer.write("Période: " + startDate + " au " + endDate);
            writer.newLine();
            writer.write("Date de génération: " + LocalDate.now());
            writer.newLine();
            writer.newLine();

            writer.write("-".repeat(80));
            writer.newLine();
            writer.write("REVENUS JOURNALIERS");
            writer.newLine();
            writer.write("-".repeat(80));
            writer.newLine();

            double totalRevenue = 0;
            int totalTickets = 0;

            writer.write(String.format("%-12s | %-15s | %-10s | %-15s",
                    "Date", "Revenus (DT)", "Tickets", "Moyenne/Ticket"));
            writer.newLine();
            writer.write("-".repeat(80));
            writer.newLine();

            for (Map.Entry<String, Double> entry : dailyRevenue.entrySet()) {
                String date = entry.getKey();
                Double revenue = entry.getValue();
                Integer tickets = ticketCount.getOrDefault(date, 0);
                double average = tickets > 0 ? revenue / tickets : 0;

                writer.write(String.format("%-12s | %-15.2f | %-10d | %-15.2f",
                        date, revenue, tickets, average));
                writer.newLine();

                totalRevenue += revenue;
                totalTickets += tickets;
            }

            writer.newLine();
            writer.write("-".repeat(80));
            writer.newLine();
            writer.write("RÉSUMÉ:");
            writer.newLine();
            writer.write(String.format("Total revenus: %.2f DT", totalRevenue));
            writer.newLine();
            writer.write(String.format("Total tickets: %d", totalTickets));
            writer.newLine();
            writer.write(String.format("Moyenne par ticket: %.2f DT",
                    totalTickets > 0 ? totalRevenue / totalTickets : 0));
            writer.newLine();

            writer.newLine();
            writer.write("=".repeat(80));
            writer.newLine();
            writer.write("Fin du rapport");
        }
    }
}