package alternate.smartbus.ui;

import alternate.smartbus.service.PaymentService;
import alternate.smartbus.utils.QRCodeGenerator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class PaymentViewController {

    @FXML private Label voyageInfoLabel;
    @FXML private Label priceLabel;
    @FXML private Label availableSeatsLabel;

    @FXML private TextField passengerNameField;
    @FXML private TextField passengerEmailField;
    @FXML private TextField ticketCountField;

    @FXML private ComboBox<String> paymentMethodCombo;

    @FXML private Label totalAmountLabel;
    @FXML private Label ticketNumberLabel;

    @FXML private ImageView qrCodeImage;
    @FXML private TextArea ticketDetailsArea;

    @FXML private VBox paymentFormVBox;
    @FXML private VBox ticketResultVBox;

    @FXML private Button processPaymentButton;
    @FXML private Button cancelButton;
    @FXML private Button printButton;
    @FXML private Button emailButton;
    @FXML private Button closeButton;

    private int voyageId;
    private double unitPrice;
    private int availableSeats;
    private String voyageInfo;
    private String ligneNom;
    private String chauffeurNom;
    private LocalDateTime dateDepart;

    private PaymentService paymentService;
    private Map<String, Object> ticketResult;

    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        paymentService = new PaymentService();

        paymentMethodCombo.getItems().addAll(
                "Carte Bancaire",
                "Espèces",
                "Chèque",
                "Paiement Mobile"
        );
        paymentMethodCombo.setValue("Carte Bancaire");

        ticketResultVBox.setVisible(false);
        ticketResultVBox.setManaged(false);

        setupValidation();
    }

    // ✅ دالة جديدة تستقبل 7 معاملات
    public void initializeWithData(int voyageId, String voyageInfo, double prix, int places,
                                   String ligne, String chauffeur, LocalDateTime depart) {
        this.voyageId = voyageId;
        this.voyageInfo = voyageInfo;
        this.unitPrice = prix;
        this.availableSeats = places;
        this.ligneNom = ligne;
        this.chauffeurNom = chauffeur;
        this.dateDepart = depart;

        voyageInfoLabel.setText(voyageInfo);
        priceLabel.setText(String.format("%.2f DT", prix));
        availableSeatsLabel.setText(String.valueOf(places));

        ticketCountField.setText("1");
        updateTotalAmount();
    }

    // ✅ احتفظ بالدالة القديمة للتوافق (اختياري)
    /*
    public void initializeWithData(int voyageId, String voyageInfo, double prix, int places) {
        initializeWithData(voyageId, voyageInfo, prix, places, "", "", null);
    }
    */

    private void setupValidation() {
        ticketCountField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                ticketCountField.setText(oldVal);
            } else if (!newVal.isEmpty()) {
                try {
                    int count = Integer.parseInt(newVal);
                    if (count < 1 || count > availableSeats) {
                        ticketCountField.setStyle("-fx-border-color: red;");
                    } else {
                        ticketCountField.setStyle("-fx-border-color: green;");
                        updateTotalAmount();
                    }
                } catch (NumberFormatException e) {
                    ticketCountField.setStyle("-fx-border-color: red;");
                }
            } else {
                ticketCountField.setStyle("");
            }
        });
    }

    private void updateTotalAmount() {
        if (!ticketCountField.getText().isEmpty()) {
            try {
                int count = Integer.parseInt(ticketCountField.getText());
                double total = unitPrice * count;
                totalAmountLabel.setText(String.format("%.2f DT", total));
            } catch (NumberFormatException e) {
                totalAmountLabel.setText("0.00 DT");
            }
        }
    }

    @FXML
    private void handleProcessPayment() {
        if (!validateForm()) {
            return;
        }

        try {
            int ticketCount = Integer.parseInt(ticketCountField.getText());
            double totalAmount = unitPrice * ticketCount;
            String paymentMethod = paymentMethodCombo.getValue();
            String passengerName = passengerNameField.getText();
            String passengerEmail = passengerEmailField.getText();

            ticketResult = paymentService.creerTicket(
                    voyageId,
                    ticketCount,
                    paymentMethod,
                    passengerName,
                    passengerEmail
            );

            if (ticketResult != null && ticketResult.containsKey("success") &&
                    (boolean) ticketResult.get("success")) {

                paymentFormVBox.setVisible(false);
                paymentFormVBox.setManaged(false);

                ticketResultVBox.setVisible(true);
                ticketResultVBox.setManaged(true);

                String ticketNumber = (String) ticketResult.get("ticketNumber");
                ticketNumberLabel.setText("Ticket #: " + ticketNumber);

                generateTicketText(ticketNumber, passengerName, ticketCount, totalAmount, paymentMethod);
                generateQRCode(ticketNumber, passengerName);

            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur de paiement",
                        "Le paiement a échoué. Veuillez réessayer.");
            }

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Une erreur s'est produite: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateTicketText(String ticketNumber, String passengerName,
                                    int ticketCount, double totalAmount, String paymentMethod) {
        StringBuilder ticket = new StringBuilder();

        ticket.append("╔══════════════════════════════════════════╗\n");
        ticket.append("║           SMARTBUS - TICKET            ║\n");
        ticket.append("╠══════════════════════════════════════════╣\n");
        ticket.append(String.format("║ Ticket #: %-36s ║\n", ticketNumber));
        ticket.append(String.format("║ Date: %-38s ║\n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        ticket.append("╠══════════════════════════════════════════╣\n");
        ticket.append(String.format("║ Passager: %-34s ║\n", passengerName));

        if (ligneNom != null && !ligneNom.isEmpty()) {
            ticket.append(String.format("║ Ligne: %-37s ║\n", ligneNom));
        }

        if (chauffeurNom != null && !chauffeurNom.isEmpty()) {
            ticket.append(String.format("║ Chauffeur: %-33s ║\n", chauffeurNom));
        }

        if (dateDepart != null) {
            ticket.append(String.format("║ Date départ: %-31s ║\n", dateDepart.format(dateFormatter)));
            ticket.append(String.format("║ Heure départ: %-30s ║\n", dateDepart.format(timeFormatter)));
        }

        ticket.append("╠══════════════════════════════════════════╣\n");
        ticket.append(String.format("║ Billets: %-35s ║\n", ticketCount));
        ticket.append(String.format("║ Prix unitaire: %-29s ║\n",
                String.format("%.2f DT", unitPrice)));
        ticket.append(String.format("║ Montant total: %-29s ║\n",
                String.format("%.2f DT", totalAmount)));
        ticket.append(String.format("║ Paiement: %-34s ║\n", paymentMethod));
        ticket.append("╠══════════════════════════════════════════╣\n");
        ticket.append("║   Présentez ce billet au chauffeur     ║\n");
        ticket.append("╚══════════════════════════════════════════╝\n");

        ticketDetailsArea.setText(ticket.toString());
    }

    private void generateQRCode(String ticketNumber, String passengerName) {
        try {
            StringBuilder qrData = new StringBuilder();
            qrData.append("SMARTBUS\n");
            qrData.append("Ticket: ").append(ticketNumber).append("\n");
            qrData.append("Voyage: ").append(voyageId).append("\n");
            qrData.append("Passager: ").append(passengerName).append("\n");

            if (ligneNom != null) {
                qrData.append("Ligne: ").append(ligneNom).append("\n");
            }

            if (dateDepart != null) {
                qrData.append("Date: ").append(dateDepart.format(dateFormatter))
                        .append(" ").append(dateDepart.format(timeFormatter));
            }

            javafx.scene.image.WritableImage qrImage = QRCodeGenerator.generateSimpleQR(qrData.toString(), 200);
            qrCodeImage.setImage(qrImage);
            qrCodeImage.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePrint() {
        if (ticketDetailsArea.getText() != null && !ticketDetailsArea.getText().isEmpty()) {
            try {
                java.io.File tempFile = java.io.File.createTempFile("ticket_", ".txt");
                java.nio.file.Files.write(tempFile.toPath(), ticketDetailsArea.getText().getBytes());

                if (java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().print(tempFile);
                }
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'imprimer le ticket");
            }
        }
    }

    @FXML
    private void handleEmail() {
        if (!passengerEmailField.getText().isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Email envoyé",
                    "Le ticket a été envoyé à: " + passengerEmailField.getText());
        } else {
            showAlert(Alert.AlertType.WARNING, "Email manquant",
                    "Veuillez fournir une adresse email pour l'envoi");
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    private boolean validateForm() {
        if (passengerNameField.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation", "Nom du passager requis");
            return false;
        }

        if (ticketCountField.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation", "Nombre de billets requis");
            return false;
        }

        try {
            int count = Integer.parseInt(ticketCountField.getText());
            if (count < 1) {
                showAlert(Alert.AlertType.ERROR, "Validation", "Le nombre de billets doit être au moins 1");
                return false;
            }
            if (count > availableSeats) {
                showAlert(Alert.AlertType.ERROR, "Validation",
                        "Pas assez de places! Maximum: " + availableSeats);
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation", "Nombre de billets invalide");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}