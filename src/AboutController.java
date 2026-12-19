import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

public class AboutController implements Initializable {

    @FXML
    private void showAbout(ActionEvent event) {
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI("https://github.com/Zyrs9/CPEmu"));
        } catch (IOException | URISyntaxException ex) {
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

}
