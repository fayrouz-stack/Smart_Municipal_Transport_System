package alternate.smartbus.controller;

import alternate.smartbus.entity.VoyageInput;
import alternate.smartbus.entity.VoyageDetails;
import alternate.smartbus.service.VoyageService;

import java.sql.SQLException;
import java.util.List;

public class VoyageController {

    private VoyageService service = new VoyageService();

    // ==== عمليات على VoyageInput ====

    public List<VoyageInput> getAllVoyagesInput() {
        try {
            return service.getAllVoyagesInput();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public void creerVoyage(VoyageInput v) {
        try {
            service.ajouterVoyage(v);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void modifierVoyage(VoyageInput v) {
        try {
            service.modifierVoyage(v);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void supprimerVoyage(int id) {
        try {
            service.supprimerVoyage(id);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==== عمليات على VoyageDetails ====

    public List<VoyageDetails> getAllVoyagesDetails() {
        try {
            return service.getAllVoyagesDetails();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // ==== الحصول على قائمة IDs ====

    public List<Integer> getAllLigneIds() {
        try {
            return service.getAllLigneIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Integer> getAllChauffeurIds() {
        try {
            return service.getAllChauffeurIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Integer> getAllVehiculeIds() {
        try {
            return service.getAllVehiculeIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<Integer> getAllHoraireIds() {
        try {
            return service.getAllHoraireIds();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }
}