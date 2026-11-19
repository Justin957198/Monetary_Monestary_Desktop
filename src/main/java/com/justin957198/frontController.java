package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class frontController {
    private Stage stage;
    private Scene scene;


    @FXML
    private Button LoginBtn;

    @FXML
    private Button RegUserBtn;

    @FXML
    private Button ExitBtn;

    private boolean lofinFormShown = false;
    
    @FXML
    private Rectangle LoginBase;
    
    @FXML
    private Label LoginLabel;

    @FXML
    private TextField LoginUsernameField;

    @FXML
    private TextField LoginPasswordField;

    @FXML
    private Button SubmitLoginBtn;

    @FXML
    private Label errorField;

    @FXML
    private void exitWindow(ActionEvent event) {
        Stage window = (Stage) ExitBtn.getScene().getWindow();
        window.close();
    }

    public void outgoingMessege(String message) {
        errorField.setText(message);
    }

    @FXML 
    public void goToCreation(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("userCreationWindow.fxml"));
            Parent root = loader.load();

            userCreationController register = loader.getController();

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
    private void getLoginForm(ActionEvent event) {
        if(!lofinFormShown) {
            LoginBase.setOpacity(1);
            LoginLabel.setOpacity(1);
            LoginUsernameField.setOpacity(1);
            LoginUsernameField.setEditable(true);
            LoginUsernameField.setDisable(false);
            LoginPasswordField.setOpacity(1);
            LoginPasswordField.setEditable(true);
            LoginPasswordField.setDisable(false);
            SubmitLoginBtn.setOpacity(1);
            lofinFormShown = true;
            SubmitLoginBtn.setDisable(false);
        } else {
            LoginBase.setOpacity(0);
            LoginLabel.setOpacity(0);
            LoginUsernameField.setOpacity(0);
            LoginUsernameField.setEditable(false);
            LoginUsernameField.setDisable(true);
            LoginUsernameField.clear();
            LoginPasswordField.setOpacity(0);
            LoginPasswordField.setEditable(false);
            LoginPasswordField.setDisable(true);
            LoginPasswordField.clear();
            SubmitLoginBtn.setOpacity(0);
            lofinFormShown = false;
            SubmitLoginBtn.setDisable(true);
        }
    }

    @FXML
    public void login(ActionEvent event) {
        if(LoginPasswordField.getText().isBlank() || LoginUsernameField.getText().isBlank()) {
            errorField.setText("Please fill out Login");
        } else {
            BankUser user = null;
            try {
                user = DatabaseQueries.loginRequest(LoginUsernameField.getText(), LoginPasswordField.getText());
            } catch (IOException e) {
                errorField.setText("Could not establish connection");
            } catch (SQLException e) {
                errorField.setText("Error in retriving data");
            } catch (Exception e) {
                errorField.setText("An Error has occured");
            }
            if(user == null) {
                errorField.setText("User could not be found");
            } else {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("homeWindow.fxml"));
                    Parent root = loader.load();

                    homeController home = loader.getController();

                    home.setAccountFields(DatabaseQueries.getAccounts(user.getCustPin()), user);

                    stage = (Stage)((Node)event.getSource()).getScene().getWindow();
                    scene = new Scene(root);
                    stage.setScene(scene);
                    stage.show();
                    
                } catch (IOException e) {
                    errorField.setText("Error in switching window");
                    e.printStackTrace();
                } catch (SQLException e) {
                    errorField.setText("Error in retriving data");
                    e.printStackTrace();
                }
            }
        }
    }
}
