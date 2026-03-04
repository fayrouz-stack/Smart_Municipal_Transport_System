package alternate.smartbus.service;

import alternate.smartbus.datasource.DatabaseConnection;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    // ==== توليد تقرير نصي ====
    public void genererRapportTexte(String filePath, LocalDate dateDebut, LocalDate dateFin)
            throws IOException, SQLException {

        List<String[]> data = getDataForReport(dateDebut, dateFin);
        Map<String, Object> stats = getStatsForReport(dateDebut, dateFin);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=".repeat(60));
            writer.newLine();
            writer.write("              RAPPORT SMARTBUS - GESTION DES VOYAGES");
            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();
            writer.newLine();

            writer.write("Période du rapport: " + dateDebut + " au " + dateFin);
            writer.newLine();
            writer.write("Date de génération: " + LocalDate.now());
            writer.newLine();
            writer.newLine();

            writer.write("-".repeat(60));
            writer.newLine();
            writer.write("RÉSUMÉ DES STATISTIQUES");
            writer.newLine();
            writer.write("-".repeat(60));
            writer.newLine();
            writer.write("Total voyages: " + stats.get("total_voyages"));
            writer.newLine();
            writer.write("Total revenus: " + stats.get("total_revenus") + " DT");
            writer.newLine();
            writer.write("Total passagers: " + stats.get("total_passagers"));
            writer.newLine();
            writer.write("Taux d'occupation moyen: " + stats.get("taux_occupation") + "%");
            writer.newLine();
            writer.newLine();

            writer.write("-".repeat(60));
            writer.newLine();
            writer.write("DÉTAIL DES VOYAGES");
            writer.newLine();
            writer.write("-".repeat(60));
            writer.newLine();
            writer.write("ID  | Ligne         | Chauffeur           | Date       | Départ | Arrivée | Places | Prix  | Retard");
            writer.newLine();
            writer.write("-".repeat(60));
            writer.newLine();

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            for (String[] row : data) {
                writer.write(String.format("%-4s| %-14s| %-20s| %-11s| %-7s| %-8s| %-7s| %-6s| %s",
                        row[0], row[1], row[2], row[3], row[4], row[5], row[6], row[7], row[8]));
                writer.newLine();
            }

            writer.newLine();
            writer.write("-".repeat(60));
            writer.newLine();
            writer.write("Fin du rapport");
            writer.newLine();
            writer.write("-".repeat(60));
        }
    }

    // ==== توليد تقرير CSV ====
    public void genererRapportCSV(String filePath, LocalDate dateDebut, LocalDate dateFin)
            throws IOException, SQLException {

        List<String[]> data = getDataForReport(dateDebut, dateFin);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ID,Ligne,Chauffeur,Date,Départ,Arrivée,Places,Prix,Retard");
            writer.newLine();

            for (String[] row : data) {
                writer.write(String.join(",", row));
                writer.newLine();
            }

            writer.newLine();
            writer.write("Rapport généré le," + LocalDate.now());
            writer.newLine();
            writer.write("Période," + dateDebut + " au " + dateFin);
        }
    }

    // ==== توليد تقرير HTML ====
    public void genererRapportHTML(String filePath, LocalDate dateDebut, LocalDate dateFin)
            throws IOException, SQLException {

        List<String[]> data = getDataForReport(dateDebut, dateFin);
        Map<String, Object> stats = getStatsForReport(dateDebut, dateFin);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("<!DOCTYPE html>");
            writer.newLine();
            writer.write("<html lang='fr'>");
            writer.newLine();
            writer.write("<head>");
            writer.newLine();
            writer.write("    <meta charset='UTF-8'>");
            writer.newLine();
            writer.write("    <title>Rapport SmartBus</title>");
            writer.newLine();
            writer.write("    <style>");
            writer.newLine();
            writer.write("        body { font-family: Arial, sans-serif; margin: 20px; }");
            writer.newLine();
            writer.write("        .header { text-align: center; margin-bottom: 30px; }");
            writer.newLine();
            writer.write("        h1 { color: #2c3e50; }");
            writer.newLine();
            writer.write("        .stats { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin-bottom: 20px; }");
            writer.newLine();
            writer.write("        .stat-item { display: inline-block; margin-right: 30px; }");
            writer.newLine();
            writer.write("        .stat-value { font-size: 24px; font-weight: bold; color: #3498db; }");
            writer.newLine();
            writer.write("        .stat-label { color: #7f8c8d; }");
            writer.newLine();
            writer.write("        table { width: 100%; border-collapse: collapse; margin-top: 20px; }");
            writer.newLine();
            writer.write("        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            writer.newLine();
            writer.write("        th { background-color: #3498db; color: white; }");
            writer.newLine();
            writer.write("        tr:nth-child(even) { background-color: #f2f2f2; }");
            writer.newLine();
            writer.write("        tr:hover { background-color: #e8f4fc; }");
            writer.newLine();
            writer.write("        .footer { margin-top: 30px; text-align: center; color: #7f8c8d; font-size: 12px; }");
            writer.newLine();
            writer.write("    </style>");
            writer.newLine();
            writer.write("</head>");
            writer.newLine();
            writer.write("<body>");
            writer.newLine();

            writer.write("    <div class='header'>");
            writer.newLine();
            writer.write("        <h1>🚌 SMARTBUS - Rapport des Voyages</h1>");
            writer.newLine();
            writer.write("        <p>Période: " + dateDebut + " au " + dateFin + "</p>");
            writer.newLine();
            writer.write("        <p>Date de génération: " + LocalDate.now() + "</p>");
            writer.newLine();
            writer.write("    </div>");
            writer.newLine();

            writer.write("    <div class='stats'>");
            writer.newLine();
            writer.write("        <div class='stat-item'>");
            writer.newLine();
            writer.write("            <div class='stat-value'>" + stats.get("total_voyages") + "</div>");
            writer.newLine();
            writer.write("            <div class='stat-label'>Voyages</div>");
            writer.newLine();
            writer.write("        </div>");
            writer.newLine();
            writer.write("        <div class='stat-item'>");
            writer.newLine();
            writer.write("            <div class='stat-value'>" + stats.get("total_revenus") + " DT</div>");
            writer.newLine();
            writer.write("            <div class='stat-label'>Revenus</div>");
            writer.newLine();
            writer.write("        </div>");
            writer.newLine();
            writer.write("        <div class='stat-item'>");
            writer.newLine();
            writer.write("            <div class='stat-value'>" + stats.get("total_passagers") + "</div>");
            writer.newLine();
            writer.write("            <div class='stat-label'>Passagers</div>");
            writer.newLine();
            writer.write("        </div>");
            writer.newLine();
            writer.write("        <div class='stat-item'>");
            writer.newLine();
            writer.write("            <div class='stat-value'>" + stats.get("taux_occupation") + "%</div>");
            writer.newLine();
            writer.write("            <div class='stat-label'>Taux d'occupation</div>");
            writer.newLine();
            writer.write("        </div>");
            writer.newLine();
            writer.write("    </div>");
            writer.newLine();

            writer.write("    <table>");
            writer.newLine();
            writer.write("        <thead>");
            writer.newLine();
            writer.write("            <tr>");
            writer.newLine();
            writer.write("                <th>ID</th>");
            writer.newLine();
            writer.write("                <th>Ligne</th>");
            writer.newLine();
            writer.write("                <th>Chauffeur</th>");
            writer.newLine();
            writer.write("                <th>Date</th>");
            writer.newLine();
            writer.write("                <th>Départ</th>");
            writer.newLine();
            writer.write("                <th>Arrivée</th>");
            writer.newLine();
            writer.write("                <th>Places</th>");
            writer.newLine();
            writer.write("                <th>Prix</th>");
            writer.newLine();
            writer.write("                <th>Retard</th>");
            writer.newLine();
            writer.write("            </tr>");
            writer.newLine();
            writer.write("        </thead>");
            writer.newLine();
            writer.write("        <tbody>");
            writer.newLine();

            for (String[] row : data) {
                writer.write("            <tr>");
                writer.newLine();
                for (String cell : row) {
                    writer.write("                <td>" + cell + "</td>");
                    writer.newLine();
                }
                writer.write("            </tr>");
                writer.newLine();
            }

            writer.write("        </tbody>");
            writer.newLine();
            writer.write("    </table>");
            writer.newLine();

            writer.write("    <div class='footer'>");
            writer.newLine();
            writer.write("        <p>© 2024 SmartBus - Système de Transport Intelligent</p>");
            writer.newLine();
            writer.write("        <p>Rapport généré automatiquement</p>");
            writer.newLine();
            writer.write("    </div>");
            writer.newLine();

            writer.write("</body>");
            writer.newLine();
            writer.write("</html>");
        }
    }

    // ==== الحصول على بيانات التقرير ====
    private List<String[]> getDataForReport(LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        List<String[]> data = new ArrayList<>();

        String sql = "SELECT v.id, l.nom as ligne, " +
                "CONCAT(c.nom, ' ', c.prenom) as chauffeur, " +
                "h.date_voyage, TIME(h.tempDepart), TIME(h.tempArrive), " +
                "v.nombrePlacesDisponible, v.prix, h.retardEstime " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE h.date_voyage BETWEEN ? AND ? " +
                "ORDER BY h.date_voyage, h.tempDepart";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(dateDebut));
            stmt.setDate(2, Date.valueOf(dateFin));

            ResultSet rs = stmt.executeQuery();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            while (rs.next()) {
                String[] row = {
                        String.valueOf(rs.getInt("id")),
                        rs.getString("ligne"),
                        rs.getString("chauffeur"),
                        rs.getDate("date_voyage").toLocalDate().format(dateFormatter),
                        rs.getString("TIME(h.tempDepart)"),
                        rs.getString("TIME(h.tempArrive)"),
                        String.valueOf(rs.getInt("nombrePlacesDisponible")),
                        String.format("%.2f", rs.getDouble("prix")),
                        String.valueOf(rs.getInt("retardEstime"))
                };
                data.add(row);
            }
        }

        return data;
    }

    // ==== الحصول على إحصائيات التقرير ====
    private Map<String, Object> getStatsForReport(LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        String sql = "SELECT " +
                "COUNT(v.id) as total_voyages, " +
                "SUM(v.prix * (100 - v.nombrePlacesDisponible)) as total_revenus, " +
                "SUM(100 - v.nombrePlacesDisponible) as total_passagers, " +
                "AVG((100 - v.nombrePlacesDisponible) / 100.0 * 100) as taux_occupation " +
                "FROM voyage v " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE h.date_voyage BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(dateDebut));
            stmt.setDate(2, Date.valueOf(dateFin));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("total_voyages", rs.getInt("total_voyages"));
                stats.put("total_revenus", String.format("%.2f", rs.getDouble("total_revenus")));
                stats.put("total_passagers", rs.getInt("total_passagers"));
                stats.put("taux_occupation", String.format("%.1f", rs.getDouble("taux_occupation")));
                return stats;
            }
        }

        return Map.of(
                "total_voyages", 0,
                "total_revenus", "0.00",
                "total_passagers", 0,
                "taux_occupation", "0.0"
        );
    }

    // ==== تقرير التذاكر ====
    public void genererRapportTickets(String filePath, LocalDate dateDebut, LocalDate dateFin)
            throws IOException, SQLException {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=".repeat(60));
            writer.newLine();
            writer.write("              RAPPORT DES TICKETS - SMARTBUS");
            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();
            writer.newLine();

            writer.write("Période: " + dateDebut + " au " + dateFin);
            writer.newLine();
            writer.write("Date de génération: " + LocalDate.now());
            writer.newLine();
            writer.newLine();

            String sql = "SELECT t.numero, t.passager_nom, t.nombre_billets, " +
                    "t.montant_total, t.methode_paiement, t.date_creation, t.statut, " +
                    "l.nom as ligne, CONCAT(c.nom, ' ', c.prenom) as chauffeur " +
                    "FROM ticket t " +
                    "JOIN voyage v ON t.voyage_id = v.id " +
                    "JOIN ligne l ON v.ligne_id = l.id " +
                    "JOIN chauffeur c ON v.conducteur_id = c.id " +
                    "WHERE DATE(t.date_creation) BETWEEN ? AND ? " +
                    "ORDER BY t.date_creation DESC";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setDate(1, Date.valueOf(dateDebut));
                stmt.setDate(2, Date.valueOf(dateFin));

                ResultSet rs = stmt.executeQuery();

                writer.write("Numéro Ticket | Passager | Billets | Montant | Méthode | Date | Statut | Ligne | Chauffeur");
                writer.newLine();
                writer.write("-".repeat(100));
                writer.newLine();

                while (rs.next()) {
                    writer.write(String.format("%-13s| %-9s| %-8s| %-8s| %-8s| %-11s| %-7s| %-6s| %s",
                            rs.getString("numero"),
                            rs.getString("passager_nom"),
                            rs.getInt("nombre_billets"),
                            rs.getDouble("montant_total") + " DT",
                            rs.getString("methode_paiement"),
                            rs.getDate("date_creation"),
                            rs.getString("statut"),
                            rs.getString("ligne"),
                            rs.getString("chauffeur")));
                    writer.newLine();
                }

                // الإحصائيات
                String sqlStats = "SELECT " +
                        "COUNT(*) as total_tickets, " +
                        "SUM(montant_total) as total_revenus, " +
                        "SUM(nombre_billets) as total_billets " +
                        "FROM ticket " +
                        "WHERE DATE(date_creation) BETWEEN ? AND ?";

                try (PreparedStatement stmtStats = conn.prepareStatement(sqlStats)) {
                    stmtStats.setDate(1, Date.valueOf(dateDebut));
                    stmtStats.setDate(2, Date.valueOf(dateFin));

                    ResultSet rsStats = stmtStats.executeQuery();
                    if (rsStats.next()) {
                        writer.newLine();
                        writer.write("-".repeat(60));
                        writer.newLine();
                        writer.write("RÉSUMÉ:");
                        writer.newLine();
                        writer.write("Total tickets: " + rsStats.getInt("total_tickets"));
                        writer.newLine();
                        writer.write("Total revenus: " + rsStats.getDouble("total_revenus") + " DT");
                        writer.newLine();
                        writer.write("Total billets vendus: " + rsStats.getInt("total_billets"));
                        writer.newLine();
                    }
                }
            }

            writer.newLine();
            writer.write("=".repeat(60));
            writer.newLine();
            writer.write("Fin du rapport");
        }
    }
}