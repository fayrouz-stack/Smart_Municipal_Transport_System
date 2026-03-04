package alternate.smartbus.ui;

import alternate.smartbus.controller.StatistiqueController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.Node;

// ✅ استيرادات JavaFX الإضافية المهمة
import javafx.scene.control.DatePicker;  // ← هذا كان مفقوداً!
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StatistiqueViewController {

    @FXML private Label totalVoyagesStat;
    @FXML private Label totalPlacesStat;
    @FXML private Label totalChauffeursStat;
    @FXML private Label totalVehiculesStat;
    @FXML private Label totalLignesStat;
    @FXML private Label todayVoyagesStat;
    @FXML private Label todayTicketsStat;

    @FXML private BarChart<String, Number> voyagesParLigneChart;
    @FXML private PieChart voyagesParMoisChart;
    @FXML private LineChart<String, Number> revenusParMoisChart;
    @FXML private AreaChart<String, Number> revenusJournaliersChart;

    @FXML private TableView<Map<String, Object>> topChauffeursTable;
    @FXML private TableView<Map<String, Object>> prochainsVoyagesTable;

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button refreshButton;
    @FXML private Button exportPdfButton;
    @FXML private Button exportExcelButton;
    @FXML private Button applyFilterButton;
    @FXML private Label lastUpdateLabel;

    private StatistiqueController controller = new StatistiqueController();

    @FXML
    public void initialize() {
        loadGeneralStats();
        loadCharts();
        loadTables();
        setupDatePickers();
        setupButtons();
        updateLastUpdateTime();
    }

    private void setupDatePickers() {
        startDatePicker.setValue(LocalDate.now().minusMonths(1));
        endDatePicker.setValue(LocalDate.now());
    }

    private void setupButtons() {
        refreshButton.setOnAction(e -> {
            loadGeneralStats();
            loadCharts();
            loadTables();
            updateLastUpdateTime();
        });

        applyFilterButton.setOnAction(e -> {
            loadCharts();
            loadTables();
        });

        exportPdfButton.setOnAction(e -> exportToPDF());
        exportExcelButton.setOnAction(e -> exportToExcel());
    }

    private void loadGeneralStats() {
        Map<String, Integer> stats = controller.getStatistiquesGenerales();

        totalVoyagesStat.setText(String.valueOf(stats.getOrDefault("total_voyages", 0)));
        totalPlacesStat.setText(String.valueOf(stats.getOrDefault("total_places", 0)));
        totalChauffeursStat.setText(String.valueOf(stats.getOrDefault("total_chauffeurs", 0)));
        totalVehiculesStat.setText(String.valueOf(stats.getOrDefault("total_vehicules", 0)));
        totalLignesStat.setText(String.valueOf(stats.getOrDefault("total_lignes", 0)));
        todayVoyagesStat.setText(String.valueOf(stats.getOrDefault("today_voyages", 0)));
        todayTicketsStat.setText(String.valueOf(stats.getOrDefault("today_tickets", 0)));
    }

    private void loadCharts() {
        // ✅ Voyages par ligne - Map<String, Integer>
        Map<String, Integer> voyagesParLigne = controller.getVoyagesParLigne();
        XYChart.Series<String, Number> ligneSeries = new XYChart.Series<>();
        ligneSeries.setName("Voyages par ligne");

        for (Map.Entry<String, Integer> entry : voyagesParLigne.entrySet()) {
            ligneSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        voyagesParLigneChart.getData().clear();
        voyagesParLigneChart.getData().add(ligneSeries);

        // ✅ Voyages par mois - Map<String, Integer>
        Map<String, Integer> voyagesParMois = controller.getVoyagesParMois();
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        for (Map.Entry<String, Integer> entry : voyagesParMois.entrySet()) {
            pieData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        voyagesParMoisChart.setData(pieData);

        // ✅ Revenus par mois - List<Map<String, Object>>
        List<Map<String, Object>> revenusParMois = controller.getRevenusParMois();
        XYChart.Series<String, Number> revenuSeries = new XYChart.Series<>();
        revenuSeries.setName("Revenus (DT)");

        for (Map<String, Object> entry : revenusParMois) {
            revenuSeries.getData().add(new XYChart.Data<>(
                    (String) entry.get("mois"),
                    (Number) entry.get("revenu")
            ));
        }

        revenusParMoisChart.getData().clear();
        revenusParMoisChart.getData().add(revenuSeries);

        // ✅ Revenus journaliers
        loadDailyRevenueChart();
    }

    private void loadDailyRevenueChart() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (start == null || end == null) return;

        try {
            Map<LocalDate, Double> revenusJournaliers = controller.getRevenusJournaliers(start, end);
            XYChart.Series<String, Number> dailySeries = new XYChart.Series<>();
            dailySeries.setName("Revenus journaliers");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

            for (Map.Entry<LocalDate, Double> entry : revenusJournaliers.entrySet()) {
                dailySeries.getData().add(new XYChart.Data<>(
                        entry.getKey().format(formatter),
                        entry.getValue()
                ));
            }

            revenusJournaliersChart.getData().clear();
            revenusJournaliersChart.getData().add(dailySeries);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTables() {
        // ✅ Top chauffeurs - List<Map<String, Object>>
        List<Map<String, Object>> topChauffeurs = controller.getTopChauffeurs(5);

        // إعداد أعمدة الجدول
        TableColumn<Map<String, Object>, Integer> rangCol = new TableColumn<>("Rang");
        rangCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(
                        topChauffeurs.indexOf(cellData.getValue()) + 1
                ).asObject()
        );

        TableColumn<Map<String, Object>, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        (String) cellData.getValue().get("nom")
                )
        );

        TableColumn<Map<String, Object>, String> prenomCol = new TableColumn<>("Prénom");
        prenomCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        (String) cellData.getValue().get("prenom")
                )
        );

        TableColumn<Map<String, Object>, Integer> voyagesCol = new TableColumn<>("Voyages");
        voyagesCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(
                        ((Number) cellData.getValue().get("nombre_voyages")).intValue()
                ).asObject()
        );

        topChauffeursTable.getColumns().setAll(rangCol, nomCol, prenomCol, voyagesCol);
        topChauffeursTable.setItems(FXCollections.observableArrayList(topChauffeurs));

        // ✅ Prochains voyages - List<Map<String, Object>>
        List<Map<String, Object>> prochainsVoyages = controller.getVoyagesProchains();

        TableColumn<Map<String, Object>, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(
                        ((Number) cellData.getValue().get("id")).intValue()
                ).asObject()
        );

        TableColumn<Map<String, Object>, String> ligneCol = new TableColumn<>("Ligne");
        ligneCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        (String) cellData.getValue().get("ligne")
                )
        );

        TableColumn<Map<String, Object>, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        (LocalDate) cellData.getValue().get("date")
                )
        );

        TableColumn<Map<String, Object>, String> departCol = new TableColumn<>("Départ");
        departCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        (String) cellData.getValue().get("depart")
                )
        );

        TableColumn<Map<String, Object>, Integer> placesCol = new TableColumn<>("Places");
        placesCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(
                        ((Number) cellData.getValue().get("places")).intValue()
                ).asObject()
        );

        prochainsVoyagesTable.getColumns().setAll(idCol, ligneCol, dateCol, departCol, placesCol);
        prochainsVoyagesTable.setItems(FXCollections.observableArrayList(prochainsVoyages));
    }

    private void updateLastUpdateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        lastUpdateLabel.setText(LocalDateTime.now().format(formatter));
    }

    private void exportToPDF() {
        // TODO: implémenter l'export PDF
        System.out.println("Export PDF - À implémenter");
    }

    private void exportToExcel() {
        // TODO: implémenter l'export Excel
        System.out.println("Export Excel - À implémenter");
    }
}