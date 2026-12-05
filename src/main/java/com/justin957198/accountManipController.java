package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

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
    private boolean delFormRevealed = false;

    @FXML 
    Button homeBtn, userInfoBtn, transBtn, logoutBtn, openAccBtn, closeAccBtn, accSubmitBtn, deleteBtn;

    @FXML 
    Label errorField, confirmationField, formTitle, minLabel, overLabel, trasferLabel, deleteAccLabel;

    @FXML 
    RadioButton checkingRadio, savingsRadio;

    @FXML 
    TextField minInput, transInput, deleteAccField;

    @FXML 
    ChoiceBox<String> overChoice;

    @FXML 
    ListView<String> accView;

    @FXML 
    Rectangle formBorder, formBackground, deleteBox;



    @FXML 
    public void importData(BankUser user, List<UserAccount> accounts) {
        this.user = user;
        this.accounts = accounts;
        accTypeChoice = new ToggleGroup();
        checkingRadio.setToggleGroup(accTypeChoice);
        savingsRadio.setToggleGroup(accTypeChoice);
        overChoice.getItems().add("NO");
        overChoice.getItems().add("YES");
        this.accNumbers = new ArrayList<>();
        for(UserAccount a : accounts) {
            accNumbers.add(a.getAccNumber());
        }
        try {
            accView.setItems(FXCollections.observableList(DatabaseQueries.getAccounts(user.getCustPin()).stream().map(Object::toString).collect(Collectors.toList())));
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
    public void revealAccDelMenu(ActionEvent even) {
        if(!delFormRevealed) {
            deleteBox.setOpacity(1);
            deleteAccLabel.setOpacity(1);
            deleteAccField.setOpacity(1);
            deleteAccField.setDisable(false);
            deleteBtn.setOpacity(1);
            deleteBtn.setDisable(false);
            delFormRevealed = true;
        } else {
            deleteBox.setOpacity(0);
            deleteAccLabel.setOpacity(0);
            deleteAccField.setOpacity(0);
            deleteAccField.setDisable(true);
            deleteBtn.setOpacity(0);
            deleteBtn.setDisable(true);
            delFormRevealed = false;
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
                accView.getItems().setAll(FXCollections.observableList(DatabaseQueries.getAccounts(user.getCustPin()).stream().map(Object::toString).collect(Collectors.toList())));
                if(message.contains("Error")) {
                    errorField.setText(message);
                    return "";
                } else {
                    confirmationField.setText(message);
                    revealAccMenu(event);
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
    public void closeAccount(ActionEvent event) {

        try {
            String message = DatabaseQueries.closeAccount(deleteAccField.getText());
            confirmationField.setText(message);
            accView.getItems().setAll(FXCollections.observableList(DatabaseQueries.getAccounts(user.getCustPin()).stream().map(Object::toString).collect(Collectors.toList())));
            revealAccDelMenu(event);
        } catch (SQLException e) {
            errorField.setText("Error in deleting data");
            e.printStackTrace();
        } catch (IOException e) {
            errorField.setText("Error in establishing connection");
            e.printStackTrace();
        }
    }

    @FXML 
    public void goToHistory(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("historyViewerWindow.fxml"));
            Parent root = loader.load();

            historyViewerController historyViwer = loader.getController();

            historyViwer.importAccNumbersAndBills(accNumbers, user, accounts);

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
    public void goToHome(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("homeWindow.fxml"));
            Parent root = loader.load();

            homeController home = loader.getController();

            try {
                home.setAccountFields(DatabaseQueries.getAccounts(user.getCustPin()), user);
            } catch (SQLException e) {
                errorField.setText("Error in retriving new data");
                e.printStackTrace();
            }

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
            frontPage.outgoingMessage("Successfully Logged Out");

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
