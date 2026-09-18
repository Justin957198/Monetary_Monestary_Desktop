package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.UserAccount;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class homeController {

    private List<UserAccount> accounts;
    private BankUser user;
    private Stage stage;
    private Scene scene;

    @FXML
    Label errorField;

    @FXML
    private Label accTypeField1, accTypeField2, accTypeField3, accTypeField4, accTypeField5;
    
    @FXML
    Label accNumField1, accNumField2, accNumField3, accNumField4, accNumField5;

    @FXML
    Label accMonField1, accMonField2, accMonField3, accMonField4, accMonField5;

    @FXML
    Label accConstField1, accConstField2, accConstField3, accConstField4, accConstField5;

    @FXML
    Label welc_field;

    @FXML
    Button informationBTN, logoutBTN;

    @FXML
    public void setAccountFields(List<UserAccount> accounts, BankUser user) {
        int index = 0;
        this.accounts = accounts;
        this.user = user;
        welc_field.setText("Welcome " + user.getUsername());
        if(accounts.size() >= index+1) {
            accTypeField1.setText(accounts.get(index).getType());
            accNumField1.setText(accounts.get(index).getAccNumber());
            accMonField1.setText(String.valueOf(accounts.get(index).getCurrentFunds()) + " $");
            accConstField1.setText(accounts.get(index).getConstraints());
        } else {
            return;
        }
        index++;
        if(accounts.size() >= index+1) {
            accTypeField2.setText(accounts.get(index).getType());
            accNumField2.setText(accounts.get(index).getAccNumber());
            accMonField2.setText(String.valueOf(accounts.get(index).getCurrentFunds()) + " $");
            accConstField2.setText(accounts.get(index).getConstraints());
        } else {
            return;
        }
        index++;
        if(accounts.size() >= index+1) {
            accTypeField3.setText(accounts.get(index).getType());
            accNumField3.setText(accounts.get(index).getAccNumber());
            accMonField3.setText(String.valueOf(accounts.get(index).getCurrentFunds()) + " $");
            accConstField3.setText(accounts.get(index).getConstraints());
        }
        index++;
        if(accounts.size() >= index+1) {
            accTypeField4.setText(accounts.get(index).getType());
            accNumField4.setText(accounts.get(index).getAccNumber());
            accMonField4.setText(String.valueOf(accounts.get(index).getCurrentFunds()) + " $");
            accConstField4.setText(accounts.get(index).getConstraints());
        } else {
            return;
        }
        index++;
        if(accounts.size() >= index+1) {
            accTypeField5.setText(accounts.get(index).getType());
            accNumField5.setText(accounts.get(index).getAccNumber());
            accMonField5.setText(String.valueOf(accounts.get(index).getCurrentFunds()) + " $");
            accConstField5.setText(accounts.get(index).getConstraints());
        } else {
            return;
        }
    }

    @FXML
    public void goToUser(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("userWindow.fxml"));
            Parent root = loader.load();

            userController userPage = loader.getController();

            userPage.importUser(user);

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
