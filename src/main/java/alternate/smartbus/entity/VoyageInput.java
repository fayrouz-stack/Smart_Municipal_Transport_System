package alternate.smartbus.entity;

public class VoyageInput {
    private int id;
    private int nombrePlacesDisponible;
    private double prix;
    private int ligneId;
    private int conducteurId;
    private int vehiculeId;
    private int horaireId;

    // Constructor without ID
    public VoyageInput(int nombrePlacesDisponible, double prix, int ligneId,
                       int conducteurId, int vehiculeId, int horaireId) {
        this.id = 0;
        this.nombrePlacesDisponible = nombrePlacesDisponible;
        this.prix = prix;
        this.ligneId = ligneId;
        this.conducteurId = conducteurId;
        this.vehiculeId = vehiculeId;
        this.horaireId = horaireId;
    }

    // Constructor with ID
    public VoyageInput(int id, int nombrePlacesDisponible, double prix, int ligneId,
                       int conducteurId, int vehiculeId, int horaireId) {
        this.id = id;
        this.nombrePlacesDisponible = nombrePlacesDisponible;
        this.prix = prix;
        this.ligneId = ligneId;
        this.conducteurId = conducteurId;
        this.vehiculeId = vehiculeId;
        this.horaireId = horaireId;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNombrePlacesDisponible() { return nombrePlacesDisponible; }
    public void setNombrePlacesDisponible(int nombrePlacesDisponible) { this.nombrePlacesDisponible = nombrePlacesDisponible; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getLigneId() { return ligneId; }
    public void setLigneId(int ligneId) { this.ligneId = ligneId; }

    public int getConducteurId() { return conducteurId; }
    public void setConducteurId(int conducteurId) { this.conducteurId = conducteurId; }

    public int getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(int vehiculeId) { this.vehiculeId = vehiculeId; }

    public int getHoraireId() { return horaireId; }
    public void setHoraireId(int horaireId) { this.horaireId = horaireId; }
}