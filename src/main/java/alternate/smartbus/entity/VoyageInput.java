package alternate.smartbus.entity;

public class VoyageInput {
    private int id;
    private int nombrePlacesDisponible;
    private double prix;
    private int ligneId;
    private String chauffeurNom;
    private String chauffeurPrenom;
    private int vehiculeId;
    private int horaireId;

    // Constructeur sans ID
    public VoyageInput(int nombrePlacesDisponible, double prix, int ligneId,
                       String chauffeurNom, String chauffeurPrenom,
                       int vehiculeId, int horaireId) {
        this.id = 0;
        this.nombrePlacesDisponible = nombrePlacesDisponible;
        this.prix = prix;
        this.ligneId = ligneId;
        this.chauffeurNom = chauffeurNom;
        this.chauffeurPrenom = chauffeurPrenom;
        this.vehiculeId = vehiculeId;
        this.horaireId = horaireId;
    }

    // Constructeur avec ID
    public VoyageInput(int id, int nombrePlacesDisponible, double prix, int ligneId,
                       String chauffeurNom, String chauffeurPrenom,
                       int vehiculeId, int horaireId) {
        this.id = id;
        this.nombrePlacesDisponible = nombrePlacesDisponible;
        this.prix = prix;
        this.ligneId = ligneId;
        this.chauffeurNom = chauffeurNom;
        this.chauffeurPrenom = chauffeurPrenom;
        this.vehiculeId = vehiculeId;
        this.horaireId = horaireId;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNombrePlacesDisponible() { return nombrePlacesDisponible; }
    public void setNombrePlacesDisponible(int nombrePlacesDisponible) {
        this.nombrePlacesDisponible = nombrePlacesDisponible;
    }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getLigneId() { return ligneId; }
    public void setLigneId(int ligneId) { this.ligneId = ligneId; }

    public String getChauffeurNom() { return chauffeurNom; }
    public void setChauffeurNom(String chauffeurNom) { this.chauffeurNom = chauffeurNom; }

    public String getChauffeurPrenom() { return chauffeurPrenom; }
    public void setChauffeurPrenom(String chauffeurPrenom) { this.chauffeurPrenom = chauffeurPrenom; }

    public int getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(int vehiculeId) { this.vehiculeId = vehiculeId; }

    public int getHoraireId() { return horaireId; }
    public void setHoraireId(int horaireId) { this.horaireId = horaireId; }

    @Override
    public String toString() {
        return "Voyage [ID=" + id + ", Places=" + nombrePlacesDisponible +
                ", Prix=" + prix + " DT]";
    }
}