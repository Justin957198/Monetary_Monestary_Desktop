package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.UserAccount;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class userController {
    private BankUser user;
    private List<UserAccount> accounts;
    private Stage stage;
    private Scene scene;

    @FXML
    Label usernameField, nameField, emailAndAddress, userStatus, phoneAndDOB, errorField;

    @FXML 
    Button homeBtn, infoBtn, proBtn, stateBtn, lockBtn, subBtn;

    @FXML 
    TextField infoInput;

    @FXML 
    ChoiceBox<String> infoChoice;





    public void importUser(BankUser user, List<UserAccount> accounts) {
        this.user = user;
        this.accounts = accounts;
        this.infoChoice.setItems(FXCollections.observableArrayList("Name", "Phone Number", "Address", "Email"));
        usernameField.setText(user.getUsername());
        nameField.setText("Full name: " + user.getInfo()[0]);
        emailAndAddress.setText("User email: " + user.getEmail() + " / User address: " + user.getInfo()[3]);
        userStatus.setText("...");
        phoneAndDOB.setText("User phone: " + user.getInfo()[1] + " / Date of birth: " + user.getInfo()[4]);
    }

    @FXML
    public void goHome(ActionEvent event) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("homeWindow.fxml"));
        try {
            Parent root = loader.load();

            homeController home = loader.getController();

            home.setAccountFields(this.accounts, user);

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
    public String editInformation(ActionEvent event) {
        String choice = "";
        String input = infoInput.getText();
        if(this.infoChoice.getSelectionModel().getSelectedItem() == null) {
            errorField.setText("Please select a field to change.");
            return "";
        } else if(input == null || input.isBlank()) {
            errorField.setText("Please provide a valid replacement");
            return "";
        } else {
            choice = infoChoice.getValue();
            try {
                String message = DatabaseQueries.editUserInformation(input, choice, user.getCustPin());
                if(message.contains("Successfully")) {
                    importUser(DatabaseQueries.refreshRequest(user.getCustPin()), DatabaseQueries.getAccounts(user.getCustPin()));
                    errorField.setText(message);
                } else {
                    errorField.setText(message);
                }
            } catch (IOException e) {
                errorField.setText("Could not establish connection");
                e.printStackTrace();
                return "";
            } catch (SQLException e) {
                errorField.setText("Error in retriving data");
                e.printStackTrace();
                return "";
            }
        }
        return "";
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