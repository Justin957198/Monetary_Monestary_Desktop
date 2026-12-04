package com.justin957198;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.Transaction;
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
    private List<String> accNumbers;
    private boolean revealLockConfirmation = false;

    @FXML
    Label usernameField, nameField, emailAndAddress, userStatus, phoneAndDOB, errorField, confirmationLabel;

    @FXML 
    Button homeBtn, infoBtn, proBtn, stateBtn, lockBtn, subBtn, userInfoBtn, openAccBtn, transBtn, logoutBtn, yesLockAccount;

    @FXML 
    TextField infoInput;

    @FXML 
    ChoiceBox<String> infoChoice;





    public void importUser(BankUser user, List<UserAccount> accounts) {
        this.user = user;
        this.accounts = accounts;
        this.infoChoice.setItems(FXCollections.observableArrayList("Name", "Phone Number", "Address", "Email"));
        usernameField.setText(user.getUsername());
        this.accNumbers = new ArrayList<>();
        for(UserAccount acc : accounts) {
            accNumbers.add(acc.getAccNumber());
        }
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
    public void goToAccManip(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("accountManipWindow.fxml"));
            Parent root = loader.load();

            accountManipController accManip = loader.getController();

            accManip.importData(user, accounts);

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
    public void revealQuestion(ActionEvent event) {
        if(!revealLockConfirmation) {
            confirmationLabel.setVisible(true);
            yesLockAccount.setVisible(true);
            yesLockAccount.setDisable(false);
            yesLockAccount.setVisible(true);
            revealLockConfirmation = true;
        } else {
            confirmationLabel.setVisible(false);
            yesLockAccount.setVisible(false);
            yesLockAccount.setDisable(true);
            yesLockAccount.setVisible(false);
            revealLockConfirmation = false;
        }
    }

    @FXML
    public void lockAccount(ActionEvent event) {
        try {
            errorField.setText(DatabaseQueries.flagUser(user.getCustPin()));
        } catch (IOException e) {
            errorField.setText("Could not establish connection");
            e.printStackTrace();
        } catch (SQLException e) {
            errorField.setText("Error in retriving data");
            e.printStackTrace();
        }
    }

    @FXML 
    public String exportStatment(ActionEvent event) {
        try {
            List<String> allTransactions = DatabaseQueries.getAllTransactions(accNumbers).stream().sorted(Comparator.comparing(Transaction -> Transaction.getOrigin())).map(Object::toString).toList();
            BufferedWriter writer = new BufferedWriter(new FileWriter("Transactions_" + LocalDate.now() + ".txt"));
            for(String t : allTransactions) {
                writer.write(t);
                writer.newLine();
                writer.write("_______________");
                writer.newLine();
            }
            writer.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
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