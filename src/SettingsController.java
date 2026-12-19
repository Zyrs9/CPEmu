import java.net.URL;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.stage.Stage;

public class SettingsController implements Initializable {

    private static final String KEY_RESOLUTION = "resolution";
    private static final String KEY_CLOCK_SPEED = "clockSpeed";
    private static final String KEY_DEFAULT_DEMO = "defaultDemo";
    private static final String KEY_THEME = "theme";

    private static final String DEFAULT_RESOLUTION = "FHD - (1920x1080p)";
    private static final String DEFAULT_CLOCK_SPEED = "1.0x";
    private static final String DEFAULT_DEMO = "None";
    private static final String DEFAULT_THEME = "Light";

    @FXML
    private ChoiceBox<String> res_choiceBox;

    @FXML
    private ChoiceBox<String> clock_choiceBox;

    @FXML
    private ChoiceBox<String> demo_choiceBox;

    @FXML
    private ChoiceBox<String> theme_choiceBox;

    @FXML
    private Button save_btn;

    @FXML
    private Button cancel_btn;

    private FXMLDocumentController mainController;

    ObservableList<String> resList = FXCollections.observableArrayList(
            "UHD - (3840x2160p)",
            "QHD - (2560x1440p)",
            "FHD - (1920x1080p)");
    ObservableList<String> clockList = FXCollections.observableArrayList(
            "0.5x", "0.7x", "1.0x", "1.5x", "2.0x", "2.5x", "3.0x", "3.5x", "4.0x");
    ObservableList<String> demoList = FXCollections.observableArrayList(
            "None",
            "Add two numbers",
            "Subtract two numbers",
            "Infinite loop",
            "Divide two numbers",
            "Multiply two numbers");
    ObservableList<String> themeList = FXCollections.observableArrayList("Light", "Dark");

    public void setMainController(FXMLDocumentController mainController) {
        this.mainController = mainController;
    }

    private static Preferences getPreferences() {
        return Preferences.userNodeForPackage(CPEmuApp.class);
    }

    public static String getSavedResolution() {
        return getPreferences().get(KEY_RESOLUTION, DEFAULT_RESOLUTION);
    }

    public static String getSavedClockSpeed() {
        return getPreferences().get(KEY_CLOCK_SPEED, DEFAULT_CLOCK_SPEED);
    }

    public static String getSavedDefaultDemo() {
        return getPreferences().get(KEY_DEFAULT_DEMO, DEFAULT_DEMO);
    }

    public static String getSavedTheme() {
        return getPreferences().get(KEY_THEME, DEFAULT_THEME);
    }

    public static boolean isDarkMode() {
        return "Dark".equals(getSavedTheme());
    }

    public static void setSavedDarkMode(boolean dark) {
        getPreferences().put(KEY_THEME, dark ? "Dark" : "Light");
    }

    public static void applyThemeClass(Parent root) {
        if (root == null) {
            return;
        }
        if (isDarkMode()) {
            if (!root.getStyleClass().contains("dark-theme")) {
                root.getStyleClass().add("dark-theme");
            }
        } else {
            root.getStyleClass().remove("dark-theme");
        }
    }

    public static double parseClockSpeed(String value) {
        if (value == null || value.isEmpty()) {
            return 1.0;
        }
        try {
            return Double.parseDouble(value.replace("x", "").trim());
        } catch (NumberFormatException ex) {
            return 1.0;
        }
    }

    public static double getScaleForResolution(String resolution) {
        if ("UHD - (3840x2160p)".equals(resolution)) {
            return 1.5;
        }
        if ("QHD - (2560x1440p)".equals(resolution)) {
            return 1.25;
        }
        return 1.0;
    }

    @FXML
    private void saveSettings(ActionEvent event) {
        String selectedRes = this.res_choiceBox.getValue();
        String selectedClock = this.clock_choiceBox.getValue();
        String selectedDemo = this.demo_choiceBox.getValue();
        String selectedTheme = this.theme_choiceBox.getValue();

        Preferences prefs = getPreferences();
        if (selectedRes != null) {
            prefs.put(KEY_RESOLUTION, selectedRes);
        }
        if (selectedClock != null) {
            prefs.put(KEY_CLOCK_SPEED, selectedClock);
        }
        if (selectedDemo != null) {
            prefs.put(KEY_DEFAULT_DEMO, selectedDemo);
        }
        if (selectedTheme != null) {
            prefs.put(KEY_THEME, selectedTheme);
        }

        if (this.mainController != null) {
            this.mainController.applySavedSettings(selectedRes, selectedClock);
            if (selectedTheme != null) {
                this.mainController.applyTheme("Dark".equals(selectedTheme));
            }
        }

        Stage stage = (Stage) this.save_btn.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void cancelSettings(ActionEvent event) {
        Stage stage = (Stage) this.cancel_btn.getScene().getWindow();
        stage.close();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.res_choiceBox.setItems(resList);
        this.clock_choiceBox.setItems(clockList);
        this.demo_choiceBox.setItems(demoList);
        this.theme_choiceBox.setItems(themeList);

        String savedRes = getSavedResolution();
        this.res_choiceBox.setValue(resList.contains(savedRes) ? savedRes : DEFAULT_RESOLUTION);

        String savedClock = getSavedClockSpeed();
        this.clock_choiceBox.setValue(clockList.contains(savedClock) ? savedClock : DEFAULT_CLOCK_SPEED);

        String savedDemo = getSavedDefaultDemo();
        this.demo_choiceBox.setValue(demoList.contains(savedDemo) ? savedDemo : DEFAULT_DEMO);

        String savedTheme = getSavedTheme();
        this.theme_choiceBox.setValue(themeList.contains(savedTheme) ? savedTheme : DEFAULT_THEME);
    }
}
