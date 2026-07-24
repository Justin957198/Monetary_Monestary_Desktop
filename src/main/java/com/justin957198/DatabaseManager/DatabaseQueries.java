package com.justin957198.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.justin957198.Entities.BankUser;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class DatabaseQueries {

    private Connection conn;
    private BankUser user;

    public String[] loginRequest(String username, String password) {
        String query = "SELECT * FROM customers WHERE Cust_User = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            return new String[]{"Cannot Connect"};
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
                    }
                    dbResult.close();
                    pstm.close();
                    conn.close();

                }
            } catch(SQLException e) {
                e.printStackTrace();
                return new String[]{"Connection Error"};
            }
        }
        return new String[]{"ERROR"};
    }

    public BankUser retriveUser() {
        return this.user;
    }
    
}
