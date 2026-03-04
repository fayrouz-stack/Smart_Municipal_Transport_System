package alternate.smartbus.service;

import alternate.smartbus.datasource.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class PaymentService {

    public Map<String, Object> creerTicket(int voyageId, int nombreBillets,
                                           String methodePaiement, String passagerNom,
                                           String passagerEmail) throws SQLException {

        Map<String, Object> result = new HashMap<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // ✅ 1. الحصول على معلومات الرحلة (بما في ذلك السعر)
                Map<String, Object> voyageInfo = getVoyageInfo(conn, voyageId);
                if (voyageInfo == null) {
                    throw new SQLException("الرحلة غير موجودة");
                }

                // ✅ 2. استخراج السعر والمقاعد المتاحة
                double prixUnitaire = (double) voyageInfo.get("prix");
                int placesDisponibles = (int) voyageInfo.get("places");

                // ✅ 3. التحقق من توفر المقاعد
                if (nombreBillets > placesDisponibles) {
                    throw new SQLException("عدد المقاعد غير كافي. المقاعد المتاحة: " + placesDisponibles);
                }

                // ✅ 4. حساب المبلغ الإجمالي
                double montantTotal = prixUnitaire * nombreBillets;

                // ✅ 5. إنشاء رقم التذكرة
                String numeroTicket = generateTicketNumber();

                // ✅ 6. حفظ التذكرة في قاعدة البيانات
                String sqlTicket = "INSERT INTO ticket (numero, voyage_id, nombre_billets, " +
                        "montant_total, methode_paiement, passager_nom, passager_email, " +
                        "date_creation, statut) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement stmt = conn.prepareStatement(sqlTicket)) {
                    stmt.setString(1, numeroTicket);
                    stmt.setInt(2, voyageId);
                    stmt.setInt(3, nombreBillets);
                    stmt.setDouble(4, montantTotal);
                    stmt.setString(5, methodePaiement);
                    stmt.setString(6, passagerNom);
                    stmt.setString(7, passagerEmail != null ? passagerEmail : "");
                    stmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
                    stmt.setString(9, "PAYE");

                    stmt.executeUpdate();
                }

                // ✅ 7. تحديث المقاعد المتاحة
                updatePlacesDisponibles(conn, voyageId, nombreBillets);

                // ✅ 8. تسجيل المعاملة
                enregistrerTransaction(conn, numeroTicket, montantTotal, methodePaiement);

                conn.commit();

                // ✅ 9. إعداد النتيجة
                result.put("success", true);
                result.put("ticketNumber", numeroTicket);
                result.put("montantTotal", montantTotal);
                result.put("prixUnitaire", prixUnitaire);
                result.put("passagerNom", passagerNom);
                result.put("dateCreation", LocalDateTime.now());
                result.put("voyageInfo", voyageInfo);

            } catch (SQLException e) {
                conn.rollback();
                result.put("success", false);
                result.put("error", e.getMessage());
                throw e;
            }
        }

        return result;
    }

    private Map<String, Object> getVoyageInfo(Connection conn, int voyageId) throws SQLException {
        String sql = "SELECT v.*, l.nom as ligne_nom, " +
                "CONCAT(c.nom, ' ', c.prenom) as chauffeur, " +
                "h.date_voyage, h.tempDepart " +
                "FROM voyage v " +
                "JOIN ligne l ON v.ligne_id = l.id " +
                "JOIN chauffeur c ON v.conducteur_id = c.id " +
                "JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE v.id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, voyageId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Map<String, Object> info = new HashMap<>();
                info.put("id", rs.getInt("id"));
                info.put("ligne_nom", rs.getString("ligne_nom"));
                info.put("chauffeur", rs.getString("chauffeur"));
                info.put("date_voyage", rs.getDate("date_voyage"));
                info.put("tempDepart", rs.getTime("tempDepart"));
                info.put("places", rs.getInt("nombrePlacesDisponible"));
                info.put("prix", rs.getDouble("prix"));
                return info;
            }
        }
        return null;
    }

    private String generateTicketNumber() {
        long timestamp = System.currentTimeMillis();
        int random = new Random().nextInt(1000);
        return "TKT" + timestamp + String.format("%03d", random);
    }

    private void updatePlacesDisponibles(Connection conn, int voyageId, int nombreBillets)
            throws SQLException {

        String sql = "UPDATE voyage SET nombrePlacesDisponible = nombrePlacesDisponible - ? " +
                "WHERE id = ? AND nombrePlacesDisponible >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, nombreBillets);
            stmt.setInt(2, voyageId);
            stmt.setInt(3, nombreBillets);
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("فشل تحديث المقاعد. تحقق من التوفر.");
            }
        }
    }

    private void enregistrerTransaction(Connection conn, String ticketNumero,
                                        double montant, String methode) throws SQLException {

        String sql = "INSERT INTO transactions (ticket_numero, montant, methode, date) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ticketNumero);
            stmt.setDouble(2, montant);
            stmt.setString(3, methode);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
        }
    }

    public Map<String, Object> getTicketInfo(String numeroTicket) throws SQLException {
        Map<String, Object> info = new HashMap<>();

        String sql = "SELECT t.*, v.prix, v.nombrePlacesDisponible, " +
                "l.nom as ligne_nom, " +
                "CONCAT(c.nom, ' ', c.prenom) as chauffeur, " +
                "ve.marque, ve.modele, ve.matriculeFourni, " +
                "h.date_voyage, h.tempDepart, h.tempArrive " +
                "FROM ticket t " +
                "JOIN voyage v ON t.voyage_id = v.id " +
                "JOIN ligne l ON v.ligne_id = l.id " +
                "JOIN chauffeur c ON v.conducteur_id = c.id " +
                "JOIN vehicule ve ON v.vehicule_id = ve.id " +
                "JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE t.numero = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, numeroTicket);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                info.put("numero", rs.getString("numero"));
                info.put("voyage_id", rs.getInt("voyage_id"));
                info.put("nombre_billets", rs.getInt("nombre_billets"));
                info.put("montant_total", rs.getDouble("montant_total"));
                info.put("methode_paiement", rs.getString("methode_paiement"));
                info.put("passager_nom", rs.getString("passager_nom"));
                info.put("passager_email", rs.getString("passager_email"));
                info.put("date_creation", rs.getTimestamp("date_creation"));
                info.put("statut", rs.getString("statut"));
                info.put("ligne_nom", rs.getString("ligne_nom"));
                info.put("chauffeur", rs.getString("chauffeur"));
                info.put("vehicule", rs.getString("marque") + " " + rs.getString("modele"));
                info.put("date_voyage", rs.getDate("date_voyage"));
                info.put("heure_depart", rs.getTime("tempDepart"));
                info.put("heure_arrivee", rs.getTime("tempArrive"));
                info.put("prix_unitaire", rs.getDouble("prix"));
            }
        }
        return info;
    }

    public boolean annulerTicket(String numeroTicket) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Map<String, Object> ticketInfo = getTicketInfo(numeroTicket);
                if (ticketInfo == null || !"PAYE".equals(ticketInfo.get("statut"))) {
                    throw new SQLException("التذكرة غير قابلة للإلغاء");
                }

                int voyageId = (int) ticketInfo.get("voyage_id");
                int nombreBillets = (int) ticketInfo.get("nombre_billets");

                String sqlUpdate = "UPDATE ticket SET statut = 'ANNULE' WHERE numero = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
                    stmt.setString(1, numeroTicket);
                    stmt.executeUpdate();
                }

                String sqlSeats = "UPDATE voyage SET nombrePlacesDisponible = nombrePlacesDisponible + ? " +
                        "WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sqlSeats)) {
                    stmt.setInt(1, nombreBillets);
                    stmt.setInt(2, voyageId);
                    stmt.executeUpdate();
                }

                String sqlLog = "INSERT INTO annulations (ticket_numero, date_annulation) " +
                        "VALUES (?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlLog)) {
                    stmt.setString(1, numeroTicket);
                    stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                    stmt.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Map<String, Object>> getTicketsForVoyage(int voyageId) throws SQLException {
        List<Map<String, Object>> tickets = new ArrayList<>();

        String sql = "SELECT * FROM ticket WHERE voyage_id = ? ORDER BY date_creation DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, voyageId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> ticket = new HashMap<>();
                ticket.put("numero", rs.getString("numero"));
                ticket.put("nombre_billets", rs.getInt("nombre_billets"));
                ticket.put("montant_total", rs.getDouble("montant_total"));
                ticket.put("methode_paiement", rs.getString("methode_paiement"));
                ticket.put("passager_nom", rs.getString("passager_nom"));
                ticket.put("date_creation", rs.getTimestamp("date_creation"));
                ticket.put("statut", rs.getString("statut"));
                tickets.add(ticket);
            }
        }
        return tickets;
    }

    public Map<String, Object> getVentesStats(LocalDate startDate, LocalDate endDate) throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        String sql = "SELECT " +
                "COUNT(*) as total_tickets, " +
                "SUM(montant_total) as total_revenus, " +
                "SUM(nombre_billets) as total_billets, " +
                "AVG(montant_total) as moyenne_ticket, " +
                "COUNT(DISTINCT methode_paiement) as methodes_paiement " +
                "FROM ticket " +
                "WHERE DATE(date_creation) BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // ✅ استخدام java.sql.Date.valueOf مع تحديد المسار الكامل
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                stats.put("total_tickets", rs.getInt("total_tickets"));
                stats.put("total_revenus", rs.getDouble("total_revenus"));
                stats.put("total_billets", rs.getInt("total_billets"));
                stats.put("moyenne_ticket", rs.getDouble("moyenne_ticket"));
                stats.put("methodes_paiement", rs.getInt("methodes_paiement"));
            }
        }
        return stats;
    }
}