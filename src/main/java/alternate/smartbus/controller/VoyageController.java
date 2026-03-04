package alternate.smartbus.controller;

import alternate.smartbus.entity.VoyageInput;
import alternate.smartbus.entity.VoyageDetails;
import alternate.smartbus.service.VoyageService;
import alternate.smartbus.service.RechercheService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class VoyageController {

    private VoyageService voyageService = new VoyageService();
    private RechercheService rechercheService = new RechercheService();

    // ==== عمليات CRUD ====
    public List<VoyageInput> getAllVoyagesInput() {
        try {
            return voyageService.getAllVoyagesInput();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void creerVoyage(VoyageInput v) {
        try {
            voyageService.ajouterVoyage(v);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void modifierVoyage(VoyageInput v) {
        try {
            voyageService.modifierVoyage(v);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void supprimerVoyage(int id) {
        try {
            voyageService.supprimerVoyage(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==== عمليات على VoyageDetails ====
    public List<VoyageDetails> getAllVoyagesDetails() {
        try {
            return voyageService.getAllVoyagesDetails();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // ==== الحصول على قائمة IDs ====
    public List<Integer> getAllLigneIds() {
        try {
            return voyageService.getAllLigneIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<String> getAllChauffeurNoms() {
        try {
            return voyageService.getAllChauffeurNoms();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Integer> getAllVehiculeIds() {
        try {
            return voyageService.getAllVehiculeIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Integer> getAllHoraireIds() {
        try {
            return voyageService.getAllHoraireIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // ==== البحث والترتيب ====
    public List<VoyageDetails> rechercherVoyages(String critere, String valeur) {
        try {
            return rechercheService.rechercherVoyages(critere, valeur);
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<VoyageDetails> rechercherParDate(LocalDate date) {
        try {
            return rechercheService.rechercherParDate(date);
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<VoyageDetails> trierVoyages(String critere, boolean ascendant) {
        try {
            return voyageService.trierVoyages(critere, ascendant);
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }
}