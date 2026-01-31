package alternate.smartbus.ui;

import alternate.smartbus.controller.VoyageController;
import alternate.smartbus.entity.VoyageInput;
import alternate.smartbus.entity.VoyageDetails;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class VoyageViewController {

    @FXML private TextField placesField;
    @FXML private TextField prixField;
    @FXML private ComboBox<Integer> ligneIdCombo;
    @FXML private ComboBox<Integer> conducteurIdCombo;
    @FXML private ComboBox<Integer> vehiculeIdCombo;
    @FXML private ComboBox<Integer> horaireIdCombo;

    @FXML private Button ajouterButton;
    @FXML private Button modifierButton;
    @FXML private Button supprimerButton;

    @FXML private TableView<VoyageDetails> voyageTable;

    @FXML private TableColumn<VoyageDetails, Integer> voyageIdCol;
    @FXML private TableColumn<VoyageDetails, Integer> placesCol;
    @FXML private TableColumn<VoyageDetails, Double> prixCol;
    @FXML private TableColumn<VoyageDetails, String> ligneCol;
    @FXML private TableColumn<VoyageDetails, String> chauffeurCol;
    @FXML private TableColumn<VoyageDetails, String> vehiculeCol;
    @FXML private TableColumn<VoyageDetails, LocalDate> dateCol;
    @FXML private TableColumn<VoyageDetails, String> departCol;
    @FXML private TableColumn<VoyageDetails, String> arriveCol;
    @FXML private TableColumn<VoyageDetails, Integer> retardCol;

    @FXML private ToggleButton themeToggle;
    @FXML private BorderPane root;

    private VoyageController controller = new VoyageController();
    private ObservableList<VoyageDetails> dataDetails = FXCollections.observableArrayList();
    private ObservableList<Integer> ligneIds = FXCollections.observableArrayList();
    private ObservableList<Integer> chauffeurIds = FXCollections.observableArrayList();
    private ObservableList<Integer> vehiculeIds = FXCollections.observableArrayList();
    private ObservableList<Integer> horaireIds = FXCollections.observableArrayList();
    private VoyageInput selectedVoyage = null;

    @FXML
    public void initialize() {
        // Toggle theme
        themeToggle.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                root.getStylesheets().clear();
                root.getStylesheets().add(getClass().getResource("css/light-theme.css").toExternalForm());
                themeToggle.setText("🌙 Dark");
            } else {
                root.getStylesheets().clear();
                root.getStylesheets().add(getClass().getResource("css/styles.css").toExternalForm());
                themeToggle.setText("☀️ Light");
            }
        });

        initComboBoxes();
        initTableColumns();
        loadData();

        ajouterButton.setOnAction(e -> ajouterVoyage());
        modifierButton.setOnAction(e -> modifierVoyage());
        supprimerButton.setOnAction(e -> supprimerVoyage());

        voyageTable.setOnMouseClicked(this::handleRowSelect);
    }

    private void initComboBoxes() {
        ligneIds.setAll(controller.getAllLigneIds());
        chauffeurIds.setAll(controller.getAllChauffeurIds());
        vehiculeIds.setAll(controller.getAllVehiculeIds());
        horaireIds.setAll(controller.getAllHoraireIds());

        ligneIdCombo.setItems(ligneIds);
        conducteurIdCombo.setItems(chauffeurIds);
        vehiculeIdCombo.setItems(vehiculeIds);
        horaireIdCombo.setItems(horaireIds);
    }

    private void initTableColumns() {
        voyageIdCol.setCellValueFactory(cellData -> cellData.getValue().voyageIdProperty().asObject());
        placesCol.setCellValueFactory(cellData -> cellData.getValue().nombrePlacesDisponibleProperty().asObject());
        prixCol.setCellValueFactory(cellData -> cellData.getValue().prixProperty().asObject());

        ligneCol.setCellValueFactory(cellData -> cellData.getValue().ligneNomProperty());
        chauffeurCol.setCellValueFactory(cellData -> cellData.getValue().chauffeurNomCompletProperty());
        vehiculeCol.setCellValueFactory(cellData -> {
            VoyageDetails v = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    v.getVehiculeMarque() + " " + v.getVehiculeModele() + " (" + v.getVehiculeMatricule() + ")"
            );
        });

        dateCol.setCellValueFactory(cellData -> cellData.getValue().dateVoyageProperty());

        departCol.setCellValueFactory(cellData -> {
            LocalDateTime tempDepart = cellData.getValue().getTempDepart();
            if (tempDepart != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        String.format("%02d:%02d", tempDepart.getHour(), tempDepart.getMinute())
                );
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });

        arriveCol.setCellValueFactory(cellData -> {
            LocalDateTime tempArrive = cellData.getValue().getTempArrive();
            if (tempArrive != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        String.format("%02d:%02d", tempArrive.getHour(), tempArrive.getMinute())
                );
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });

        retardCol.setCellValueFactory(cellData -> cellData.getValue().retardEstimeProperty().asObject());
    }

    private void loadData() {
        dataDetails.setAll(controller.getAllVoyagesDetails());
        voyageTable.setItems(dataDetails);
    }

    @FXML
    private void ajouterVoyage() {
        try {
            VoyageInput v = getVoyageFromForm();
            controller.creerVoyage(v);
            loadData();
            clearForm();
        } catch (Exception ex) {
            showError("Erreur lors de l'ajout: " + ex.getMessage());
        }
    }

    @FXML
    private void modifierVoyage() {
        if (selectedVoyage == null) {
            showError("Veuillez sélectionner un voyage à modifier.");
            return;
        }
        try {
            VoyageInput v = getVoyageFromForm();
            v.setId(selectedVoyage.getId());
            controller.modifierVoyage(v);
            loadData();
            clearForm();
            selectedVoyage = null;
        } catch (Exception ex) {
            showError("Erreur lors de la modification: " + ex.getMessage());
        }
    }

    @FXML
    private void supprimerVoyage() {
        if (selectedVoyage == null) {
            showError("Veuillez sélectionner un voyage à supprimer.");
            return;
        }
        try {
            controller.supprimerVoyage(selectedVoyage.getId());
            loadData();
            clearForm();
            selectedVoyage = null;
        } catch (Exception ex) {
            showError("Erreur lors de la suppression: " + ex.getMessage());
        }
    }

    private void handleRowSelect(MouseEvent event) {
        VoyageDetails details = voyageTable.getSelectionModel().getSelectedItem();
        if (details != null) {
            for (VoyageInput input : controller.getAllVoyagesInput()) {
                if (input.getId() == details.getVoyageId()) {
                    selectedVoyage = input;
                    break;
                }
            }

            if (selectedVoyage != null) {
                placesField.setText(String.valueOf(selectedVoyage.getNombrePlacesDisponible()));
                prixField.setText(String.valueOf(selectedVoyage.getPrix()));
                ligneIdCombo.setValue(selectedVoyage.getLigneId());
                conducteurIdCombo.setValue(selectedVoyage.getConducteurId());
                vehiculeIdCombo.setValue(selectedVoyage.getVehiculeId());
                horaireIdCombo.setValue(selectedVoyage.getHoraireId());
            }
        }
    }

    private VoyageInput getVoyageFromForm() {
        int places = Integer.parseInt(placesField.getText());
        double prix = Double.parseDouble(prixField.getText());
        int ligneId = ligneIdCombo.getValue();
        int conducteurId = conducteurIdCombo.getValue();
        int vehiculeId = vehiculeIdCombo.getValue();
        int horaireId = horaireIdCombo.getValue();

        return new VoyageInput(places, prix, ligneId, conducteurId, vehiculeId, horaireId);
    }

    private void clearForm() {
        placesField.clear();
        prixField.clear();
        ligneIdCombo.setValue(null);
        conducteurIdCombo.setValue(null);
        vehiculeIdCombo.setValue(null);
        horaireIdCombo.setValue(null);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
}