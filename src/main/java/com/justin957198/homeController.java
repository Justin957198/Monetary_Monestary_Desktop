package com.justin957198;

import java.util.List;

import com.justin957198.Entities.UserAccount;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class homeController {

    @FXML
    private Label accTypeField1, accTypeField2, accTypeField3, accTypeField4, accTypeField5;
    
    @FXML
    Label accNumField1, accNumField2, accNumField3, accNumField4, accNumField5;

    @FXML
    Label accMonField1, accMonField2, accMonField3, accMonField4, accMonField5;

    @FXML
    Label accConstField1, accConstField2, accConstField3, accConstField4, accConstField5;

    @FXML
    public void setAccountFields(List<UserAccount> accounts) {
        accTypeField1.setText(accounts.get(0).getType());
    }
    
}
