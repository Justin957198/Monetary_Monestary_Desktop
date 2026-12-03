package com.justin957198;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.Bill;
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
    private double loss = 0;

    @FXML 
    Label errorField, errorFieldBill, deductionLabel;

    @FXML 
    Button homeBtn, userInfoBtn, openAccBtn, logoutBtn, sortTransBtn;

    @FXML 
    private ListView<String> transactionList, billView;

    @FXML 
    ChoiceBox<String> sortChoice;


    @FXML 
    public void importAccNumbersAndBills(List<String> accountNumbers, BankUser user, List<UserAccount> accounts) {
        this.accNumbers = accountNumbers;
        this.user = user;
        this.accounts = accounts;
        sortChoice.getItems().addAll("Date", "Amount", "Type");
        try {
            List<Double> totalDeduction = DatabaseQueries.getAllBills(user.getCustPin()).stream().map(Bill::getAmountDue).toList();
            for(double loss : totalDeduction) {
                this.loss += loss;
            }
            deductionLabel.setText("Total Loss: $ " + loss);
            transactionList.setItems(FXCollections.observableList(DatabaseQueries.getAllTransactions(accountNumbers).stream().map(Object::toString).toList()));
            billView.setItems(FXCollections.observableList(DatabaseQueries.getAllBills(user.getCustPin()).stream().map(Object::toString).toList()));
        } catch (IOException e) {
            errorField.setText("Error cannot establish connection");
        } catch (SQLException e) {
            errorField.setText("Error in formatting data");
        }
    }

    @FXML 
    public void sortTransactions(ActionEvent event) {
        if(sortChoice.getValue() == null) {
            errorField.setText("Please pick a sorting option");
        }
        try {
        switch (sortChoice.getValue()) {
                case "Date" ->{
                    transactionList.setItems(FXCollections.observableList(DatabaseQueries.getAllTransactions(accNumbers).stream().sorted(Comparator.comparing(Transaction -> Transaction.getDateTime())).map(Object::toString).toList()));
                    break;
                }
                case "Amount" ->{
                    transactionList.setItems(FXCollections.observableList(DatabaseQueries.getAllTransactions(accNumbers).stream().sorted(Comparator.comparingDouble(Transaction -> Transaction.getMoney())).map(Object::toString).toList()));
                    break;
                }
                case "Type" ->{
                    transactionList.setItems(FXCollections.observableList(DatabaseQueries.getAllTransactions(accNumbers).stream().sorted(Comparator.comparing(Transaction -> Transaction.getType())).map(Object::toString).toList()));
                    break;
                }
            }
        } catch (IOException e) {
            errorField.setText("Error in creating connection");
        } catch (SQLException e) {
            errorField.setText("Error in retriving / formatting data");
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

    @FXML 
    public void goToAccManip(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("accountManipWindow.fxml"));
            Parent root = loader.load();

            accountManipController accManip = loader.getController();

            accManip.importData(user, accounts);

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
    public void logout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("frontWindow.fxml"));
            Parent root = loader.load();

            frontController frontPage = loader.getController();

            user = null;
            accounts.clear();
            frontPage.outgoingMessege("Successfully Logged Out");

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
