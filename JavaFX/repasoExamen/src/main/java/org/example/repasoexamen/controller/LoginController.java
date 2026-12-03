package org.example.repasoexamen.controller;

import org.example.repasoexamen.data.DataSet;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.repasoexamen.TiendaApplication;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable, EventHandler<ActionEvent> {
    @FXML
    private Button bntLogin;

    @FXML
    private Button btnRegister;

    @FXML
    private TextField textCorreo;

    @FXML
    private TextField textPass;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        actions();
    }

    private void actions(){
        bntLogin.setOnAction(this);
        btnRegister.setOnAction(this);
    }

    @Override
    public void handle(ActionEvent event){
        if (event.getSource()==bntLogin){
            String mail = textCorreo.getText();
            String password = textPass.getText();

            Object[] loginData = DataSet.getLogin(mail,password);
            if ((int) loginData[1]!=-1){
                System.out.println("Error(hace falta un text warning)");
                Stage stage = (Stage) bntLogin.getScene().getWindow();
                FXMLLoader loader;
                if ((int)loginData[1]=1){
                    loader = new FXMLLoader(TiendaApplication.class.getResource("admin-view.fxml"));

                }
            }
        }

    }







}
