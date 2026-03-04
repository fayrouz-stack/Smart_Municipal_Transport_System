package alternate.smartbus.service;

import alternate.smartbus.datasource.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StatistiqueService {

    // ==== الإحصائيات العامة ====
    public Map<String, Integer> getStatistiquesGenerales() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();

        try (Connection conn = DatabaseConnection.getConnection()) {
            // إجمالي الرحلات
            String sqlTotal = "SELECT COUNT(*) as total FROM voyage";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlTotal)) {
                if (rs.next()) stats.put("total_voyages", rs.getInt("total"));
            }

            // المقاعد المتاحة
            String sqlPlaces = "SELECT SUM(nombrePlacesDisponible) as total_places FROM voyage";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlPlaces)) {
                if (rs.next()) stats.put("total_places", rs.getInt("total_places"));
            }

            // الخطوط المستخدمة
            String sqlLignes = "SELECT COUNT(DISTINCT ligne_id) as total_lignes FROM voyage";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlLignes)) {
                if (rs.next()) stats.put("total_lignes", rs.getInt("total_lignes"));
            }

            // السائقين
            String sqlChauffeurs = "SELECT COUNT(DISTINCT conducteur_id) as total_chauffeurs FROM voyage";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlChauffeurs)) {
                if (rs.next()) stats.put("total_chauffeurs", rs.getInt("total_chauffeurs"));
            }

            // المركبات
            String sqlVehicules = "SELECT COUNT(DISTINCT vehicule_id) as total_vehicules FROM voyage";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlVehicules)) {
                if (rs.next()) stats.put("total_vehicules", rs.getInt("total_vehicules"));
            }

            // الرحلات اليوم
            String sqlToday = "SELECT COUNT(*) as today_voyages FROM voyage v " +
                    "JOIN horaire h ON v.horaire_id = h.id " +
                    "WHERE DATE(h.date_voyage) = CURDATE()";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlToday)) {
                if (rs.next()) stats.put("today_voyages", rs.getInt("today_voyages"));
            }

            // التذاكر المباعة اليوم
            String sqlTickets = "SELECT COUNT(*) as today_tickets FROM ticket " +
                    "WHERE DATE(date_creation) = CURDATE()";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlTickets)) {
                if (rs.next()) stats.put("today_tickets", rs.getInt("today_tickets"));
            }
        }

        return stats;
    }

    // ==== الرحلات حسب الخط ====
    public Map<String, Integer> getVoyagesParLigne() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();

        String sql = "SELECT l.nom, COUNT(v.id) as nombre_voyages " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "GROUP BY l.nom " +
                "ORDER BY nombre_voyages DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                stats.put(rs.getString("nom") != null ? rs.getString("nom") : "Sans ligne",
                        rs.getInt("nombre_voyages"));
            }
        }

        return stats;
    }
    // ==== الرحلات حسب الشهر ====
    public Map<String, Integer> getVoyagesParMois() throws SQLException {
        Map<String, Integer> stats = new TreeMap<>();

        String sql = "SELECT DATE_FORMAT(h.date_voyage, '%Y-%m') as mois, COUNT(v.id) as nombre " +
                "FROM voyage v " +
                "JOIN horaire h ON v.horaire_id = h.id " +
                "GROUP BY mois " +
                "ORDER BY mois";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                stats.put(rs.getString("mois"), rs.getInt("nombre"));
            }
        }

        return stats;
    }

    // ==== أفضل السائقين ====
    public List<Map<String, Object>> getTopChauffeurs(int limit) throws SQLException {
        List<Map<String, Object>> topChauffeurs = new ArrayList<>();

        String sql = "SELECT c.id, c.nom, c.prenom, COUNT(v.id) as nombre_voyages " +
                "FROM chauffeur c " +
                "LEFT JOIN voyage v ON c.id = v.conducteur_id " +
                "GROUP BY c.id, c.nom, c.prenom " +
                "ORDER BY nombre_voyages DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> chauffeur = new HashMap<>();
                chauffeur.put("id", rs.getInt("id"));
                chauffeur.put("nom", rs.getString("nom"));
                chauffeur.put("prenom", rs.getString("prenom"));
                chauffeur.put("nombre_voyages", rs.getInt("nombre_voyages"));
                topChauffeurs.add(chauffeur);
            }
        }

        return topChauffeurs;
    }

    // ==== الإيرادات حسب الشهر ====
    public List<Map<String, Object>> getRevenusParMois() throws SQLException {
        List<Map<String, Object>> revenus = new ArrayList<>();

        String sql = "SELECT DATE_FORMAT(h.date_voyage, '%Y-%m') as mois, " +
                "SUM(v.prix * (100 - v.nombrePlacesDisponible)) as revenu " +
                "FROM voyage v " +
                "JOIN horaire h ON v.horaire_id = h.id " +
                "GROUP BY mois " +
                "ORDER BY mois";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> revenuMois = new HashMap<>();
                revenuMois.put("mois", rs.getString("mois"));
                revenuMois.put("revenu", rs.getDouble("revenu"));
                revenus.add(revenuMois);
            }
        }

        return revenus;
    }

    // ==== معدل الإشغال ====
    public double getTauxOccupationMoyen() throws SQLException {
        String sql = "SELECT AVG((100 - nombrePlacesDisponible) / 100.0 * 100) as taux_occupation " +
                "FROM voyage";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("taux_occupation");
            }
        }

        return 0.0;
    }

    // ==== الرحلات القادمة ====
    public List<Map<String, Object>> getVoyagesProchains() throws SQLException {
        List<Map<String, Object>> voyages = new ArrayList<>();

        String sql = "SELECT v.id, l.nom as ligne, " +
                "CONCAT(c.nom, ' ', c.prenom) as chauffeur, " +
                "h.date_voyage, h.tempDepart, v.nombrePlacesDisponible, v.prix " +
                "FROM voyage v " +
                "JOIN ligne l ON v.ligne_id = l.id " +
                "JOIN chauffeur c ON v.conducteur_id = c.id " +
                "JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE h.date_voyage >= CURDATE() " +
                "ORDER BY h.date_voyage, h.tempDepart " +
                "LIMIT 10";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> voyage = new HashMap<>();
                voyage.put("id", rs.getInt("id"));
                voyage.put("ligne", rs.getString("ligne"));
                voyage.put("chauffeur", rs.getString("chauffeur"));
                voyage.put("date", rs.getDate("date_voyage").toLocalDate());
                voyage.put("depart", rs.getTime("tempDepart").toString());
                voyage.put("places", rs.getInt("nombrePlacesDisponible"));
                voyage.put("prix", rs.getDouble("prix"));
                voyages.add(voyage);
            }
        }

        return voyages;
    }

    // ==== الإيرادات اليومية - بدون استخدام Date ====
    public Map<LocalDate, Double> getRevenusJournaliers(LocalDate debut, LocalDate fin) throws SQLException {
        Map<LocalDate, Double> revenus = new LinkedHashMap<>();

        String sql = "SELECT DATE(t.date_creation) as jour, SUM(t.montant_total) as revenu " +
                "FROM ticket t " +
                "WHERE t.date_creation BETWEEN ? AND ? " +
                "GROUP BY jour " +
                "ORDER BY jour";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // ✅ استخدام java.sql.Date.valueOf مع تحديد المسار الكامل
            stmt.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(fin.atTime(23, 59, 59)));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                revenus.put(rs.getDate("jour").toLocalDate(), rs.getDouble("revenu"));
            }
        }

        return revenus;
    }

    // ==== إحصائيات التذاكر حسب طريقة الدفع ====
    public Map<String, Integer> getTicketsParMethodePaiement(LocalDate debut, LocalDate fin) throws SQLException {
        Map<String, Integer> stats = new HashMap<>();

        String sql = "SELECT methode_paiement, COUNT(*) as nombre " +
                "FROM ticket " +
                "WHERE DATE(date_creation) BETWEEN ? AND ? " +
                "GROUP BY methode_paiement";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(debut));
            stmt.setDate(2, java.sql.Date.valueOf(fin));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                stats.put(rs.getString("methode_paiement"), rs.getInt("nombre"));
            }
        }

        return stats;
    }

    // ==== إحصائيات الرحلات حسب الحالة ====
    public Map<String, Integer> getVoyagesParStatut() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();

        String sql = "SELECT " +
                "CASE " +
                "  WHEN nombrePlacesDisponible = 0 THEN 'Complet' " +
                "  WHEN nombrePlacesDisponible < 20 THEN 'Limité' " +
                "  ELSE 'Disponible' " +
                "END as statut, " +
                "COUNT(*) as nombre " +
                "FROM voyage " +
                "GROUP BY statut";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                stats.put(rs.getString("statut"), rs.getInt("nombre"));
            }
        }

        return stats;
    }

    // ==== إجمالي الإيرادات في فترة ====
    public double getTotalRevenus(LocalDate debut, LocalDate fin) throws SQLException {
        String sql = "SELECT SUM(montant_total) as total " +
                "FROM ticket " +
                "WHERE DATE(date_creation) BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, java.sql.Date.valueOf(debut));
            stmt.setDate(2, java.sql.Date.valueOf(fin));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }

        return 0.0;
    }
}