package com.justin957198;

import com.justin957198.DatabaseManager.DatabaseQueries;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class frontController {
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

    @FXML
    private void getLoginForm(ActionEvent event) {
        if(!lofinFormShown) {
            LoginBase.setOpacity(1);
            LoginLabel.setOpacity(1);
            LoginUsernameField.setOpacity(1);
            LoginUsernameField.setEditable(true);
            LoginPasswordField.setOpacity(1);
            LoginPasswordField.setEditable(true);
            SubmitLoginBtn.setOpacity(1);
            lofinFormShown = true;
        } else {
            LoginBase.setOpacity(0);
            LoginLabel.setOpacity(0);
            LoginUsernameField.setOpacity(0);
            LoginUsernameField.setEditable(false);
            LoginUsernameField.clear();
            LoginPasswordField.setOpacity(0);
            LoginPasswordField.setEditable(false);
            LoginPasswordField.clear();
            SubmitLoginBtn.setOpacity(0);
            lofinFormShown = false;
        }
    }

    @FXML
    public void login(ActionEvent event) {
        DatabaseQueries db = new DatabaseQueries();
        if(LoginPasswordField.getText().isBlank() || LoginUsernameField.getText().isBlank()) {
            errorField.setText("Please fill out Login");
        } else {
            db.loginRequest(LoginUsernameField.getText(), LoginPasswordField.getText());
        }
    }
}
