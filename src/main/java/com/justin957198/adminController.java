package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.stream.Collectors;

import com.justin957198.DatabaseManager.DatabaseQueries;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class adminController {

    private Stage stage;
    private Scene scene;

    @FXML 
    Label errorField, adminLabel, confirmationLabel;

    @FXML 
    Button signOutBtn, unlockBtn;

    @FXML 
    TextField userPinField;

    @FXML 
    ListView<String> userList;

















    public void setAdminInfo(String[] adminInfo) {
        this.adminLabel.setText("Current Admin: " + adminInfo[0]);
        try {
            userList.setItems(FXCollections.observableList(DatabaseQueries.getAllUsers().stream().map(Object::toString).collect(Collectors.toList())));
        } catch (IOException e) {
            errorField.setText("Cannot establish connection");
            e.printStackTrace();
        } catch (SQLException e) {
            errorField.setText("Cannot connect to database");
            e.printStackTrace();
        }
    }

    @FXML 
    public void unlockUser(ActionEvent event) {
        try {
            confirmationLabel.setText(DatabaseQueries.unlockUserAccount(Integer.parseInt(userPinField.getText())));
            userList.setItems(FXCollections.observableList(DatabaseQueries.getAllUsers().stream().map(Object::toString).collect(Collectors.toList())));
        } catch (NumberFormatException e) {
            errorField.setText("User pin must be a number");
            e.printStackTrace();
        } catch (IOException e) {
            errorField.setText("Cannot establish connection");
            e.printStackTrace();
        } catch (SQLException e) {
            errorField.setText("Cannot connect to database");
            e.printStackTrace();
        }
    }

    @FXML 
    public void deleteUser(ActionEvent event) {

    }

    @FXML 
    public void logout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("frontWindow.fxml"));
            Parent root = loader.load();

            frontController frontPage = loader.getController();

            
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
