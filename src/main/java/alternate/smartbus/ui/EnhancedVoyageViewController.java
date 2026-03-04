package alternate.smartbus.ui;

import alternate.smartbus.controller.VoyageController;
import alternate.smartbus.controller.StatistiqueController;
import alternate.smartbus.service.PaymentService;
import alternate.smartbus.service.ReportService;
import alternate.smartbus.utils.ValidationUtils;
import alternate.smartbus.entity.VoyageInput;
import alternate.smartbus.entity.VoyageDetails;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelWriter;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import alternate.smartbus.datasource.DatabaseConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.geometry.Pos;
import java.util.Random;
import java.io.IOException;
import java.nio.file.Files;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
//import javafx.embed.swing.SwingFXUtils;
import java.awt.image.BufferedImage;
import java.util.*;

public class EnhancedVoyageViewController implements Initializable {

    // ==== Search ====
    @FXML private TextField searchField;
    @FXML private ComboBox<String> searchCriteriaCombo;
    @FXML private ComboBox<String> sortCombo;
    @FXML private Button searchBtn;
    @FXML private Button resetBtn;

    // ==== Statistics ====
    @FXML private Label totalVoyagesValue;
    @FXML private Label availableSeatsValue;
    @FXML private Label todayVoyagesValue;
    @FXML private Label occupancyRateValue;
    @FXML private Label totalRevenueValue;

    // ==== Charts ====
    @FXML private BarChart<String, Number> voyagesByLineChart;
    @FXML private PieChart occupancyPieChart;

    // ==== Table ====
    @FXML private TableView<VoyageDetails> voyageTable;
    @FXML private TableColumn<VoyageDetails, Integer> idColumn;
    @FXML private TableColumn<VoyageDetails, String> lineColumn;
    @FXML private TableColumn<VoyageDetails, String> driverColumn;
    @FXML private TableColumn<VoyageDetails, String> vehicleColumn;
    @FXML private TableColumn<VoyageDetails, LocalDate> dateColumn;
    @FXML private TableColumn<VoyageDetails, String> timeColumn;
    @FXML private TableColumn<VoyageDetails, Integer> seatsColumn;
    @FXML private TableColumn<VoyageDetails, Double> priceColumn;
    @FXML private TableColumn<VoyageDetails, String> statusColumn;

    // ==== Buttons ====
    @FXML private Button addVoyageBtn;
    @FXML private Button editVoyageBtn;
    @FXML private Button deleteVoyageBtn;
    @FXML private Button paymentBtn;
    @FXML private ToggleButton themeToggle;

    // ==== Status ====
    @FXML private Label connectionStatus;
    @FXML private Label lastUpdateLabel;

    // ==== Controllers ====
    private VoyageController voyageController;
    private StatistiqueController statsController;
    private PaymentService paymentService;

    // ==== Data ====
    private ObservableList<VoyageDetails> voyageData;
    private ObservableList<VoyageDetails> filteredData;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize controllers
        voyageController = new VoyageController();
        statsController = new StatistiqueController();
        paymentService = new PaymentService();

        // Setup UI
        setupSearch();
        setupTable();
        setupButtons();
        setupCharts();
        setupThemeToggle();

        // Load data
        loadData();
        loadStatistics();
    }

    private void setupSearch() {
        // Search criteria
        searchCriteriaCombo.setItems(FXCollections.observableArrayList(
                "Tous", "Ligne", "Chauffeur", "Véhicule", "Date"
        ));
        searchCriteriaCombo.setValue("Tous");

        // Sort options
        sortCombo.setItems(FXCollections.observableArrayList(
                "Date (Récent)", "Date (Ancien)", "Prix (Croissant)", "Prix (Décroissant)"
        ));
        sortCombo.setValue("Date (Récent)");

        // Search button
        searchBtn.setOnAction(e -> filterData());
        resetBtn.setOnAction(e -> {
            searchField.clear();
            searchCriteriaCombo.setValue("Tous");
            sortCombo.setValue("Date (Récent)");
            filterData();
        });

        // Real-time search
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterData());
    }

    private void setupTable() {
        // Configure columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("voyageId"));
        lineColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getLigneNom()));
        driverColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getChauffeurNomComplet()));
        vehicleColumn.setCellValueFactory(cellData -> {
            VoyageDetails v = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    v.getVehiculeMarque() + " " + v.getVehiculeModele()
            );
        });
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("dateVoyage"));
        dateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(dateFormatter));
                }
            }
        });

        timeColumn.setCellValueFactory(cellData -> {
            LocalDateTime dt = cellData.getValue().getTempDepart();
            return new javafx.beans.property.SimpleStringProperty(
                    dt != null ? dt.format(timeFormatter) : "N/A"
            );
        });

        seatsColumn.setCellValueFactory(new PropertyValueFactory<>("nombrePlacesDisponible"));

        priceColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        priceColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f DT", price));
                }
            }
        });

        statusColumn.setCellValueFactory(cellData -> {
            int seats = cellData.getValue().getNombrePlacesDisponible();
            String status = seats == 0 ? "Complet" : seats < 20 ? "Limité" : "Disponible";
            return new javafx.beans.property.SimpleStringProperty(status);
        });

        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status);
                    switch (status) {
                        case "Complet":
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                            break;
                        case "Limité":
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                            break;
                        case "Disponible":
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                            break;
                    }
                }
            }
        });

        // Row selection
        voyageTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    boolean hasSelection = newSelection != null;
                    editVoyageBtn.setDisable(!hasSelection);
                    deleteVoyageBtn.setDisable(!hasSelection);
                    paymentBtn.setDisable(!hasSelection);
                }
        );
    }

    private void setupButtons() {
        addVoyageBtn.setOnAction(e -> showAddVoyageDialog());
        editVoyageBtn.setOnAction(e -> showEditVoyageDialog());
        deleteVoyageBtn.setOnAction(e -> deleteSelectedVoyage());
        paymentBtn.setOnAction(e -> showPaymentDialog());
    }

    private void setupCharts() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        voyagesByLineChart = new BarChart<>(xAxis, yAxis);
        voyagesByLineChart.setTitle("Voyages par ligne");
        voyagesByLineChart.setAnimated(true);

        occupancyPieChart = new PieChart();
        occupancyPieChart.setTitle("Répartition des places");
    }

    private void setupThemeToggle() {
        themeToggle.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                themeToggle.getScene().getStylesheets().clear();
                themeToggle.getScene().getStylesheets().add(
                        getClass().getResource("/alternate/smartbus/css/light-theme.css").toExternalForm()
                );
                themeToggle.setText("🌙 Dark");
            } else {
                themeToggle.getScene().getStylesheets().clear();
                themeToggle.getScene().getStylesheets().add(
                        getClass().getResource("/alternate/smartbus/css/styles.css").toExternalForm()
                );
                themeToggle.setText("☀️ Light");
            }
        });
    }

    private void loadData() {
        voyageData = FXCollections.observableArrayList(voyageController.getAllVoyagesDetails());
        filteredData = FXCollections.observableArrayList();
        filteredData.addAll(voyageData);
        voyageTable.setItems(filteredData);
        updateLastUpdateTime();
    }

    private void loadStatistics() {
        try {
            Map<String, Integer> stats = statsController.getStatistiquesGenerales();

            totalVoyagesValue.setText(String.valueOf(stats.getOrDefault("total_voyages", 0)));
            availableSeatsValue.setText(String.valueOf(stats.getOrDefault("total_places", 0)));
            todayVoyagesValue.setText(String.valueOf(stats.getOrDefault("today_voyages", 0)));

            double occupancyRate = statsController.getTauxOccupationMoyen();
            occupancyRateValue.setText(String.format("%.1f%%", occupancyRate));

            double totalRevenue = filteredData.stream()
                    .mapToDouble(v -> v.getPrix() * (100 - v.getNombrePlacesDisponible()))
                    .sum();
            totalRevenueValue.setText(String.format("%.2f DT", totalRevenue));

            // ✅ تحديث الرسوم البيانية
            updateCharts();

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des statistiques: " + e.getMessage());
        }
    }
    private void updateCharts() {
        try {
            // ✅ Voyages par ligne - BarChart
            Map<String, Integer> voyagesParLigne = statsController.getVoyagesParLigne();

            if (voyagesParLigne != null && !voyagesParLigne.isEmpty()) {
                voyagesByLineChart.getData().clear();
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("Nombre de voyages");

                for (Map.Entry<String, Integer> entry : voyagesParLigne.entrySet()) {
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                }

                voyagesByLineChart.getData().add(series);
                voyagesByLineChart.setTitle("Voyages par ligne");
            } else {
                // ✅ إذا كانت البيانات فارغة، عرض رسالة
                voyagesByLineChart.setTitle("Aucune donnée disponible");
            }

            // ✅ Répartition des places - PieChart
            if (filteredData != null && !filteredData.isEmpty()) {
                occupancyPieChart.getData().clear();

                long complet = filteredData.stream()
                        .filter(v -> v.getNombrePlacesDisponible() == 0)
                        .count();
                long limite = filteredData.stream()
                        .filter(v -> v.getNombrePlacesDisponible() > 0 && v.getNombrePlacesDisponible() < 20)
                        .count();
                long disponible = filteredData.stream()
                        .filter(v -> v.getNombrePlacesDisponible() >= 20)
                        .count();

                if (complet > 0) {
                    PieChart.Data slice1 = new PieChart.Data("Complet (" + complet + ")", complet);
                    occupancyPieChart.getData().add(slice1);
                }
                if (limite > 0) {
                    PieChart.Data slice2 = new PieChart.Data("Limité (" + limite + ")", limite);
                    occupancyPieChart.getData().add(slice2);
                }
                if (disponible > 0) {
                    PieChart.Data slice3 = new PieChart.Data("Disponible (" + disponible + ")", disponible);
                    occupancyPieChart.getData().add(slice3);
                }

                occupancyPieChart.setTitle("Répartition des places");
            } else {
                occupancyPieChart.setTitle("Aucune donnée disponible");
            }

        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour des graphiques: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void filterData() {
        filteredData.clear();
        String searchText = searchField.getText().toLowerCase();
        String criteria = searchCriteriaCombo.getValue();

        for (VoyageDetails voyage : voyageData) {
            boolean matches = true;

            if (!searchText.isEmpty()) {
                switch (criteria) {
                    case "Ligne":
                        matches = voyage.getLigneNom().toLowerCase().contains(searchText);
                        break;
                    case "Chauffeur":
                        matches = voyage.getChauffeurNomComplet().toLowerCase().contains(searchText);
                        break;
                    case "Véhicule":
                        matches = (voyage.getVehiculeMarque() + " " + voyage.getVehiculeModele())
                                .toLowerCase().contains(searchText);
                        break;
                    case "Date":
                        matches = voyage.getDateVoyage().format(dateFormatter).contains(searchText);
                        break;
                    default:
                        matches = voyage.getLigneNom().toLowerCase().contains(searchText) ||
                                voyage.getChauffeurNomComplet().toLowerCase().contains(searchText) ||
                                String.valueOf(voyage.getVoyageId()).contains(searchText);
                }
            }

            if (matches) {
                filteredData.add(voyage);
            }
        }

        // Apply sorting
        String sortBy = sortCombo.getValue();
        if (sortBy != null) {
            Comparator<VoyageDetails> comparator = null;
            switch (sortBy) {
                case "Date (Récent)":
                    comparator = Comparator.comparing(VoyageDetails::getDateVoyage).reversed();
                    break;
                case "Date (Ancien)":
                    comparator = Comparator.comparing(VoyageDetails::getDateVoyage);
                    break;
                case "Prix (Croissant)":
                    comparator = Comparator.comparingDouble(VoyageDetails::getPrix);
                    break;
                case "Prix (Décroissant)":
                    comparator = Comparator.comparingDouble(VoyageDetails::getPrix).reversed();
                    break;
            }
            if (comparator != null) {
                FXCollections.sort(filteredData, comparator);
            }
        }

        voyageTable.setItems(filteredData);
        loadStatistics();
    }

    private void showAddVoyageDialog() {
        // ✅ إنشاء نافذة الحوار
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle("Nouveau Voyage");
        dialog.setHeaderText("Ajouter un nouveau voyage");

        // ✅ إضافة الأزرار
        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // ✅ إنشاء محتوى النافذة
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(30, 30, 30, 30));
        grid.setPrefWidth(450);

        // ✅ حقول الإدخال
        TextField placesField = new TextField();
        placesField.setPromptText("Ex: 50");
        ValidationUtils.setupPlacesValidation(placesField);

        TextField prixField = new TextField();
        prixField.setPromptText("Ex: 25.50");
        ValidationUtils.setupPrixValidation(prixField);

        // ✅ ComboBox للسائقين (بالأسماء)
        ComboBox<String> chauffeurCombo = new ComboBox<>();
        chauffeurCombo.setItems(FXCollections.observableArrayList(voyageController.getAllChauffeurNoms()));
        chauffeurCombo.setPromptText("Sélectionner un chauffeur");

        // ✅ ComboBox للخطوط (بالأسماء)
        ComboBox<String> ligneCombo = new ComboBox<>();
        List<String> ligneNames = getLigneNames();  // دالة جديدة نجيب بها أسماء الخطوط
        ligneCombo.setItems(FXCollections.observableArrayList(ligneNames));
        ligneCombo.setPromptText("Sélectionner une ligne");

        // ✅ ComboBox للمركبات (بالأسماء)
        ComboBox<String> vehiculeCombo = new ComboBox<>();
        List<String> vehiculeNames = getVehiculeNames();  // دالة جديدة نجيب بها أسماء المركبات
        vehiculeCombo.setItems(FXCollections.observableArrayList(vehiculeNames));
        vehiculeCombo.setPromptText("Sélectionner un véhicule");

        // ✅ ComboBox للجداول الزمنية (بالأسماء)
        ComboBox<String> horaireCombo = new ComboBox<>();
        List<String> horaireNames = getHoraireNames();  // دالة جديدة نجيب بها أوقات الجداول
        horaireCombo.setItems(FXCollections.observableArrayList(horaireNames));
        horaireCombo.setPromptText("Sélectionner un horaire");

        // ✅ إضافة الحقول إلى Grid
        grid.add(new Label("Places disponibles:"), 0, 0);
        grid.add(placesField, 1, 0);

        grid.add(new Label("Prix (DT):"), 0, 1);
        grid.add(prixField, 1, 1);

        grid.add(new Label("Chauffeur:"), 0, 2);
        grid.add(chauffeurCombo, 1, 2);

        grid.add(new Label("Ligne:"), 0, 3);
        grid.add(ligneCombo, 1, 3);

        grid.add(new Label("Véhicule:"), 0, 4);
        grid.add(vehiculeCombo, 1, 4);

        grid.add(new Label("Horaire:"), 0, 5);
        grid.add(horaireCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);

        // ✅ تفعيل/تعطيل زر الحفظ
        Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        // ✅ التحقق من صحة المدخلات
        Runnable validate = () -> {
            boolean isValid =
                    !placesField.getText().isEmpty() && placesField.getText().matches("\\d+") &&
                            !prixField.getText().isEmpty() && prixField.getText().matches("\\d*\\.?\\d*") &&
                            chauffeurCombo.getValue() != null &&
                            ligneCombo.getValue() != null &&
                            vehiculeCombo.getValue() != null &&
                            horaireCombo.getValue() != null;

            saveButton.setDisable(!isValid);
        };

        placesField.textProperty().addListener((obs, old, newVal) -> validate.run());
        prixField.textProperty().addListener((obs, old, newVal) -> validate.run());
        chauffeurCombo.valueProperty().addListener((obs, old, newVal) -> validate.run());
        ligneCombo.valueProperty().addListener((obs, old, newVal) -> validate.run());
        vehiculeCombo.valueProperty().addListener((obs, old, newVal) -> validate.run());
        horaireCombo.valueProperty().addListener((obs, old, newVal) -> validate.run());

        // ✅ معالجة النتيجة
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Map<String, Object> result = new HashMap<>();
                result.put("places", Integer.parseInt(placesField.getText()));
                result.put("prix", Double.parseDouble(prixField.getText()));
                result.put("chauffeur", chauffeurCombo.getValue());
                result.put("ligne", ligneCombo.getValue());
                result.put("vehicule", vehiculeCombo.getValue());
                result.put("horaire", horaireCombo.getValue());
                return result;
            }
            return null;
        });

        // ✅ عرض النافذة ومعالجة النتيجة
        Optional<Map<String, Object>> result = dialog.showAndWait();

        result.ifPresent(data -> {
            try {
                // ✅ استخراج البيانات
                int places = (int) data.get("places");
                double prix = (double) data.get("prix");
                String chauffeurName = (String) data.get("chauffeur");
                String ligneName = (String) data.get("ligne");
                String vehiculeName = (String) data.get("vehicule");
                String horaireName = (String) data.get("horaire");

                // ✅ الحصول على IDs من الأسماء
                int chauffeurId = getChauffeurIdByName(chauffeurName);
                int ligneId = getLigneIdByName(ligneName);
                int vehiculeId = getVehiculeIdByName(vehiculeName);
                int horaireId = getHoraireIdByName(horaireName);

                // ✅ تقسيم اسم السائق
                String[] chauffeurParts = chauffeurName.split(" ");
                String chauffeurNom = chauffeurParts[0];
                String chauffeurPrenom = chauffeurParts.length > 1 ? chauffeurParts[1] : "";

                // ✅ إنشاء كائن VoyageInput
                VoyageInput voyage = new VoyageInput(
                        places, prix, ligneId,
                        chauffeurNom, chauffeurPrenom,
                        vehiculeId, horaireId
                );

                // ✅ حفظ في قاعدة البيانات
                voyageController.creerVoyage(voyage);

                // ✅ تحديث الواجهة
                loadData();
                loadStatistics();

                showSuccessAlert("Voyage ajouté avec succès!");

            } catch (Exception e) {
                showErrorAlert("Erreur lors de l'ajout: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    private void validateInputs(TextField places, TextField prix, ComboBox<String> chauffeur,
                                ComboBox<Integer> ligne, ComboBox<Integer> vehicule,
                                ComboBox<Integer> horaire, Node saveButton) {
        boolean valid = !places.getText().isEmpty() && places.getText().matches("\\d+") &&
                !prix.getText().isEmpty() && prix.getText().matches("\\d*\\.?\\d*") &&
                chauffeur.getValue() != null &&
                ligne.getValue() != null &&
                vehicule.getValue() != null &&
                horaire.getValue() != null;
        saveButton.setDisable(!valid);
    }

    private void showEditVoyageDialog() {
        VoyageDetails selected = voyageTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // TODO: Implement edit dialog
        showAlert("Info", "Modification du voyage " + selected.getVoyageId());
    }

    private void deleteSelectedVoyage() {
        VoyageDetails selected = voyageTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le voyage");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce voyage?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            voyageController.supprimerVoyage(selected.getVoyageId());
            loadData();
            loadStatistics();
            showAlert("Succès", "Voyage supprimé!");
        }
    }

    private void showPaymentDialog() {
        VoyageDetails selected = voyageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Erreur", "Veuillez sélectionner un voyage");
            return;
        }

        // ✅ إنشاء نافذة حوار جديدة
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle("Paiement - SmartBus");
        dialog.setHeaderText("Paiement pour: " + selected.getLigneNom());

        // ✅ إضافة الأزرار
        ButtonType payerButton = new ButtonType("Payer", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(payerButton, ButtonType.CANCEL);

        // ✅ إنشاء محتوى النافذة
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(30, 30, 30, 30));
        grid.setPrefWidth(450);

        // ✅ حقول الإدخال
        TextField passengerField = new TextField();
        passengerField.setPromptText("Nom du passager");

        TextField ticketsField = new TextField();
        ticketsField.setPromptText("Nombre de billets");
        ticketsField.setText("1");

        ComboBox<String> methodCombo = new ComboBox<>();
        methodCombo.getItems().addAll("Carte Bancaire", "Espèces", "Chèque");
        methodCombo.setValue("Carte Bancaire");

        // ✅ عرض المعلومات
        Label prixLabel = new Label(String.format("%.2f DT", selected.getPrix()));
        Label totalLabel = new Label(String.format("%.2f DT", selected.getPrix()));
        Label dispoLabel = new Label(String.valueOf(selected.getNombrePlacesDisponible()));

        // ✅ تنسيق الحقول
        prixLabel.setStyle("-fx-font-weight: bold;");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-font-size: 16px;");
        dispoLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9;");

        // ✅ إضافة الحقول إلى Grid
        grid.add(new Label("👤 Passager:"), 0, 0);
        grid.add(passengerField, 1, 0);

        grid.add(new Label("🎫 Billets:"), 0, 1);
        grid.add(ticketsField, 1, 1);

        grid.add(new Label("💳 Méthode:"), 0, 2);
        grid.add(methodCombo, 1, 2);

        grid.add(new Label("💰 Prix unitaire:"), 0, 3);
        grid.add(prixLabel, 1, 3);

        grid.add(new Label("🪑 Places dispo:"), 0, 4);
        grid.add(dispoLabel, 1, 4);

        grid.add(new Label("💵 Total:"), 0, 5);
        grid.add(totalLabel, 1, 5);

        dialog.getDialogPane().setContent(grid);

        // ✅ تفعيل/تعطيل زر Payer حسب المدخلات
        Node payerButtonNode = dialog.getDialogPane().lookupButton(payerButton);
        payerButtonNode.setDisable(true);

        // ✅ التحقق من المدخلات
        Runnable validate = () -> {
            boolean isValid = false;
            try {
                String passager = passengerField.getText();
                String ticketsText = ticketsField.getText();

                if (!passager.isEmpty() && ticketsText.matches("\\d+")) {
                    int tickets = Integer.parseInt(ticketsText);
                    isValid = tickets > 0 && tickets <= selected.getNombrePlacesDisponible();

                    if (isValid) {
                        double total = selected.getPrix() * tickets;
                        totalLabel.setText(String.format("%.2f DT", total));
                    }
                }
            } catch (Exception e) {
                isValid = false;
            }
            payerButtonNode.setDisable(!isValid);
        };

        passengerField.textProperty().addListener((obs, old, newVal) -> validate.run());
        ticketsField.textProperty().addListener((obs, old, newVal) -> {
            if (newVal.matches("\\d*")) {
                ticketsField.setText(newVal);
            } else {
                ticketsField.setText(old);
            }
            validate.run();
        });

        // ✅ معالجة نتيجة الدفع
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == payerButton) {
                try {
                    Map<String, Object> result = new HashMap<>();
                    result.put("passager", passengerField.getText());
                    result.put("tickets", Integer.parseInt(ticketsField.getText()));
                    result.put("methode", methodCombo.getValue());
                    result.put("total", selected.getPrix() * Integer.parseInt(ticketsField.getText()));
                    return result;
                } catch (Exception e) {
                    return null;
                }
            }
            return null;
        });

        // ✅ عرض النافذة ومعالجة النتيجة
        Optional<Map<String, Object>> result = dialog.showAndWait();

        result.ifPresent(data -> {
            try {
                int tickets = (int) data.get("tickets");
                String passager = (String) data.get("passager");
                String methode = (String) data.get("methode");

                // ✅ استدعاء خدمة الدفع
                Map<String, Object> paymentResult = paymentService.creerTicket(
                        selected.getVoyageId(),
                        tickets,
                        methode,
                        passager,
                        ""
                );

                if (paymentResult.containsKey("success") && (boolean) paymentResult.get("success")) {
                    // ✅ عرض التذكرة
                    showTicketDialog(
                            (String) paymentResult.get("ticketNumber"),
                            passager,
                            selected,
                            tickets,
                            (double) paymentResult.get("montantTotal"),
                            methode
                    );

                    // ✅ تحديث البيانات
                    loadData();
                    loadStatistics();
                } else {
                    showAlert("Erreur", "Paiement échoué: " + paymentResult.get("error"));
                }
            } catch (Exception e) {
                showAlert("Erreur", "Erreur: " + e.getMessage());
            }
        });
    }

    // ✅ دالة جديدة لعرض التذكرة
    // ✅ دالة عرض التذكرة مع QR Code
    private void showTicketDialog(String ticketNumber, String passager, VoyageDetails voyage,
                                  int tickets, double total, String methode) {

        Dialog<Void> ticketDialog = new Dialog<>();
        ticketDialog.setTitle("Ticket SmartBus");
        ticketDialog.setHeaderText("✅ Paiement réussi!");

        ButtonType fermerButton = new ButtonType("Fermer", ButtonData.CANCEL_CLOSE);
        ticketDialog.getDialogPane().getButtonTypes().add(fermerButton);

        // ✅ تعريف VBox content مرة واحدة فقط
        VBox content = new VBox(20);
        content.setPadding(new Insets(25));
        content.setPrefWidth(600);
        content.setAlignment(Pos.CENTER);

        // رقم التذكرة
        Label numeroLabel = new Label("Ticket #: " + ticketNumber);
        numeroLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        // HBox pour QR Code et infos
        HBox qrBox = new HBox(30);
        qrBox.setAlignment(Pos.CENTER);

        // بيانات QR Code
        String qrData = String.format(
                "SMARTBUS\nTicket: %s\nVoyage: %d\nPassager: %s\nLigne: %s\nDate: %s %s",
                ticketNumber,
                voyage.getVoyageId(),
                passager,
                voyage.getLigneNom(),
                voyage.getDateVoyage().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                voyage.getTempDepart().format(DateTimeFormatter.ofPattern("HH:mm"))
        );

        // توليد QR Code
        WritableImage qrImage = generateRealQR(qrData, 250);
        ImageView qrImageView = new ImageView(qrImage);
        qrImageView.setFitWidth(200);
        qrImageView.setFitHeight(200);
        qrImageView.setPreserveRatio(true);

        // إطار QR
        VBox qrFrame = new VBox(5);
        qrFrame.setAlignment(Pos.CENTER);
        qrFrame.setStyle("-fx-border-color: #2c3e50; -fx-border-width: 2; -fx-border-radius: 10; -fx-padding: 15; -fx-background-color: white;");
        qrFrame.getChildren().add(qrImageView);

        // معلومات سريعة
        VBox quickInfo = new VBox(10);
        quickInfo.setAlignment(Pos.CENTER_LEFT);
        quickInfo.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-background-radius: 10;");

        Label infoPassager = new Label("👤 " + passager);
        Label infoLigne = new Label("🛣️ " + voyage.getLigneNom());
        Label infoDate = new Label("📅 " + voyage.getDateVoyage().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        Label infoHeure = new Label("⏰ " + voyage.getTempDepart().format(DateTimeFormatter.ofPattern("HH:mm")));
        Label infoTotal = new Label("💰 " + String.format("%.2f DT", total));

        infoTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        quickInfo.getChildren().addAll(infoPassager, infoLigne, infoDate, infoHeure, infoTotal);

        qrBox.getChildren().addAll(qrFrame, quickInfo);

        // نص التذكرة
        TextArea detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setPrefRowCount(10);
        detailsArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");

        StringBuilder ticket = new StringBuilder();
        ticket.append("╔══════════════════════════════════════════╗\n");
        ticket.append("║           SMARTBUS - TICKET            ║\n");
        ticket.append("╠══════════════════════════════════════════╣\n");
        ticket.append(String.format("║ Ticket: %-36s ║\n", ticketNumber));
        ticket.append(String.format("║ Passager: %-34s ║\n", passager));
        ticket.append(String.format("║ Ligne: %-37s ║\n", voyage.getLigneNom()));
        ticket.append(String.format("║ Date: %-38s ║\n",
                voyage.getDateVoyage().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        ticket.append(String.format("║ Heure: %-37s ║\n",
                voyage.getTempDepart().format(DateTimeFormatter.ofPattern("HH:mm"))));
        ticket.append(String.format("║ Billets: %-35s ║\n", tickets));
        ticket.append(String.format("║ Total: %-37s ║\n",
                String.format("%.2f DT", total)));
        ticket.append("╚══════════════════════════════════════════╝");

        detailsArea.setText(ticket.toString());

        // ✅ إضافة كل العناصر إلى content (مرة واحدة)
        content.getChildren().addAll(numeroLabel, qrBox, detailsArea);

        // تعيين المحتوى إلى الـ Dialog
        ticketDialog.getDialogPane().setContent(content);

        ticketDialog.showAndWait();
    }
    // ✅ دالة مساعدة للرسائل
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    // ✅ دوال مساعدة للرسائل
    private void showSuccessAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void updateLastUpdateTime() {
        lastUpdateLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private WritableImage convertBufferedImageToWritableImage(BufferedImage bufferedImage) {
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();

        WritableImage writableImage = new WritableImage(width, height);
        PixelWriter pixelWriter = writableImage.getPixelWriter();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = bufferedImage.getRGB(x, y);

                // استخراج الألوان من RGB
                int a = (rgb >> 24) & 0xFF;
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // كتابة البكسل
                pixelWriter.setArgb(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }

        return writableImage;
    }
    // ✅ دالة توليد QR Code مبسط
    private WritableImage generateRealQR(String text, int size) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    text,
                    BarcodeFormat.QR_CODE,
                    size,
                    size
            );

            BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

            // ✅ استخدام التحويل اليدوي بدلاً من SwingFXUtils
            return convertBufferedImageToWritableImage(bufferedImage);

        } catch (WriterException e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors de la génération du QR Code");
            return null;
        }
    }
    // ✅ دالة مساعدة لرسم زوايا QR
    private void drawQRCorner(GraphicsContext gc, int x, int y, int cellSize) {
        // المربع الخارجي
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, cellSize * 7, cellSize);
        gc.fillRect(x, y, cellSize, cellSize * 7);
        gc.fillRect(x, y + cellSize * 6, cellSize * 7, cellSize);
        gc.fillRect(x + cellSize * 6, y, cellSize, cellSize * 7);

        // المربع الداخلي الأبيض
        gc.setFill(Color.WHITE);
        gc.fillRect(x + cellSize, y + cellSize, cellSize * 5, cellSize * 5);

        // النقطة المركزية السوداء
        gc.setFill(Color.BLACK);
        gc.fillRect(x + cellSize * 2, y + cellSize * 2, cellSize * 3, cellSize * 3);
    }
    // ✅ دالة توليد QR Code مبسط
    private WritableImage generateSimpleQR(String text, int size) {
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // خلفية بيضاء
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, size, size);

        // إنشاء نمط QR مبسط بناءً على النص
        Random random = new Random(text.hashCode());
        gc.setFill(Color.BLACK);

        int cellSize = size / 25; // 25x25 خلية

        // مربعات الزوايا الثلاثة
        drawQRCorner(gc, 0, 0, cellSize);
        drawQRCorner(gc, size - cellSize * 7, 0, cellSize);
        drawQRCorner(gc, 0, size - cellSize * 7, cellSize);

        // بيانات النص (تمثيل مبسط)
        for (int i = 0; i < Math.min(text.length(), 50); i++) {
            int row = 8 + (i / 10);
            int col = 8 + (i % 10);
            if (random.nextBoolean()) {
                gc.fillRect(col * cellSize, row * cellSize, cellSize, cellSize);
            }
        }

        return canvas.snapshot(null, null);
    }

    // ✅ دالة مساعدة لرسم زوايا QR
    /*private void drawQRCorner(GraphicsContext gc, int x, int y, int cellSize) {
        // المربع الخارجي
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y, cellSize * 7, cellSize);
        gc.fillRect(x, y, cellSize, cellSize * 7);
        gc.fillRect(x, y + cellSize * 6, cellSize * 7, cellSize);
        gc.fillRect(x + cellSize * 6, y, cellSize, cellSize * 7);

        // المربع الداخلي الأبيض
        gc.setFill(Color.WHITE);
        gc.fillRect(x + cellSize, y + cellSize, cellSize * 5, cellSize * 5);

        // النقطة المركزية السوداء
        gc.setFill(Color.BLACK);
        gc.fillRect(x + cellSize * 2, y + cellSize * 2, cellSize * 3, cellSize * 3);
    }*/
    // ✅ الحصول على أسماء الخطوط
    private List<String> getLigneNames() {
        List<String> names = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT nom FROM ligne ORDER BY nom";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    names.add(rs.getString("nom"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return names;
    }

    // ✅ الحصول على أسماء المركبات
    private List<String> getVehiculeNames() {
        List<String> names = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT CONCAT(marque, ' ', modele, ' (', matriculeFourni, ')') as nom FROM vehicule ORDER BY marque, modele";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    names.add(rs.getString("nom"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return names;
    }

    // ✅ الحصول على أوقات الجداول الزمنية
    private List<String> getHoraireNames() {
        List<String> names = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT CONCAT(date_voyage, ' ', TIME(tempDepart), ' - ', TIME(tempArrive)) as horaire " +
                    "FROM horaire ORDER BY date_voyage, tempDepart";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    names.add(rs.getString("horaire"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return names;
    }

    // ✅ الحصول على ID السائق من اسمه
    private int getChauffeurIdByName(String fullName) {
        String[] parts = fullName.split(" ");
        String nom = parts[0];
        String prenom = parts.length > 1 ? parts[1] : "";

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id FROM chauffeur WHERE nom = ? AND prenom = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, nom);
                stmt.setString(2, prenom);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ الحصول على ID الخط من اسمه
    private int getLigneIdByName(String ligneName) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id FROM ligne WHERE nom = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, ligneName);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ الحصول على ID المركبة من اسمها
    private int getVehiculeIdByName(String vehiculeName) {
        // اسم المركبة يكون مثلاً: "Renault Master (123TUN456)"
        String matricule = vehiculeName.substring(
                vehiculeName.lastIndexOf("(") + 1,
                vehiculeName.lastIndexOf(")")
        );

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id FROM vehicule WHERE matriculeFourni = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, matricule);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ✅ الحصول على ID الجدول الزمني من نصه
    private int getHoraireIdByName(String horaireName) {
        // اسم الجدول يكون مثلاً: "2026-02-14 08:00:00 - 10:30:00"
        String[] parts = horaireName.split(" ");
        String date = parts[0];
        String time = parts[1];

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id FROM horaire WHERE DATE(date_voyage) = ? AND TIME(tempDepart) = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, date);
                stmt.setString(2, time);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}
