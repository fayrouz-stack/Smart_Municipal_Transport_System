package alternate.smartbus;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.kordamp.bootstrapfx.BootstrapFX;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // تحميل الواجهة الرئيسية
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/alternate/smartbus/ui/EnhancedVoyageView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1400, 800);
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
        scene.getStylesheets().add(getClass().getResource("/alternate/smartbus/css/styles.css").toExternalForm());

        stage.setTitle("SmartBus - Système de Gestion des Voyages");
        stage.setScene(scene);
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}