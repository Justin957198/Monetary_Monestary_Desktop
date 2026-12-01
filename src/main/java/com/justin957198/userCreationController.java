package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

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
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class userCreationController {
    private Stage stage;
    private Scene scene;
    private ToggleGroup genderGroup = new ToggleGroup();

    @FXML 
    AnchorPane creationWindow;

    @FXML 
    Label errorField, confirmationField;

    @FXML 
    Button backBtn, createBtn, clearBtn, createAndLoginBtn, highlightBtn;

    @FXML 
    TextField firstNameInput, middleNameInput, lastNameInput, addressInput, phoneInput, birthdayInput, identityInput, usernameInput, emailInput, enterPasswordInput, repeatPasswordInput;

    @FXML 
    RadioButton maleBtn, femaleBtn;





    @FXML 
    public String submitInformation(ActionEvent event) {
        maleBtn.setToggleGroup(genderGroup);
        femaleBtn.setToggleGroup(genderGroup);
        Toggle selectedGender = genderGroup.getSelectedToggle();
        String gender = "";
        if(selectedGender != null) {
            RadioButton selected = (RadioButton) selectedGender;
            gender = selected.getText();
        } else {
            gender = "Unspecified";
        }
        TextField[] inputArray = {firstNameInput, middleNameInput, lastNameInput, addressInput, phoneInput, birthdayInput, identityInput, usernameInput, emailInput, enterPasswordInput, repeatPasswordInput};
        for(int i = 0; i < inputArray.length; i++) {
            if(inputArray[i].getText().isEmpty()) {
                errorField.setText("Error not all required fields filled");
            } else {
                String fullName = firstNameInput.getText() + " " + middleNameInput.getText() + " " + lastNameInput.getText();
                String userAddress = addressInput.getText();
                String phone = phoneInput.getText();
                String birthday = birthdayInput.getText();
                String idToken = identityInput.getText();
                String[] infoArray = {fullName, userAddress, phone, birthday, idToken, gender};
                Boolean clear = checkInfo(infoArray);
                if(clear) {
                    String username = usernameInput.getText();
                    String email = emailInput.getText();
                    String password = enterPasswordInput.getText();
                    String repeatPassword = repeatPasswordInput.getText();
                    if(repeatPassword.equals(password)) {
                        try {
                            if(DatabaseQueries.checkUsername(username)){
                                errorField.setText("Username already taken");
                                return "";
                            }
                            String response = DatabaseQueries.createUser(infoArray, username, password, email);
                        if(!response.contains("Error")) {
                            confirmationField.setText("User created successfully");
                        } else {
                            errorField.setText("Error in creating account " + response);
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

    @FXML 
    public void createAndSignIn(ActionEvent event) {
        submitInformation(event);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("homeWindow.fxml"));
            Parent root = loader.load();

            homeController home = loader.getController();
            ArrayList<Object> gottenUser = DatabaseQueries.loginRequest(usernameInput.getText(), repeatPasswordInput.getText());
            BankUser user = (BankUser) gottenUser.get(0);
            home.setAccountFields(DatabaseQueries.getAccounts(user.getCustPin()), user);

            stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
                    
        } catch (IOException e) {
            errorField.setText("Error in switching window");
            e.printStackTrace();
        } catch (NullPointerException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (SQLException e) {
            errorField.setText("Error in retriving Data");
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
    }

    public Boolean checkInfo(String[] info) {
        int points = 0;
        String longError = "";
        if(!info[0].matches(".*\\d.*")) {
            points++;
        } else  {
            longError = "Error cannot have numbers in name| ";
        }
        String[] addressArray = info[1].split(" ");
        if(addressArray.length >= 2) {
            points++;
        } else {
            longError += "Error invalid address| ";
        }
        if(info[2].contains("-")) {
            String[] phoneArray = info[2].split("-");
            int phonePoints = 0;
            for(int i = 0; i < phoneArray.length; i++) {
                if(phoneArray[i].matches(".*\\d.*")) {
                    phonePoints++;
                }
            }
            if(phonePoints == 3) {
                points++;
            } else {
                longError += "Error in phone number format| ";
            }
        } else {
            longError += "Error in phone number format| ";
        }
        if(info[3].contains("/")) {
            String[] birthArray = info[3].split("/");
            if(birthArray.length < 3 || birthArray[0].length() != 2 || birthArray[1].length() != 2 || birthArray[2].length() != 4) {
                longError += "Error in birthday format| ";
            } else {
                try {
                    Double.parseDouble(birthArray[0]);
                    Double.parseDouble(birthArray[1]);
                    Double.parseDouble(birthArray[2]);
                    points++;
                } catch (NumberFormatException e) {
                    longError += "Error birthday must be numbers| ";
                }
            }
        }
        if(info[4].length() == 12) {
            char[] idArray = info[4].toCharArray();
            idLoop:
            for(char digit : idArray) {
                if(!Character.isDigit(digit)) {
                    break idLoop;
                }
                points++;
            }
            if(points > 4) points = 4;
        } else {
            longError = "Error id token not formatted correctly| ";
        }

        if(points == 4) {
            return true;
        }
        errorField.setText(longError);
        return false;
    }

    @FXML 
    public void clearFields(ActionEvent event) {
        for(Node node : creationWindow.getChildren()) {
            if(node instanceof TextInputControl textInput) {
                textInput.clear();
            }
        }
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
