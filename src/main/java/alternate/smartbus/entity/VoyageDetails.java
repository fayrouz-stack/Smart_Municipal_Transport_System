package alternate.smartbus.entity;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class VoyageDetails {
    private IntegerProperty voyageId;
    private IntegerProperty nombrePlacesDisponible;
    private DoubleProperty prix;
    private StringProperty ligneNom;
    private StringProperty chauffeurNomComplet;
    private StringProperty chauffeurMatricule;
    private StringProperty vehiculeMarque;
    private StringProperty vehiculeModele;
    private StringProperty vehiculeMatricule;
    private ObjectProperty<LocalDate> dateVoyage;
    private ObjectProperty<LocalDateTime> tempDepart;
    private ObjectProperty<LocalDateTime> tempArrive;
    private IntegerProperty retardEstime;

    // Constructeur
    public VoyageDetails(int voyageId, int nombrePlacesDisponible, double prix,
                         String ligneNom,
                         String chauffeurNom, String chauffeurPrenom,
                         String chauffeurMatricule,
                         String vehiculeMarque, String vehiculeModele,
                         String vehiculeMatricule,
                         LocalDate dateVoyage, LocalDateTime tempDepart,
                         LocalDateTime tempArrive, int retardEstime) {

        this.voyageId = new SimpleIntegerProperty(voyageId);
        this.nombrePlacesDisponible = new SimpleIntegerProperty(nombrePlacesDisponible);
        this.prix = new SimpleDoubleProperty(prix);
        this.ligneNom = new SimpleStringProperty(ligneNom);
        this.chauffeurNomComplet = new SimpleStringProperty(chauffeurNom + " " + chauffeurPrenom);
        this.chauffeurMatricule = new SimpleStringProperty(chauffeurMatricule);
        this.vehiculeMarque = new SimpleStringProperty(vehiculeMarque);
        this.vehiculeModele = new SimpleStringProperty(vehiculeModele);
        this.vehiculeMatricule = new SimpleStringProperty(vehiculeMatricule);
        this.dateVoyage = new SimpleObjectProperty<>(dateVoyage);
        this.tempDepart = new SimpleObjectProperty<>(tempDepart);
        this.tempArrive = new SimpleObjectProperty<>(tempArrive);
        this.retardEstime = new SimpleIntegerProperty(retardEstime);
    }

    // Property getters (مهمة لـ TableView)
    public IntegerProperty voyageIdProperty() { return voyageId; }
    public IntegerProperty nombrePlacesDisponibleProperty() { return nombrePlacesDisponible; }
    public DoubleProperty prixProperty() { return prix; }
    public StringProperty ligneNomProperty() { return ligneNom; }
    public StringProperty chauffeurNomCompletProperty() { return chauffeurNomComplet; }
    public StringProperty chauffeurMatriculeProperty() { return chauffeurMatricule; }
    public StringProperty vehiculeMarqueProperty() { return vehiculeMarque; }
    public StringProperty vehiculeModeleProperty() { return vehiculeModele; }
    public StringProperty vehiculeMatriculeProperty() { return vehiculeMatricule; }
    public ObjectProperty<LocalDate> dateVoyageProperty() { return dateVoyage; }
    public ObjectProperty<LocalDateTime> tempDepartProperty() { return tempDepart; }
    public ObjectProperty<LocalDateTime> tempArriveProperty() { return tempArrive; }
    public IntegerProperty retardEstimeProperty() { return retardEstime; }

    // Regular getters
    public int getVoyageId() { return voyageId.get(); }
    public int getNombrePlacesDisponible() { return nombrePlacesDisponible.get(); }
    public double getPrix() { return prix.get(); }
    public String getLigneNom() { return ligneNom.get(); }
    public String getChauffeurNomComplet() { return chauffeurNomComplet.get(); }
    public String getChauffeurMatricule() { return chauffeurMatricule.get(); }
    public String getVehiculeMarque() { return vehiculeMarque.get(); }
    public String getVehiculeModele() { return vehiculeModele.get(); }
    public String getVehiculeMatricule() { return vehiculeMatricule.get(); }
    public LocalDate getDateVoyage() { return dateVoyage.get(); }
    public LocalDateTime getTempDepart() { return tempDepart.get(); }
    public LocalDateTime getTempArrive() { return tempArrive.get(); }
    public int getRetardEstime() { return retardEstime.get(); }

    @Override
    public String toString() {
        return ligneNom.get() + " - " + dateVoyage.get() + " (" + prix.get() + " DT)";
    }
}