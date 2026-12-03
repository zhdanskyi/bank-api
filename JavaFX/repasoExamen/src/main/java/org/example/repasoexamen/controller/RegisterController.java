package org.example.repasoexamen.controller;

import org.example.repasoexamen.data.DataSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.repasoexamen.model.User;

import java.net.URL;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {


    @FXML
    private Button btnBack, btnRegister;
    @FXML
    private TextField editPass, editSurname, editName, editMail;
    @FXML
    private ObservableList<String> profileList;
    @FXML
    private ComboBox<String> comboProfile;

    private SpinnerValueFactory<Integer> numberModelValue;
    @FXML
    private Spinner<Integer> spinnerAge;
    private AdminController adminController;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        instances();
        initGUI();
        actions();


    }

    private void instances(){

        numberModelValue = new SpinnerValueFactory.IntegerSpinnerValueFactory(18,99,18,1);
        profileList = FXCollections.observableArrayList();
        profileList.addAll("Admin","User");

        }



    private void actions(){
        btnRegister.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                int seleccionarSpinner = spinnerAge.getValue();
                int seleccionIndexCombo  = comboProfile.getSelectionModel().getSelectedIndex();
                String nombre = editName.getText();
                String apellido = editSurname.getText();
                String pass = editPass.getText();
                String mail = editMail.getText();

                if (nombre.isEmpty()
                &&apellido.isEmpty()&&pass.isEmpty()&&mail.isEmpty()&&seleccionIndexCombo >-1){
                    User user = new User(nombre,apellido,mail,pass,seleccionIndexCombo);
                    if (DataSet.addUser(user)){
                        adminController.refresehNumbers;
                        Stage stage = (Stage) btnRegister.getScene().getWindow();
                        stage.close();

                    }else {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("error");
                        alert.setContentText("Faltan datos por rellenar");
                        alert.show();



                    }



                }
            }
        });


    }

    private void initGUI() {
        comboProfile.setItems(profileList);
        spinnerAge.setValueFactory(numberModelValue);

    }


    public void setAdminController(AdminController adminController) {
    }
}


