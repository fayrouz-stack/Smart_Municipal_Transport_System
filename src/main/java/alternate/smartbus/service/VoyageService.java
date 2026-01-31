package alternate.smartbus.service;

import alternate.smartbus.datasource.DatabaseConnection;
import alternate.smartbus.entity.VoyageInput;
import alternate.smartbus.entity.VoyageDetails;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
public class VoyageService {

    // ==== 1. العمليات الأساسية على VoyageInput ====

    public void ajouterVoyage(VoyageInput v) throws SQLException {
        String sql = "INSERT INTO voyage (nombrePlacesDisponible, prix, ligne_id, conducteur_id, vehicule_id, horaire_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, v.getNombrePlacesDisponible());
            stmt.setDouble(2, v.getPrix());
            stmt.setInt(3, v.getLigneId());
            stmt.setInt(4, v.getConducteurId());
            stmt.setInt(5, v.getVehiculeId());
            stmt.setInt(6, v.getHoraireId());
            stmt.executeUpdate();
        }
    }

    public List<VoyageInput> getAllVoyagesInput() throws SQLException {
        List<VoyageInput> voyages = new ArrayList<>();
        String sql = "SELECT * FROM voyage";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int nombrePlaces = rs.getInt("nombrePlacesDisponible");
                double prix = rs.getDouble("prix");
                int ligneId = rs.getInt("ligne_id");
                int conducteurId = rs.getInt("conducteur_id");
                int vehiculeId = rs.getInt("vehicule_id");
                int horaireId = rs.getInt("horaire_id");

                voyages.add(new VoyageInput(id, nombrePlaces, prix, ligneId, conducteurId, vehiculeId, horaireId));
            }
        }
        return voyages;
    }

    public void modifierVoyage(VoyageInput v) throws SQLException {
        String sql = "UPDATE voyage SET nombrePlacesDisponible=?, prix=?, ligne_id=?, conducteur_id=?, vehicule_id=?, horaire_id=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, v.getNombrePlacesDisponible());
            stmt.setDouble(2, v.getPrix());
            stmt.setInt(3, v.getLigneId());
            stmt.setInt(4, v.getConducteurId());
            stmt.setInt(5, v.getVehiculeId());
            stmt.setInt(6, v.getHoraireId());
            stmt.setInt(7, v.getId());
            stmt.executeUpdate();
        }
    }

    public void supprimerVoyage(int id) throws SQLException {
        String sql = "DELETE FROM voyage WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // ==== 2. الحصول على تفاصيل كاملة (JOIN) ====

    public List<VoyageDetails> getAllVoyagesDetails() throws SQLException {
        List<VoyageDetails> voyages = new ArrayList<>();

        String sql = "SELECT v.*, " +
                "l.nom as ligne_nom, " +
                "c.nom as chauffeur_nom, c.prenom as chauffeur_prenom, c.matricule as chauffeur_matricule, " +
                "ve.marque as vehicule_marque, ve.modele as vehicule_modele, ve.matriculeFourni as vehicule_matricule, " +
                "h.date_voyage, h.tempDepart, h.tempArrive, h.retardEstime " +
                "FROM voyage v " +
                "LEFT JOIN ligne l ON v.ligne_id = l.id " +
                "LEFT JOIN chauffeur c ON v.conducteur_id = c.id " +
                "LEFT JOIN vehicule ve ON v.vehicule_id = ve.id " +
                "LEFT JOIN horaire h ON v.horaire_id = h.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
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

                LocalDate dateVoyage = rs.getDate("date_voyage") != null ? rs.getDate("date_voyage").toLocalDate() : null;
                LocalDateTime tempDepart = rs.getTimestamp("tempDepart") != null ? rs.getTimestamp("tempDepart").toLocalDateTime() : null;
                LocalDateTime tempArrive = rs.getTimestamp("tempArrive") != null ? rs.getTimestamp("tempArrive").toLocalDateTime() : null;
                int retardEstime = rs.getInt("retardEstime");

                voyages.add(new VoyageDetails(
                        voyageId, nombrePlaces, prix,
                        ligneNom != null ? ligneNom : "N/A",
                        chauffeurNom != null ? chauffeurNom : "N/A",
                        chauffeurPrenom != null ? chauffeurPrenom : "",
                        chauffeurMatricule != null ? chauffeurMatricule : "N/A",
                        vehiculeMarque != null ? vehiculeMarque : "N/A",
                        vehiculeModele != null ? vehiculeModele : "N/A",
                        vehiculeMatricule != null ? vehiculeMatricule : "N/A",
                        dateVoyage, tempDepart, tempArrive, retardEstime
                ));
            }
        }
        return voyages;
    }

    // ==== 3. الحصول على قائمة IDs ====

    public List<Integer> getAllLigneIds() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM ligne ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }

    public List<Integer> getAllChauffeurIds() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM chauffeur ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }

    public List<Integer> getAllVehiculeIds() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM vehicule ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }

    public List<Integer> getAllHoraireIds() throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM horaire ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }
}