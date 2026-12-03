package org.example.repasoexamen.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.repasoexamen.model.User;
import org.example.repasoexamen.TiendaApplication;

import java.net.URL;
import java.util.ResourceBundle;

public class AdminController implements Initializable {

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnDetail, btnLogOut, btnRemove;

    @FXML
    private ListView<User> listViewUsers;
    // Lista -> ObservableList

    @FXML
    private Text txtAdmins, txtName, txtUsers;

    private User user;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initGUI();
        actions();

    }

    private void actions(){
        btnAdd.setOnAction(event -> {
            FXMLLoader loader = new FXMLLoader(TiendaApplication.class.getResource("admin-view.fxml"));
            try{
                Parent root = loader.load();
                RegisterController registerController = loader.getController();
                registerController.setAdminController(AdminController.this);
                Stage stage = new Stage();
                Scene scene = new Scene(root);
                stage.setScene(scene);
            }

        });




    }
    private void initGUI() {
    }
}
