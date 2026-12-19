import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import CPU.CPU;

public class CPEmuApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLDocument.fxml"));
        Parent root = loader.load();
        FXMLDocumentController controller = loader.getController();
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.setTitle("CPEmu");
        stage.getIcons().add(new Image(CPEmuApp.class.getResourceAsStream("images/microchip.png")));
        stage.setOnCloseRequest(event -> CPU.safeInterrupt());

        controller.applyScaleToStage(stage, root, SettingsController.getSavedResolution());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
