package alternate.smartbus.entity;

import java.time.LocalDate;

public class Statistique {
    private String label;
    private int valeur;
    private LocalDate periode;
    private String type;

    // Constructeur
    public Statistique(String label, int valeur, LocalDate periode, String type) {
        this.label = label;
        this.valeur = valeur;
        this.periode = periode;
        this.type = type;
    }

    // Getters & Setters
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public int getValeur() { return valeur; }
    public void setValeur(int valeur) { this.valeur = valeur; }

    public LocalDate getPeriode() { return periode; }
    public void setPeriode(LocalDate periode) { this.periode = periode; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return label + ": " + valeur + " (" + type + ")";
    }
}