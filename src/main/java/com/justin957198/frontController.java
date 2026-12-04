package com.justin957198;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.DatabaseManager.databaseStartup;
import com.justin957198.Entities.BankUser;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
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
    private Button ExitBtn, databaseSetupBtn, createDB;

    private boolean lofinFormShown = false;
    private boolean databaseFormShown = false;
    
    @FXML
    private Rectangle LoginBase, dataFormBox;
    
    @FXML
    private Label LoginLabel, dataFormTitle, urlLabel, userLabel, passLabel;

    @FXML
    private TextField LoginUsernameField;

    @FXML
    private TextField LoginPasswordField;

    @FXML 
    private TextField urlField, userField, passwordField;

    @FXML
    private Button SubmitLoginBtn, testConnectBtn;

    @FXML
    private Label errorField;

    @FXML 
    CheckBox adminCheck;

    @FXML
    private void exitWindow(ActionEvent event) {
        Stage window = (Stage) ExitBtn.getScene().getWindow();
        window.close();
    }

    public void outgoingMessege(String message) {
        errorField.setText(message);
    }

    @FXML 
    public void setUpDatabase(ActionEvent event) {
        TextField[] inputs ={urlField, userField, passwordField};
        for(TextField input : inputs) {
            if(input.getText().isBlank()) {
                errorField.setText("Please fill in all database fields url, user, password");
                return;
            }
        }
/* 
        String file = "mm_desktop/db_credentials.txt";
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("DATABASE_URL=" + urlField.getText());
            writer.newLine();
            writer.write("DATABASE_USER=" + userField.getText());
            writer.newLine();
            writer.write("DATABASE_PASS=" + passwordField.getText());
            writer.newLine();
        } catch (IOException e) {
            errorField.setText("Error in writing to file");
            return;
        }
*/
        try {
            databaseStartup.migrate(urlField.getText(), userField.getText(), passwordField.getText());
            DatabaseQueries.createDatabase();
            DatabaseQueries.createAdmin();
        } catch (SQLException e) {
            errorField.setText("Error in database instructions");
            e.printStackTrace();
        } catch (IOException e) {
            errorField.setText("Error in reading file");
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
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
            adminCheck.setDisable(false);
            adminCheck.setOpacity(1);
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
            adminCheck.setDisable(true);
            adminCheck.setOpacity(0);
        }
    }

    @FXML 
    public void getDatabaseForm() {
        if(!databaseFormShown) {
            dataFormBox.setOpacity(1);
            dataFormTitle.setOpacity(1);
            urlLabel.setOpacity(1);
            userLabel.setOpacity(1);
            passLabel.setOpacity(1);
            urlField.setDisable(false);
            urlField.setOpacity(1);
            userField.setDisable(false);
            userField.setOpacity(1);
            passwordField.setDisable(false);
            passwordField.setOpacity(1);
            testConnectBtn.setDisable(false);
            testConnectBtn.setOpacity(1);
            createDB.setDisable(false);
            createDB.setOpacity(1);
            databaseFormShown = true;
        } else {
            dataFormBox.setOpacity(0);
            dataFormTitle.setOpacity(0);
            urlLabel.setOpacity(0);
            userLabel.setOpacity(0);
            passLabel.setOpacity(0);
            urlField.setDisable(true);
            urlField.setOpacity(0);
            userField.setDisable(true);
            userField.setOpacity(-0);
            passwordField.setDisable(true);
            passwordField.setOpacity(0);
            testConnectBtn.setDisable(true);
            testConnectBtn.setOpacity(0);
            createDB.setDisable(true);
            createDB.setOpacity(0);
            databaseFormShown = false;
        }
    }

    @FXML
    public void login(ActionEvent event) {
        if(adminCheck.isSelected()) {
            if(LoginPasswordField.getText().isBlank()) {
                errorField.setText("Please fill out password with admin pin");
            }
            try {
                int numberPassword = Integer.parseInt(LoginPasswordField.getText());
                String[] admin = DatabaseQueries.loginAdmin(numberPassword);
                if(!admin[0].isBlank()) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("adminWindow.fxml"));
                        Parent root = loader.load();

                        adminController control = loader.getController();
                        control.setAdminInfo(admin);

                        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
                        scene = new Scene(root);
                        stage.setScene(scene);
                        stage.show();
                }
            } catch (IOException e) {
                e.printStackTrace();
                errorField.setText("Could not establish connection");
            } catch (SQLException e) {
                e.printStackTrace();
                errorField.setText("Error in retriving data");
            } catch (NumberFormatException e) {
                e.printStackTrace();
                errorField.setText("Admin password is a 4 digit pin");
            }
        }
        ArrayList<Object> userAndMessage = null;
        if(LoginPasswordField.getText().isBlank() || LoginUsernameField.getText().isBlank()) {
            errorField.setText("Please fill out Login");
        } else {
            BankUser user = null;
            try {
                userAndMessage = DatabaseQueries.loginRequest(LoginUsernameField.getText(), LoginPasswordField.getText());
                user = (BankUser) userAndMessage.get(0);
                if(user == null) {
                    errorField.setText("User does not exist");
                    return;
                }
                if(DatabaseQueries.isUserLocked(user.getCustPin())) {
                    errorField.setText("Cannot login account is locked wait for administrator");
                    return;
                }
            } catch (IOException e) {
                errorField.setText("Could not establish connection");
            } catch (SQLException e) {
                errorField.setText("Error in retriving data");
            } catch (Exception e) {
                errorField.setText("An Error has occured");
            }
            if(userAndMessage.size() == 1) {
                errorField.setText(userAndMessage.get(0).toString());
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
