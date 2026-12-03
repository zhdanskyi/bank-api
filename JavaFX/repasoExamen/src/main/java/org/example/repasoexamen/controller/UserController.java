package org.example.repasoexamen.controller;

import com.google.gson.Gson;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import org.example.repasoexamen.model.Product;
import org.example.repasoexamen.model.ResponseProduct;
import org.example.repasoexamen.model.User;

import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class UserController implements Initializable {
    @FXML
    private Button btnCarr;

    @FXML
    private Button btnComp;

    @FXML
    private Button btnLog;

    @FXML
    private Button btnVac;

    @FXML
    private TableColumn<?, ?> colId;

    @FXML
    private TableColumn<?, ?> colName;


    @FXML
    private TableColumn<?, ?> colStock;

    @FXML
    private TextField editFiltrar;

    @FXML
    private TableView<Product> tableViewProducts;

    @FXML
    private Text txtTot;
    @FXML
    private ObservableList<Product> observableListProduct;
    private TableColumn<?, ?> colPrice;
    private FilteredList<Product>filteredListProduct;
    private Task<List<Product>> taskJSON;
    private User currentUser;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        actions();
        initGUI();
        instances();


    }
    private void actions(){
        btnComp.setOnAction(event -> {
        Product productSelected =tableViewProducts.getSelectionModel().getSelectedItem();
        if (productSelected!=null){
                currentUser.addProduct(productSelected);
                productSelected.setStock(productSelected.getStock()-1);
                tableViewProducts.refresh();
                if (productSelected.getStock()==0){
                        observableListProduct.remove(productSelected);
                    txtTot.setText(String.format("%2.f",currentUser.getTotal()));
                }else {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Info product");
                        alert.setContentText("No hay seleccion");
                        alert.show();
                }

                btnVac.setOnAction(event ->{
                    if (!currentUser.getProducts().isEmpty()){
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("info products for vaciar");
                        alert.setContentText("No hay productos");
                        alert.setContentText("Actualmente tienes %d productos en carrito"+"seguro que quieres vaciar?",currentUser.getProducts().size());
                        Optional<ButtonType> alertResponse =alert.showAndWait();
                        if (alertResponse.get() == ButtonType.OK){
                            currentUser.clearList();
                            txtTot.setText(String.format("2.f",currentUser.getTotal()));
                        }

                    }
                } );
        }
        });


    }

    private void instances() {
    taskJSON = new Task<List<Product>>() {
        @Override
        protected List<Product> call() throws Exception {
            Gson gson = new Gson();
            try{
                String URL = "https://dummyjson.com/products";
                HttpClient client =HttpClient.newHttpClient();
                HttpRequest request = new HttpRequest().newBuilder().uri(URI.create(URL)).GET().build();
                HttpResponse<String> response = client.send(request,HttpResponse.BodyHandlers.ofString());
                String body = response.body();
                System.out.println(body);
                ResponseProduct responseProduct = gson.fromJson(body,ResponseProduct.class);
                return responseProduct.getProducts();



            } catch (RuntimeException e) {
                throw new RuntimeException(e);
            }
            return new  ArrayList<Product>();
        }

    };

    }

    private void initGUI() {
        Thread thread =new Thread(taskJSON);
        thread.setDaemon(true);
        thread.start();
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("title"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        taskJSON.setOnSucceeded(new EventHandler<WorkerStateEvent>() {
            @Override
            public void handle(WorkerStateEvent workerStateEvent) {
                observableListProduct = FXCollections.observableArrayList(taskJSON.getValue());
                filteredListProduct = new FilteredList<>(observableListProduct);
                tableViewProducts.setItems(filteredListProduct);
            }
        });
    }





















}






