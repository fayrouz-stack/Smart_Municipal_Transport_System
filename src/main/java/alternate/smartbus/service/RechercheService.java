package alternate.smartbus.service;

import alternate.smartbus.datasource.DatabaseConnection;
import alternate.smartbus.entity.VoyageDetails;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RechercheService {

    // ==== البحث العام ====
    public List<VoyageDetails> rechercherVoyages(String critere, String valeur) throws SQLException {
        List<VoyageDetails> resultats = new ArrayList<>();

        String sql = buildSearchQuery(critere);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (!critere.equals("tous")) {
                stmt.setString(1, "%" + valeur + "%");
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                resultats.add(extractVoyageDetails(rs));
            }
        }

        return resultats;
    }

    private String buildSearchQuery(String critere) {
        String baseQuery = "SELECT v.*, l.nom as ligne_nom, " +
                "c.nom as chauffeur_nom, c.prenom as chauffeur_prenom, " +
                "c.matricule as chauffeur_matricule, " +
                "ve.marque as vehicule_marque, ve.modele as vehicule_modele, " +
                "ve.matriculeFourni as vehicule_matricule, " +
                "h.date_voyage, h.tempDepart, h.tempArrive, h.retardEstime " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                "LEFT JOIN vehicule ve ON v.vehicule_id = ve.id " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id ";

        return switch (critere.toLowerCase()) {
            case "ligne" -> baseQuery + "WHERE l.nom LIKE ?";
            case "chauffeur" -> baseQuery + "WHERE CONCAT(c.nom, ' ', c.prenom) LIKE ?";
            case "vehicule" -> baseQuery + "WHERE CONCAT(ve.marque, ' ', ve.modele) LIKE ?";
            case "date" -> baseQuery + "WHERE DATE(h.date_voyage) = ?";
            case "prix" -> baseQuery + "WHERE v.prix <= ?";
            case "places" -> baseQuery + "WHERE v.nombrePlacesDisponible >= ?";
            default -> baseQuery + "ORDER BY h.date_voyage DESC";
        };
    }

    // ==== البحث المتقدم ====
    public List<VoyageDetails> rechercheAvancee(Map<String, Object> criteres) throws SQLException {
        List<VoyageDetails> resultats = new ArrayList<>();

        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT v.*, l.nom as ligne_nom, " +
                        "c.nom as chauffeur_nom, c.prenom as chauffeur_prenom, c.matricule as chauffeur_matricule, " +
                        "ve.marque as vehicule_marque, ve.modele as vehicule_modele, ve.matriculeFourni as vehicule_matricule, " +
                        "h.date_voyage, h.tempDepart, h.tempArrive, h.retardEstime " +
                        "FROM voyage v " +
                        "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                        "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                        "LEFT JOIN vehicule ve ON v.vehicule_id = ve.id " +
                        "LEFT JOIN horaire h ON v.horaire_id = h.id " +
                        "WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (criteres.containsKey("dateDebut") && criteres.containsKey("dateFin")) {
            sqlBuilder.append(" AND h.date_voyage BETWEEN ? AND ?");
            params.add(criteres.get("dateDebut"));
            params.add(criteres.get("dateFin"));
        }

        if (criteres.containsKey("ligne_id")) {
            sqlBuilder.append(" AND v.ligne_id = ?");
            params.add(criteres.get("ligne_id"));
        }

        if (criteres.containsKey("min_places")) {
            sqlBuilder.append(" AND v.nombrePlacesDisponible >= ?");
            params.add(criteres.get("min_places"));
        }

        if (criteres.containsKey("max_prix")) {
            sqlBuilder.append(" AND v.prix <= ?");
            params.add(criteres.get("max_prix"));
        }

        if (criteres.containsKey("chauffeur_id")) {
            sqlBuilder.append(" AND v.conducteur_id = ?");
            params.add(criteres.get("chauffeur_id"));
        }

        sqlBuilder.append(" ORDER BY h.date_voyage, h.tempDepart");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                resultats.add(extractVoyageDetails(rs));
            }
        }

        return resultats;
    }

    // ==== البحث بالتاريخ ====
    public List<VoyageDetails> rechercherParDate(LocalDate date) throws SQLException {
        List<VoyageDetails> resultats = new ArrayList<>();

        String sql = "SELECT v.*, l.nom as ligne_nom, " +
                "c.nom as chauffeur_nom, c.prenom as chauffeur_prenom, " +
                "c.matricule as chauffeur_matricule, " +
                "ve.marque as vehicule_marque, ve.modele as vehicule_modele, " +
                "ve.matriculeFourni as vehicule_matricule, " +
                "h.date_voyage, h.tempDepart, h.tempArrive, h.retardEstime " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                "LEFT JOIN vehicule ve ON v.vehicule_id = ve.id " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE DATE(h.date_voyage) = ? " +
                "ORDER BY h.tempDepart";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                resultats.add(extractVoyageDetails(rs));
            }
        }

        return resultats;
    }

    // ==== البحث بموعد محدد ====
    public List<VoyageDetails> rechercherParDateEtHeure(LocalDate date, String heure) throws SQLException {
        List<VoyageDetails> resultats = new ArrayList<>();

        String sql = "SELECT v.*, l.nom as ligne_nom, " +
                "c.nom as chauffeur_nom, c.prenom as chauffeur_prenom, " +
                "c.matricule as chauffeur_matricule, " +
                "ve.marque as vehicule_marque, ve.modele as vehicule_modele, " +
                "ve.matriculeFourni as vehicule_matricule, " +
                "h.date_voyage, h.tempDepart, h.tempArrive, h.retardEstime " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                "LEFT JOIN vehicule ve ON v.vehicule_id = ve.id " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE DATE(h.date_voyage) = ? " +
                "AND TIME(h.tempDepart) >= ? " +
                "ORDER BY h.tempDepart";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(date));
            stmt.setTime(2, Time.valueOf(heure + ":00"));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                resultats.add(extractVoyageDetails(rs));
            }
        }

        return resultats;
    }

    // ==== البحث بالخط والوقت ====
    public List<VoyageDetails> rechercherParLigneEtDate(int ligneId, LocalDate date) throws SQLException {
        List<VoyageDetails> resultats = new ArrayList<>();

        String sql = "SELECT v.*, l.nom as ligne_nom, " +
                "c.nom as chauffeur_nom, c.prenom as chauffeur_prenom, " +
                "c.matricule as chauffeur_matricule, " +
                "ve.marque as vehicule_marque, ve.modele as vehicule_modele, " +
                "ve.matriculeFourni as vehicule_matricule, " +
                "h.date_voyage, h.tempDepart, h.tempArrive, h.retardEstime " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                "LEFT JOIN vehicule ve ON v.vehicule_id = ve.id " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id " +
                "WHERE v.ligne_id = ? AND DATE(h.date_voyage) = ? " +
                "ORDER BY h.tempDepart";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ligneId);
            stmt.setDate(2, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                resultats.add(extractVoyageDetails(rs));
            }
        }

        return resultats;
    }

    // ==== الدالة المساعدة لاستخراج التفاصيل ====
    private VoyageDetails extractVoyageDetails(ResultSet rs) throws SQLException {
        int voyageId = rs.getInt("id");
        int nombrePlaces = rs.getInt("nombrePlacesDisponible");
        double prix = rs.getDouble("prix");

        String ligneNom = rs.getString("ligne_nom");
        String chauffeurNom = rs.getString("chauffeur_nom");
        String chauffeurPrenom = rs.getString("chauffeur_prenom");
        String chauffeurMatricule = rs.getString("chauffeur_matricule");

        String vehiculeMarque = rs.getString("vehicule_marque");
        String vehiculeModele = rs.getString("vehicule_modele");
        String vehiculeMatricule = rs.getString("vehicule_matricule");

        LocalDate dateVoyage = rs.getDate("date_voyage") != null ?
                rs.getDate("date_voyage").toLocalDate() : null;
        LocalDateTime tempDepart = rs.getTimestamp("tempDepart") != null ?
                rs.getTimestamp("tempDepart").toLocalDateTime() : null;
        LocalDateTime tempArrive = rs.getTimestamp("tempArrive") != null ?
                rs.getTimestamp("tempArrive").toLocalDateTime() : null;
        int retardEstime = rs.getInt("retardEstime");

        return new VoyageDetails(
                voyageId, nombrePlaces, prix,
                ligneNom != null ? ligneNom : "N/A",
                chauffeurNom != null ? chauffeurNom : "N/A",
                chauffeurPrenom != null ? chauffeurPrenom : "",
                chauffeurMatricule != null ? chauffeurMatricule : "N/A",
                vehiculeMarque != null ? vehiculeMarque : "N/A",
                vehiculeModele != null ? vehiculeModele : "N/A",
                vehiculeMatricule != null ? vehiculeMatricule : "N/A",
                dateVoyage, tempDepart, tempArrive, retardEstime
        );
    }
}