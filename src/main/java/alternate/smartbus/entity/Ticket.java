package alternate.smartbus.entity;

import java.time.LocalDateTime;

public class Ticket {
    private String numero;
    private int voyageId;
    private int nombreBillets;
    private double montantTotal;
    private String methodePaiement;
    private LocalDateTime dateCreation;
    private String statut;
    private String passagerNom;
    private String passagerEmail;

    // Constructeur
    public Ticket(String numero, int voyageId, int nombreBillets, double montantTotal,
                  String methodePaiement, LocalDateTime dateCreation, String statut,
                  String passagerNom, String passagerEmail) {
        this.numero = numero;
        this.voyageId = voyageId;
        this.nombreBillets = nombreBillets;
        this.montantTotal = montantTotal;
        this.methodePaiement = methodePaiement;
        this.dateCreation = dateCreation;
        this.statut = statut;
        this.passagerNom = passagerNom;
        this.passagerEmail = passagerEmail;
    }

    // Getters & Setters
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public int getVoyageId() { return voyageId; }
    public void setVoyageId(int voyageId) { this.voyageId = voyageId; }

    public int getNombreBillets() { return nombreBillets; }
    public void setNombreBillets(int nombreBillets) { this.nombreBillets = nombreBillets; }

    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public String getMethodePaiement() { return methodePaiement; }
    public void setMethodePaiement(String methodePaiement) { this.methodePaiement = methodePaiement; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getPassagerNom() { return passagerNom; }
    public void setPassagerNom(String passagerNom) { this.passagerNom = passagerNom; }

    public String getPassagerEmail() { return passagerEmail; }
    public void setPassagerEmail(String passagerEmail) { this.passagerEmail = passagerEmail; }

    @Override
    public String toString() {
        return "Ticket " + numero + " - " + montantTotal + " DT (" + statut + ")";
    }
}