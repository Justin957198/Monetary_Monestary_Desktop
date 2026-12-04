package com.justin957198;

import java.io.IOException;
//import java.sql.Date;
import java.util.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.Bill;
import com.justin957198.Entities.UserAccount;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class homeController {

    private List<UserAccount> accounts;
    private List<String> accNumbers;
    private BankUser user;
    private Stage stage;
    private Scene scene;
    private ToggleGroup actionGroup;
    private boolean transferSelected = false;
    private boolean actionsRevealed = false;
    private boolean billFormRevealed = false;
    String action = null;
    int index = 0;

    @FXML
    Label errorField;

    @FXML 
    ListView<String> accDash;

    @FXML
    Label welc_field;

    @FXML 
    Label accChoiceLabel, accChoiceNum, accChoiceAmount, accChoiceConfirm;

    @FXML 
    Label destLabel;

    @FXML 
    Label billNameLabel, billDueLabel, billRepeatingLabel, billAmountLabel, accountNumLabel, docBillTitle;

    @FXML 
    ChoiceBox<String> accChoice, destChoice, billAccChoice;

    @FXML 
    TextField moneyInput, billNameInput, billAmountInput;

    @FXML 
    DatePicker billDateInput;

    @FXML 
    CheckBox isRepeating;

    @FXML
    Button informationBTN, logoutBTN, subAccBtn, transBtn, transaBtn, moveUpBtn, moveDownBtn, docBill, billSubBtn;

    @FXML 
    RadioButton withdrawChoice, depositChoice;

    @FXML 
    Rectangle innerActionBox, outerActionBox, innerBillBox;

    @FXML
    public void setAccountFields(List<UserAccount> accounts, BankUser user) {
        this.accounts = accounts;
        this.user = user;
        this.accNumbers = new ArrayList<>();
        actionGroup = new ToggleGroup();
        depositChoice.setToggleGroup(actionGroup);
        withdrawChoice.setToggleGroup(actionGroup);
        welc_field.setText("Welcome " + user.getUsername());
        for(UserAccount acc : accounts) {
            accNumbers.add(acc.getAccNumber());
        }
        try {
            accDash.setItems(FXCollections.observableList(DatabaseQueries.getAccounts(user.getCustPin()).stream().map(UserAccount::toStringLight).collect(Collectors.toList())));
            DatabaseQueries.getAccountLimits(accNumbers.get(0));
        } catch (IOException e) {
            errorField.setText("Error in connection");
            e.printStackTrace();
        } catch (SQLException e) {
            errorField.setText("Error in retriving data");
            e.printStackTrace();
        }

        accChoice.getItems().setAll(accNumbers);
        destChoice.getItems().setAll(accNumbers);
        billAccChoice.getItems().setAll(accNumbers);

    }

    @FXML 
    public void revealActionsMenu(ActionEvent event) {
        if(!actionsRevealed) {
            if(billFormRevealed) {
                revealBillForm(event);
            }
            outerActionBox.setOpacity(1);
            innerActionBox.setOpacity(1);
            accChoiceLabel.setOpacity(1);
            accChoiceNum.setOpacity(1);
            accChoiceAmount.setOpacity(1);
            accChoiceConfirm.setOpacity(1);
            depositChoice.setDisable(false);
            depositChoice.setOpacity(1);
            withdrawChoice.setDisable(false);
            withdrawChoice.setOpacity(1);
            accChoice.setDisable(false);
            accChoice.setOpacity(1);
            moneyInput.setDisable(false);
            moneyInput.setOpacity(1);
            subAccBtn.setDisable(false);
            subAccBtn.setOpacity(1);
            transBtn.setDisable(false);
            transBtn.setOpacity(1);
            actionsRevealed = true;
        } else {
            outerActionBox.setOpacity(0);
            innerActionBox.setOpacity(0);
            accChoiceLabel.setOpacity(0);
            accChoiceNum.setOpacity(0);
            accChoiceAmount.setOpacity(0);
            accChoiceConfirm.setOpacity(0);
            depositChoice.setDisable(true);
            depositChoice.setOpacity(0);
            withdrawChoice.setDisable(true);
            withdrawChoice.setOpacity(0);
            accChoice.setDisable(true);
            accChoice.setOpacity(0);
            moneyInput.setDisable(true);
            moneyInput.setOpacity(0);
            moneyInput.clear();
            subAccBtn.setDisable(true);
            subAccBtn.setOpacity(0);
            transBtn.setDisable(true);
            transBtn.setOpacity(0);
            destChoice.setOpacity(0);
            destChoice.setDisable(true);

            actionsRevealed = false;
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

    @FXML 
    public void revealDestAccountMenu(ActionEvent event) {
        if(!transferSelected) {
            destChoice.setOpacity(1);
            destLabel.setOpacity(1);
            destChoice.setDisable(false);
            transferSelected = true;
            this.action = "TRANSFER";
            if(actionGroup.getSelectedToggle() != null) {
                actionGroup.selectToggle(null);
            }
        } else {
            destChoice.setOpacity(0);
            destLabel.setOpacity(0);
            destChoice.setDisable(true);
            transferSelected = false;
            if(actionGroup.getSelectedToggle() != null) {
                actionGroup.selectToggle(null);
            }
        }
    }

    @FXML 
    public void revealBillForm(ActionEvent event) {
        if(!billFormRevealed) {
            actionsRevealed = true;
            revealActionsMenu(event);
            outerActionBox.setVisible(true);
            innerBillBox.setVisible(true);
            innerBillBox.setMouseTransparent(false);
            docBillTitle.setVisible(true);
            billNameLabel.setVisible(true);
            billDueLabel.setVisible(true);
            billRepeatingLabel.setVisible(true);
            billAmountLabel.setVisible(true);
            accountNumLabel.setVisible(true);
            billNameInput.setDisable(false);
            billNameInput.setVisible(true);
            billDateInput.setDisable(false);
            billDateInput.setVisible(true);
            isRepeating.setDisable(false);
            isRepeating.setVisible(true);
            billAmountInput.setDisable(false);
            billAmountInput.setVisible(true);
            billAccChoice.setDisable(false);
            billAccChoice.setVisible(true);
            billSubBtn.setDisable(false);
            billSubBtn.setVisible(true);
            billFormRevealed = true;
        } else {
            outerActionBox.setVisible(false);
            innerBillBox.setVisible(false);
            docBillTitle.setVisible(false);
            billNameLabel.setVisible(false);
            billDueLabel.setVisible(false);
            billRepeatingLabel.setVisible(false);
            billAmountLabel.setVisible(false);
            accountNumLabel.setVisible(false);
            billNameInput.setDisable(true);
            billNameInput.setVisible(false);
            billNameInput.clear();
            billDateInput.setDisable(true);
            billDateInput.setVisible(false);
            isRepeating.setDisable(true);
            isRepeating.setVisible(false);
            billAmountInput.setDisable(true);
            billAmountInput.setVisible(false);
            billAmountInput.clear();
            billAccChoice.setDisable(true);
            billAccChoice.setVisible(false);
            billSubBtn.setDisable(true);
            billSubBtn.setVisible(false);
            billFormRevealed = false;
        }
    }

    @FXML 
    public void documentBill(ActionEvent event) {
        TextField[] inputs = {billNameInput, billAmountInput};
        String billType = "";
        double amountDue = 0;
        String acc = "";
        for(TextField input : inputs) {
            if(input.getText().isBlank()) {
                errorField.setText("Please fill in all bill inputs");
                return;
            }
        }

        if(isRepeating.isSelected()) {
            billType = "REPEATING";
        } else {
            billType = "ONE-TIME";
        }

        Date billDate = Date.from(billDateInput.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
        if(!billAccChoice.getValue().isBlank()) {
            acc = billAccChoice.getValue();
        } else {
            errorField.setText("Please select an account to but the bill on");
        }

        try {
            amountDue = Double.parseDouble(billAmountInput.getText());
        } catch (NumberFormatException e) {
            errorField.setText("Bill amount is not a valid number");
        }

        try {
            DatabaseQueries.documentBill(new Bill(billNameInput.getText(), billDate, amountDue , billType, acc), user.getCustPin());
        } catch (IOException e) {
            errorField.setText("Error in connection");
            e.printStackTrace();
        } catch (SQLException e) {
            errorField.setText("Error in retriving data");
            e.printStackTrace();
        }

    }

    @FXML 
    public String accActionsForm(ActionEvent event) {
        String[] accs = {accChoice.getValue(), ""};
        Toggle selectedButton = actionGroup.getSelectedToggle();
        if(selectedButton != null) {
            RadioButton selected = (RadioButton) selectedButton;
            this.action = selected.getText();
        } else if(action.equals("TRANSFER") && accs.length > 0) {
            accs[1] = destChoice.getValue();
            if(accs[0].equals(accs[1])) {
                errorField.setText("Cannot transfer to the same account");
                return "";
            }
        } else {
            errorField.setText("Please select action");
        }

        try {
            String message = DatabaseQueries.manipCurrency(accs, Double.parseDouble(moneyInput.getText()), action);
            if(message.contains("Successfully")) {
                setAccountFields(DatabaseQueries.getAccounts(user.getCustPin()), DatabaseQueries.refreshRequest(user.getCustPin()));
                errorField.setText(message);
            } else {
                errorField.setText(message);
            }
        } catch (NumberFormatException e) {
            errorField.setText("Error money input invalid");
        } catch (IOException e) {
            errorField.setText("Error in connection");
        } catch (SQLException e) {
            errorField.setText("Error in retriving data");
        } catch (Exception e) {
            errorField.setText("Error has occured");
        }
        return "";
    }
    
    
}
