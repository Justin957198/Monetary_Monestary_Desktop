package com.justin957198;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.justin957198.DatabaseManager.DatabaseQueries;
import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.UserAccount;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class userController {
    private BankUser user;
    private List<UserAccount> accounts;
    private Stage stage;
    private Scene scene;

    @FXML
    Label nameField, emailAndAddress, userStatus, phoneAndDOB, errorField;















    public void importUser(BankUser user, List<UserAccount> accounts) {
        this.user = user;
        this.accounts = accounts;
        nameField.setText(user.getInfo()[0]);
        emailAndAddress.setText("User email: " + user.getEmail() + " / User address: " + user.getInfo()[3]);
        userStatus.setText("...");
        phoneAndDOB.setText("User phone: " + user.getInfo()[1] + " / Date of birth: " + user.getInfo()[4]);
    }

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

}