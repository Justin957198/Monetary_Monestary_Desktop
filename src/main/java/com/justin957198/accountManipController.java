package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.TreeMap;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.UserAccount;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class accountManipController {

    private Stage stage;
    private Scene scene;
    private List<String>  accNumbers;
    private BankUser user;
    private List<UserAccount> accounts;
    private ToggleGroup accTypeChoice;
    private boolean formRevealed = false;

    @FXML 
    Button homeBtn, userInfoBtn, transBtn, lockBtn, logoutBtn, openAccBtn, closeAccBtn, editAccBtn, lockIndivAccBtn, accSubmitBtn;

    @FXML 
    Label errorField, confirmationField, formTitle, minLabel, overLabel, trasferLabel;

    @FXML 
    RadioButton checkingRadio, savingsRadio;

    @FXML 
    TextField minInput, transInput;

    @FXML 
    ChoiceBox<String> overChoice;

    @FXML 
    ListView<String> accView;

    @FXML 
    Rectangle formBorder, formBackground;



    @FXML 
    public void importData(BankUser user, List<UserAccount> accounts) {
        this.user = user;
        this.accounts = accounts;
        accTypeChoice = new ToggleGroup();
        checkingRadio.setToggleGroup(accTypeChoice);
        savingsRadio.setToggleGroup(accTypeChoice);
        overChoice.getItems().add("NO");
        overChoice.getItems().add("YES");
        try {
            accView.setItems(FXCollections.observableList(DatabaseQueries.getAccounts(user.getCustPin()).stream().map(Object::toString).toList()));
        } catch (IOException e) {
                errorField.setText("Error in connection");
        } catch (SQLException e) {
                errorField.setText("Error in retriving data");
        }
    }

    @FXML 
    public void revealAccMenu(ActionEvent event) {
        if(!formRevealed) {
            formBorder.setOpacity(1);
            formBackground.setOpacity(1);
            checkingRadio.setDisable(false);
            savingsRadio.setDisable(false);
            checkingRadio.setOpacity(1);
            savingsRadio.setOpacity(1);
            minLabel.setOpacity(1);
            trasferLabel.setOpacity(1);
            overLabel.setOpacity(1);
            minInput.setDisable(false);
            minInput.setOpacity(1);
            transInput.setDisable(false);
            transInput.setOpacity(1);
            overChoice.setOpacity(1);
            overChoice.setDisable(false);
            accSubmitBtn.setOpacity(1);
            accSubmitBtn.setDisable(false);
            formRevealed = true;
        } else {
            formBorder.setOpacity(0);
            formBackground.setOpacity(0);
            checkingRadio.setDisable(true);
            savingsRadio.setDisable(true);
            checkingRadio.setOpacity(0);
            savingsRadio.setOpacity(0);
            minLabel.setOpacity(0);
            trasferLabel.setOpacity(0);
            overLabel.setOpacity(0);
            minInput.setDisable(true);
            minInput.setOpacity(0);
            transInput.setDisable(true);
            transInput.setOpacity(0);
            overChoice.setOpacity(0);
            overChoice.setDisable(true);
            accSubmitBtn.setOpacity(0);
            accSubmitBtn.setDisable(true);
            formRevealed = false;
        }
    }

    @FXML 
    public String openAccount(ActionEvent event) {
        Toggle selectedType = accTypeChoice.getSelectedToggle();
        TreeMap<String, String> constraints = new TreeMap<>();
        String accountType = "";
        if(selectedType != null) {
            RadioButton selected = (RadioButton) selectedType;
            accountType = selected.getText();
        } else {
            errorField.setText("Error please select account type");
            return "";
        }
        if(minInput.getText().isBlank() || transInput.getText().isBlank() || overChoice.getValue().isBlank()) {
            errorField.setText("Please fill out account constraints");
            return "";
        } else {
            try {
                Double.parseDouble(minInput.getText());
                constraints.put("Minimum", minInput.getText());
                Double.parseDouble(transInput.getText());
                constraints.put("Transfer Limit", transInput.getText());
                constraints.put("Overdraft", overChoice.getValue());
            } catch (NumberFormatException e) {
                errorField.setText("Error account minimum or transfer limit must be a number");
                return "";
            }
            try {
                String message = DatabaseQueries.createCheckingOrSavingsAccount(accountType, user.getCustPin(), constraints);
//                accView.getItems().clear();
                accView.getItems().setAll(FXCollections.observableList(DatabaseQueries.getAccounts(user.getCustPin()).stream().map(Object::toString).toList()));
                if(message.contains("Error")) {
                    errorField.setText(message);
                    return "";
                } else {
                    confirmationField.setText(message);
                    return "";
                }
            } catch (IOException e) {
                errorField.setText("Error in connection");
                e.printStackTrace();
            } catch (SQLException e) {
                errorField.setText("Error in retriving data");
                e.printStackTrace();
            }
        }
        return "";
    }

    @FXML 
    public String closeAccount(ActionEvent event) {

        return "";
    }

    @FXML 
    public String manipAccount(ActionEvent event) {

        return "";
    }

    @FXML 
    public String lockAccount(ActionEvent event) {

        return "";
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
    
}
