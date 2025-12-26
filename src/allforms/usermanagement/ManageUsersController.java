package allforms.usermanagement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import java.net.URL;
import java.util.ResourceBundle;


public class ManageUsersController implements Initializable {
    @FXML
    private ComboBox<String> cmbStatus;

 
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize status combo box
        ObservableList<String> statusList = FXCollections.observableArrayList("ACTIVE", "INACTIVE", "BLOCKED");
        cmbStatus.setItems(statusList);
        cmbStatus.getSelectionModel().selectFirst();
    }

    // =======================
    // Add User
    // =======================
}
