package alternate.smartbus.controller;

import alternate.smartbus.service.StatistiqueService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;  // ✅ هذا يكفي

public class StatistiqueController {
    private StatistiqueService service = new StatistiqueService();

    public Map<String, Integer> getStatistiquesGenerales() {
        try {
            return service.getStatistiquesGenerales();
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public Map<String, Integer> getVoyagesParLigne() {
        try {
            return service.getVoyagesParLigne();
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public Map<String, Integer> getVoyagesParMois() {
        try {
            return service.getVoyagesParMois();
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public List<Map<String, Object>> getTopChauffeurs(int limit) {
        try {
            return service.getTopChauffeurs(limit);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Map<String, Object>> getRevenusParMois() {
        try {
            return service.getRevenusParMois();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public double getTauxOccupationMoyen() {
        try {
            return service.getTauxOccupationMoyen();
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public List<Map<String, Object>> getVoyagesProchains() {
        try {
            return service.getVoyagesProchains();
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Map<LocalDate, Double> getRevenusJournaliers(LocalDate debut, LocalDate fin) {
        try {
            return service.getRevenusJournaliers(debut, fin);
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public Map<String, Integer> getTicketsParMethodePaiement(LocalDate debut, LocalDate fin) {
        try {
            return service.getTicketsParMethodePaiement(debut, fin);
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public Map<String, Integer> getVoyagesParStatut() {
        try {
            return service.getVoyagesParStatut();
        } catch (SQLException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public double getTotalRevenus(LocalDate debut, LocalDate fin) {
        try {
            return service.getTotalRevenus(debut, fin);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }
}