package com.justin957198.DatabaseManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.UserAccount;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class DatabaseQueries {

    private Connection conn;
    private BankUser user;

    public String[] loginRequest(String username, String password) {
        String query = "SELECT * FROM customers WHERE Cust_User = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            return new String[]{"ERROR, Cannot Connect"};
        } else {
            try {
                PreparedStatement pstm = conn.prepareStatement(query);
                pstm.setString(1, username);
                //pstm.setString(2, BCrypt.withDefaults().hashToString(12, password.toCharArray()));
                ResultSet dbResult = pstm.executeQuery();
                while(dbResult.next()) {
                    String userString = dbResult.getNString("Cust_User");
                    BCrypt.Result verified = BCrypt.verifyer().verify(password.toCharArray(), dbResult.getString("Cust_Password"));
                    if(verified.verified) {
                        String userInfo = dbResult.getString("Cust_Information");
                        int pin = dbResult.getInt("Cust_Pin");
                        String status = dbResult.getString("Cust_Status");
                        String email = dbResult.getString("Cust_Email");
                        

                        user = new BankUser(userString, userInfo, pin, status, email);
                    } else {
                        return new String[]{"ERROR, Password Incorrect"};
                    }

                }
                dbResult.close();
                pstm.close();
                conn.close();
                return new String[]{"Login Successful"};
            } catch(SQLException e) {
                e.printStackTrace();
                return new String[]{"ERROR, Connection ERROR"};
            }
        }
        //return new String[]{"ERROR, Unknown Exception"};
    }

    public List<UserAccount> getAccounts() throws IOException, SQLException {
        String query = "SELECT * FROM accounts WHERE Cust_Pin = ?";
        List<UserAccount> gottenAccounts;
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot connect to database");
        } else {
            try{
                PreparedStatement pstm = conn.prepareStatement(query);
                pstm.setInt(1, user.getCustPin());
                ResultSet accounts = pstm.executeQuery();

                gottenAccounts = new ArrayList<>();
                while(accounts.next()) {
                    String accType = accounts.getString("Account_Type");
                    String accNumber = accounts.getString("Account_Number");
                    double accMoney = accounts.getDouble("Currency_Viewer");
                    String accConstraints = accounts.getString("Account_Information");

                    gottenAccounts.add(new UserAccount(accType, accNumber, accMoney, accConstraints));
                }
                accounts.close();
                pstm.close();
                conn.close();
            } catch(SQLException e) {
                throw new SQLException();
            }
        }

        return gottenAccounts;
    }

    public BankUser retriveUser() {
        return this.user;
    }

    public void setUser(BankUser user) {
        this.user = user;
    }
    
}
