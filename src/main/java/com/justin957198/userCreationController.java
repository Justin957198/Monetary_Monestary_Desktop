package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;

import com.justin957198.DatabaseManager.DatabaseQueries;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class userCreationController {
    private Stage stage;
    private Scene scene;

    @FXML 
    Label errorField;

    @FXML 
    Button backBtn, createBtn, clearBtn, createAndLoginBtn, highlightBtn;

    @FXML 
    TextField firstNameInput, middleNameInput, lastNameInput, addressInput, phoneInput, birthdayInput, identityInput, usernameInput, emailInput, enterPasswordInput, repeatPasswordInput;





    @FXML 
    public String submitInformation(ActionEvent event) {
        TextField[] inputArray = {firstNameInput, middleNameInput, lastNameInput, addressInput, phoneInput, birthdayInput, identityInput, usernameInput, emailInput, enterPasswordInput, repeatPasswordInput};
        for(int i = 0; i < inputArray.length; i++) {
            if(inputArray[i].getText().isEmpty()) {
                errorField.setText("Error not all required fields filled");
            } else {
                String fullName = firstNameInput.getText() + middleNameInput.getText() + lastNameInput.getText();
                String userAddress = addressInput.getText();
                String phone = phoneInput.getText();
                String birthday = birthdayInput.getText();
                String idToken = identityInput.getText();
                String[] infoArray = {fullName, userAddress, phone, birthday, idToken};
                Boolean clear = checkInfo(infoArray);
                if(clear) {
                    String username = usernameInput.getText();
                    String email = emailInput.getText();
                    String password = enterPasswordInput.getText();
                    String repeatPassword = repeatPasswordInput.getText();
                    if(repeatPassword.equals(password)) {
                        try {
                        String response = DatabaseQueries.createUser(infoArray, username, password, email);
                        if(!response.contains("ERROR")) {

                        } else {
                            
                        }
                        } catch (IOException e) {
                            errorField.setText("Error in Application");
                        } catch (SQLException e) {
                            errorField.setText("Error in writing data");
                        }

                    } else {
                        errorField.setText("Error passwords dont mach");
                        return "";
                    }
                } else {
                    errorField.setText("Error user infomation formatted incorrectly");
                    return "";
                }
            }
        }

        return "";
    }

    public Boolean checkInfo(String[] info) {

        return false;
    }

    @FXML 
    public void clearFields(ActionEvent event) {

    }

    @FXML 
    public void highlightFeilds() {
        
    }

    @FXML 
    public void backToFront(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("frontWindow.fxml"));
            Parent root = loader.load();

            frontController frontPage = loader.getController();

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
