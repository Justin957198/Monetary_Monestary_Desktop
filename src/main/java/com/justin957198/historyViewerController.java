package com.justin957198;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.Transaction;
import com.justin957198.Entities.UserAccount;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class historyViewerController {

    private Stage stage;
    private Scene scene;
    private List<String>  accNumbers;
    private BankUser user;
    private List<UserAccount> accounts;

    @FXML 
    Label errorField, errorFieldBill;

    @FXML 
    Button homeBtn, userInfoBtn, openAccBtn;

    @FXML 
    private ListView<String> transactionList;

    @FXML 
    ChoiceBox<String> sortChoice;


    @FXML 
    public void importAccNumbersAndBills(List<String> accountNumbers, BankUser user, List<UserAccount> accounts) {
        this.accNumbers = accountNumbers;
        this.user = user;
        this.accounts = accounts;
        sortChoice.getItems().addAll("Date", "Amount", "Type");
        try {
            transactionList.setItems(FXCollections.observableList(DatabaseQueries.getAllTransactions(accountNumbers).stream().map(Object::toString).toList()));
        } catch (IOException e) {
            errorField.setText("Error cannot establish connection");
        } catch (SQLException e) {
            errorField.setText("Error in formatting data");
        }
    }

    @FXML
    public void goToHome(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("homeWindow.fxml"));
            Parent root = loader.load();

            homeController home = loader.getController();

            home.setAccountFields(accounts, user);

            stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
                    
        } catch (IOException e) {
                errorField.setText("Error in switching window");
                e.printStackTrace();
        }
    }

    @FXML
    public void goToUser(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("userWindow.fxml"));
            Parent root = loader.load();

            userController userPage = loader.getController();

            userPage.importUser(user, accounts);

            stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
                    
        } catch (IOException e) {
                errorField.setText("Error in switching window");
                e.printStackTrace();
        }
    }
    
}
