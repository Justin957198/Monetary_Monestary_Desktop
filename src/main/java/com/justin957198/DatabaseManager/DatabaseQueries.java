package com.justin957198.DatabaseManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

import com.justin957198.Entities.BankUser;
import com.justin957198.Entities.Bill;
import com.justin957198.Entities.Transaction;
import com.justin957198.Entities.UserAccount;

import at.favre.lib.crypto.bcrypt.BCrypt;

// This class hoids all the database queries for retriving information / accounts / users / etc, all will be PreparedStatments due to user input, every connection should be closed after.
public abstract class DatabaseQueries {

    private static Connection conn;
    static Random ran = new Random();

    public static String createDatabase() throws SQLException, IOException {
        String database = "CREATE DATABASE IF NOT EXISTS bank_db";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                //conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(database);
                boolean successful = pstmt.execute();
                if(successful) {
                    return "Database created successfully";
                } else {
                    return "Database not created";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            }
        }
    }

    public static void createAdmin() throws IOException, SQLException {
        boolean adminExists = false;
        String checkAdminExists = "SELECT Admin_User FROM admin_table";
        String adminQuery = "INSERT INTO admin_table (Admin_User, Admin_Pin, Admin_Date) VALUES ('Admin', 8888, '" + LocalDate.now() + "')";
        Connection conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            conn.setCatalog("bank_db");
            try (PreparedStatement pstmt = conn.prepareStatement(checkAdminExists)) {
                ResultSet adminsNames = pstmt.executeQuery();
                while (adminsNames.next()) {
                    if(adminsNames.getString("Admin_User").equals("Admin")) {
                        adminExists = true;
                    }
                }
                if(adminExists) {
                    return;
                }
                pstmt.execute(adminQuery);

            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            }
        }
    }

    public static ArrayList<Object> loginRequest(String username, String password) throws IOException, Exception, SQLException, NullPointerException {
        String query = "SELECT * FROM customers WHERE Cust_User = ?";
        ArrayList<Object> userAndMessage = new ArrayList<>();
        conn = SourceConnection.getConnection();
        BankUser user = null;
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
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
                        userAndMessage.add("User password incorrect");
                        return userAndMessage;
                    }

                }
                dbResult.close();
                pstm.close();
                conn.close();
                userAndMessage.add(user);
                userAndMessage.add("User successfully logged in");
                return userAndMessage;
            } catch(SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            } catch(NullPointerException e) {
                e.printStackTrace();
                throw new NullPointerException("Not all fields filled");
            }
        }
        //return new String[]{"ERROR, Unknown Exception"};
    }

    public static String[] loginAdmin(int adminPin) throws IOException, SQLException {
        String[] adminInfo = new String[3];
        String adminUser = "";
        int pin = 0;
        Date adminCreationDate = null;
        String getAdmin = "SELECT * FROM admin_table WHERE Admin_Pin = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            conn.setCatalog("bank_db");
            try (PreparedStatement pstmt = conn.prepareStatement(getAdmin)) {
                pstmt.setInt(1, adminPin);
                ResultSet admin = pstmt.executeQuery();
                while (admin.next()) {
                    adminUser = admin.getString("Admin_User");
                    pin = admin.getInt("Admin_Pin");
                    adminCreationDate = admin.getDate("Admin_Date");
                }
                adminInfo[0] = adminUser;
                adminInfo[1] = String.valueOf(pin);
                adminInfo[2] = String.valueOf(adminCreationDate);
                return adminInfo;
            } catch(SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            }
        }
    }

    public static String unlockUserAccount(int userPin) throws IOException, SQLException {
        String lockAccount = "UPDATE customers SET Cust_Status = 'UNLOCKED' WHERE Cust_Pin = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(lockAccount);
                pstmt.setInt(1, userPin);
                pstmt.execute();
                pstmt.close();
                conn.close();
                return "User account Unlocked";
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    // A method for fetching user records within the app after a login
    public static BankUser refreshRequest(int pin) throws IOException, SQLException {
        String sqlQuery = "SELECT * FROM customers WHERE Cust_Pin = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                String userString = "";
                String userInfo = "";
                String status = "";
                String email = "";
                PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                pstmt.setInt(1, pin);
                ResultSet rs = pstmt.executeQuery();
                while(rs.next()) {
                    userString = rs.getString("Cust_User");
                    userInfo = rs.getString("Cust_Information");
                    status = rs.getString("Cust_Status");
                    email = rs.getString("Cust_Email");
                }
                rs.close();
                pstmt.close();
                conn.close();
                return new BankUser(userString, userInfo, pin, status, email);
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            }
        }
    }

    public static Boolean checkUsername(String newUsername) throws IOException, SQLException {
        String query = "SELECT Cust_User FROM customers";
        Boolean isUsed = false;
        List<String> usedUsernames = new ArrayList<>();
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                ResultSet usernames = pstmt.executeQuery();
                while(usernames.next()) {
                    usedUsernames.add(usernames.getString(1));
                }
                for(String users : usedUsernames) {
                    if(users.equals(newUsername)) {
                        isUsed = true;
                    } else {
                        usernames.close();
                        pstmt.close();
                        conn.close();
                        return isUsed;
                    }
                }
                usernames.close();
                pstmt.close();
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            }
        }

        return isUsed;
    }

    public static Boolean checkUserPin(int newPin, String table) throws IOException, SQLException {
        String query = "SELECT Cust_Pin FROM " + table + "";
        Boolean isUsed = false;
        List<Integer> usedPins = new ArrayList<>();
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                ResultSet pins = pstmt.executeQuery();
                while(pins.next()) {
                    usedPins.add(pins.getInt(1));
                }
                for(int pin : usedPins) {
                    if(pin == newPin) {
                        isUsed = true;
                    } else {
                        pins.close();
                        pstmt.close();
                        conn.close();
                        return isUsed;
                    }
                }
                pins.close();
                pstmt.close();
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in retriving data");
            }
        }

        return isUsed;
    }

    public static String createCheckingOrSavingsAccount(String accType, int custPin, TreeMap<String, String> constraints) throws IOException, SQLException {
        LocalDate creationDate = LocalDate.now();
        String completeAccountNumber = "";
        Boolean pinGenerated = false;
        int newAccPin = 0;
        do {
            int firstHalfNumber = ran.nextInt(999999);
            int secondHalfNumber = ran.nextInt(999999);
            completeAccountNumber = Integer.toString(firstHalfNumber) + Integer.toString(secondHalfNumber);
        } while(completeAccountNumber.length() < 12);
        while(!pinGenerated) {
            newAccPin = ran.nextInt(1000 ,9999);
            if(DatabaseQueries.checkUserPin(newAccPin, "accounts")) {

            } else {
                pinGenerated = true;
            }
        }
        String query = "INSERT INTO accounts (Account_Type, Cust_Pin, Account_Number, Routing_Number, Currency_Viewer, Account_Pin, Account_Information, Account_Status, Account_Creation_Date) VALUES (?, ?, ?, '763495627', 0.00, ?, (JSON_OBJECT('Minimum', ?, 'Overdraft', ?, 'Transfer_Limit', ? )), 'UNLOCKED','" + creationDate + "')";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, accType);
                pstmt.setInt(2, custPin);
                pstmt.setString(3, completeAccountNumber);
                pstmt.setInt(4, newAccPin);
                pstmt.setDouble(5, Double.parseDouble(constraints.get("Minimum")));
                pstmt.setString(6, constraints.get("Overdraft"));
                pstmt.setDouble(7, Double.parseDouble(constraints.get("Transfer Limit")));
                int completed = pstmt.executeUpdate();
                pstmt.close();
                conn.close();
                if(completed > 0) {
                    return "Successfully opened account " + accType + " with account number " + completeAccountNumber;
                } else {
                    return "Error in creation account";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException();
            }
        }
    }

    public static String closeAccount(String accNumber) throws SQLException {
        String deleteQuery = "DELETE FROM accounts WHERE Account_Number = ?";
        try {
            if(getAccount(accNumber) > 0) {
                return "Error cannot delete account " + accNumber + " with funds still inside";
            }
            conn = SourceConnection.getConnection();
            if(conn == null) {
                throw new IOException("Cannot establish Connection");
            }
            conn.setCatalog("bank_db");

            PreparedStatement pstmt = conn.prepareStatement(deleteQuery);
            pstmt.setString(1, accNumber);
            if(!pstmt.execute()) {
                return "Successfully deleted account " + accNumber;
            } else {
                return "Error in deleting account";
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException();
        }
        return "";
    }

    public static String manipAccount(String accNumber, String choice, String newInfo) {

        return "";
    }

    public static List<UserAccount> getAccounts(int pin) throws IOException, SQLException {
        String query = "SELECT * FROM accounts WHERE Cust_Pin = ?";
        List<UserAccount> gottenAccounts;
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try{
                conn.setCatalog("bank_db");
                PreparedStatement pstm = conn.prepareStatement(query);
                pstm.setInt(1, pin);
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
            } catch (SQLException e) {
                throw new SQLException();
            }
        }

        return gottenAccounts;
    }

    public static Double getAccount(String accNumber) throws IOException, SQLException {
        String sqlQuery = "SELECT Currency_Viewer FROM accounts WHERE Account_Number = ?";
        double currentMpney = 0;
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                pstmt.setString(1, accNumber);
                ResultSet rs = pstmt.executeQuery();
                while(rs.next()) {
                    currentMpney = rs.getDouble("Currency_Viewer");
                }
                rs.close();
                pstmt.close();
                conn.close();
        } catch(SQLException e) {
            throw new SQLException(" Error in retriving information");
        }
            return currentMpney;
        }
        
    }

    public static ArrayList<Object> getAccountLimits(String accNumber) throws IOException, SQLException, NumberFormatException {
        ArrayList<Object> parameters = new ArrayList<>();
        String query = "SELECT Account_Information FROM accounts WHERE Account_Number = ?";
        String accParameters = "";
        Connection conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, accNumber);
                ResultSet constraints = pstmt.executeQuery();
                while(constraints.next()) {
                    accParameters = constraints.getString("Account_Information");
                }
                String[] splitConstraints = accParameters.split(",");
                double minimum = Double.parseDouble(splitConstraints[0].substring(12));
                boolean overdraft = false;
                if(splitConstraints[1].contains("YES")) {
                    overdraft = true;
                }
                double transferLimit = Double.parseDouble(splitConstraints[2].substring(19, splitConstraints[2].length()-1));
                parameters.add(minimum);
                parameters.add(overdraft);
                parameters.add(transferLimit);
                constraints.close();
                pstmt.close();
                conn.close();
                return parameters;
            } catch (SQLException e) {
                throw new SQLException(" Error in retriving information");
            } catch (NumberFormatException e) {
                throw new NumberFormatException("Acc constraints cannot be numerized");
            }
        }
    }

    // this method will handle deposits, transfers, and withdraws with careful precision
    public static String manipCurrency(String[] accNumbers, Double money, String action) throws IOException, SQLException {
        if(money <= 0) {
            return "Error money cannot be less than 0.01";
        }
        switch(action) {
            case "DEPOSIT" ->{
                BigDecimal startingFunds = BigDecimal.valueOf(getAccount(accNumbers[0]));
                if(startingFunds.equals(BigDecimal.ZERO)) {
                    startingFunds = BigDecimal.ZERO;
                }
                BigDecimal additionalFunds = BigDecimal.valueOf(money);
                conn = SourceConnection.getConnection();
                if(conn == null) {
                    throw new IOException("Cannot establish Connection");
                } else {
                    String sqlQuery = "UPDATE accounts SET Currency_Viewer = ? WHERE Account_Number = ?";
                    BigDecimal finalFunds = startingFunds.add(additionalFunds);
                    try {
                        conn.setCatalog("bank_db");
                        PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                        pstmt.setDouble(1, finalFunds.setScale(2, RoundingMode.HALF_UP).doubleValue());
                        pstmt.setString(2, accNumbers[0]);
                        int completed = pstmt.executeUpdate();
                        if(completed > 0) {
                            documentTransaction(new Transaction(action, money, accNumbers[0]));
                            return "Successfully deposited " + money + " into account " + accNumbers[0] + " at time " + LocalDateTime.now();
                        } else {
                            return "Error deposit not completed";
                        }
                    } catch(SQLException e) {
                        throw new IOException("Cannot connect to database");
                    }
                }
            }
            case "WITHDRAW" ->{
                BigDecimal startingFunds = BigDecimal.valueOf(getAccount(accNumbers[0]));
                if(startingFunds.compareTo(BigDecimal.ZERO) == -1) {
                    return "Balance negetive cannot withdraw";
                }
                BigDecimal subtractingFunds = BigDecimal.valueOf(money);
                conn = SourceConnection.getConnection();
                if(conn == null) {
                    throw new IOException("Cannot establish Connection");
                } else {
                    String sqlQuery = "UPDATE accounts SET Currency_Viewer = ? WHERE Account_Number = ?";
                    BigDecimal sumFunds = startingFunds.subtract(subtractingFunds);
                    if(sumFunds.compareTo(BigDecimal.ZERO) == -1) {
                        if(getAccountLimits(accNumbers[0]).get(1).equals(true)) {

                        } else {
                            return "Cannot withdraw funds overdraft not enabled";
                        }
                    }
                    try {
                        conn.setCatalog("bank_db");
                        PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                        pstmt.setDouble(1, sumFunds.setScale(2, RoundingMode.HALF_UP).doubleValue());
                        pstmt.setString(2, accNumbers[0]);
                        int completed = pstmt.executeUpdate();
                        if(completed > 0) {
                            documentTransaction(new Transaction(action, money, accNumbers[0]));
                            return "Successfully withdrawn " + money + " from " + accNumbers[0] + " at time " + LocalDateTime.now();
                        } else {
                            return "Error withdraw not completed";
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        throw new SQLException("Error in sending data");
                    }
                }
            }
            case "TRANSFER" ->{
                BigDecimal originFunds = BigDecimal.valueOf(getAccount(accNumbers[0]));
                if(getAccountLimits(accNumbers[0]).get(2) instanceof Number limit) {
                    double lim = limit.doubleValue();
                    if(money > lim) {
                        return "Transfer exceeds account transfer limit";
                    }
                }
                BigDecimal originDiffrence = originFunds.subtract(BigDecimal.valueOf(money));
                BigDecimal destinationFunds = BigDecimal.valueOf(getAccount(accNumbers[1]));
                BigDecimal destinationSum = destinationFunds.add(BigDecimal.valueOf(money));
                conn = SourceConnection.getConnection();
                if(conn == null) {
                    throw new IOException("Cannot establish Connection");
                } else {
                    String sqlQueryOne = "UPDATE accounts SET Currency_Viewer = ? WHERE Account_Number = ?";
                    try {
                        conn.setCatalog("bank_db");
                        PreparedStatement pstmt = conn.prepareStatement(sqlQueryOne);
                        pstmt.setDouble(1, originDiffrence.setScale(2, RoundingMode.HALF_UP).doubleValue());
                        pstmt.setString(2, accNumbers[0]);
//                        int completed = pstmt.executeUpdate();
//                        pstmt.close();
                        PreparedStatement pstmtTwo = conn.prepareStatement(sqlQueryOne);
                        pstmtTwo.setDouble(1, destinationSum.setScale(2, RoundingMode.HALF_UP).doubleValue());
                        pstmtTwo.setString(2, accNumbers[1]);
//                        pstmtTwo.close();
                        int completed = pstmt.executeUpdate();
                        completed = completed + pstmtTwo.executeUpdate();
                        pstmt.close();
                        pstmtTwo.close();
                        if(completed > 1) {
                            documentTransaction(new Transaction(action, money, accNumbers[0]));
                            return "Successfully completed transfer between account " + accNumbers[0] + " and " + accNumbers[1] + " at time " + LocalDateTime.now();
                        } else {
                            return "Error couldn't preform transfer on accounts " + accNumbers[0] + " and " + accNumbers[1];
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        throw new SQLException("Error in sending data");
                    }
                }
            }
        }

        return "";
    }

    public static void documentTransaction(Transaction t) throws IOException, SQLException {
        String query = "INSERT INTO transactions (Transaction_Date, Transaction_Type, Transaction_Amount, Transaction_Account, Transaction_Status) VALUES (?, ?, ?, ?, ?)";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, t.getDateTime().toString());
                pstmt.setString(2, t.getType());
                pstmt.setDouble(3, t.getMoney());
                pstmt.setString(4, t.getOrigin());
                pstmt.setString(5, t.getStatus());
                int completed = pstmt.executeUpdate();
                if(completed == 1) {
                    return;
                } else {
                    throw new SQLException("Error in documenting transaction");
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    public static List<Transaction> getAllTransactions(List<String> accNumbers) throws IOException, SQLException {
        List<Transaction> gottenTransactions = new ArrayList<>();
        String query = "SELECT * FROM transactions WHERE Transaction_Account = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            for(String accNum : accNumbers) {
                try {
                    conn.setCatalog("bank_db");
                    PreparedStatement pstmt = conn.prepareStatement(query);
                    pstmt.setString(1, accNum);
                    ResultSet transactions = pstmt.executeQuery();
                    Transaction t;
                    String date = null; 
                    String type = null; 
                    double amount = 0; 
                    String origin = null;
                    String status = null;
                    while(transactions.next()) {
                        date = transactions.getString("Transaction_Date");
                        type = transactions.getString("Transaction_Type");
                        amount = transactions.getDouble("Transaction_Amount");
                        origin = transactions.getString("Transaction_Account");
                        status = transactions.getString("Transaction_Status");

                        t = new Transaction(date, type, amount, origin, status);
                        gottenTransactions.add(t);
                    }
                    transactions.close();
                    pstmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                    throw new SQLException("Error in sending data");
                }
            }
        }
        return gottenTransactions;
    }

    // this method will be for creating a bank user
    public static String createUser(String[] registerInfo, String user, String pass, String email) throws IOException, SQLException {
        LocalDate currentDate = LocalDate.now();
        Boolean pinGenerated = false;
        int newPin = 0;
        while(!pinGenerated) {
            newPin = ran.nextInt( 1000 ,9999);
            if(DatabaseQueries.checkUserPin(newPin, "customers") && newPin > 999) {

            } else {
                pinGenerated = true;
            }
        }
        String createUser = "INSERT INTO Customers (Cust_User, Cust_Password, Cust_Information, Cust_pin, Cust_Account_Type, Cust_status, Cust_Email, Cust_Creation_Date) VALUES " 
        + " (?,?, (JSON_OBJECT('Cust_Identification_Token', ?, 'Cust_Phone', ?, 'Cust_Birthday', ?, 'Cust_Gender', ?, 'Cust_Name', ?, 'Cust_Address', ?)), ?, 'BASIC', 'UNLOCKED', ?, '" + currentDate + "')";
        String ststusQuery = "INSERT INTO cust_status_table (Cust_ID, Debt, Cust_Rating, Cust_Role) VALUES (?, 0, 10, 'USER')";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(createUser);
                pstmt.setString(1, user);
                pstmt.setString(2, BCrypt.withDefaults().hashToString(12, pass.toCharArray()));
                pstmt.setString(3, registerInfo[4]);
                pstmt.setString(4, registerInfo[2]);
                pstmt.setString(5, registerInfo[3]);
                pstmt.setString(6, registerInfo[5]);
                pstmt.setString(7, registerInfo[0]);
                pstmt.setString(8, registerInfo[1]);
                pstmt.setInt(9, newPin);
                pstmt.setString(10, email);

                int completed = pstmt.executeUpdate();
                pstmt.close();
                //conn.close();
                if(completed == 1) {
                    PreparedStatement pstmt2 = conn.prepareStatement(ststusQuery);
                    pstmt2.setInt(1, newPin);
                    pstmt2.execute();
                    pstmt2.close();
                    conn.close();
                    return "User created Successfully";
                } else {
                    return "Error in creating user";
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    public static List<BankUser> getAllUsers() throws IOException, SQLException {
        List<BankUser> allUsers = new ArrayList<>();
        String gwtAllQuery = "SELECT * FROM customers";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(gwtAllQuery);
                ResultSet users = pstmt.executeQuery();
                while(users.next()) {
                    String userString = users.getNString("Cust_User");
                    String userInfo = users.getString("Cust_Information");
                    int pin = users.getInt("Cust_Pin");
                    String status = users.getString("Cust_Status");
                    String email = users.getString("Cust_Email");
                        

                    allUsers.add(new BankUser(userString, userInfo, pin, status, email));
                }
                users.close();
                pstmt.close();
                conn.close();
                return allUsers;
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    public static String getUserRole(int userPin) throws IOException, SQLException {
        String query = "SELECT Cust_Role FROM cust_status_table WHERE Cust_ID = ?";
        String userRole = "USER";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, userPin);
                ResultSet role = pstmt.executeQuery();
                while(role.next()) {
                    userRole = role.getString("Cust_Role");
                }
                role.close();
                pstmt.close();
                conn.close();
                return userRole;
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }

    }

    public static String editUserInformation(String newInfo, String choice, int pin) throws IOException, SQLException {
        String dataKey = "";
        switch(choice) {
            case "Name","name":
                dataKey = "$.Cust_Name";
                break;
            case "Phone Number","phone number":
                dataKey = "$.Cust_Phone";
                break;
            case "Address","address":
                dataKey = "$.Cust_Address";
                break;
            default:
                return "Error no data key selected";
        }
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            String sqlQuery = "UPDATE customers SET Cust_Information = JSON_SET(Cust_Information, ?, ?) WHERE Cust_Pin = ?;";
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(sqlQuery);
                pstmt.setString(1, dataKey);
                pstmt.setString(2, newInfo);
                pstmt.setInt(3, pin);
                int completed = pstmt.executeUpdate();
                if(completed > 0) {
                    return "Successfully updated customer " + choice + " to " + newInfo;
                } else {
                    return "Error data not changed";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    // this method will be used to lock a users account
    public static String flagUser(int userPin) throws IOException, SQLException {
        String lockAccount = "UPDATE customers SET Cust_Status = 'LOCKED' WHERE Cust_Pin = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(lockAccount);
                pstmt.setInt(1, userPin);
                pstmt.execute();
                pstmt.close();
                conn.close();
                return "User account closed logout to finalize";
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }

        }
    }

    public static boolean isUserLocked(int custPin) throws IOException, SQLException {
        String isLocked = "SELECT Cust_Status FROM customers WHERE Cust_Pin = ?";
        boolean locked = false;
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(isLocked);
                pstmt.setInt(1, custPin);
                ResultSet status = pstmt.executeQuery();
                while (status.next()) {
                    if(status.getString("Cust_Status").equals("LOCKED")) {
                        locked = true;
                    }
                }
                return locked;
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    public static String documentBill(Bill b, int userPin) throws IOException, SQLException {
        String query = "INSERT INTO bills (Bill_Name, Bill_Due_Date, Bill_Amount, Bill_Type, Origin_Account, Customer) VALUES (?, ?, ?, ?, ?, ?)";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setString(1, b.getBillName());
                pstmt.setDate(2, new java.sql.Date(b.getDueDate().getTime()));
                pstmt.setDouble(3, b.getAmountDue());
                pstmt.setString(4, b.getType());
                pstmt.setString(5, b.getAttachedAccount());
                pstmt.setInt(6, userPin);
                if(pstmt.executeUpdate() == 1) {
                    return "Bill " + b.getBillName() + " successfully documented";
                } else {
                    return "Error in documentation bill not added";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException("Error in sending data");
            }
        }
    }

    public static String deleteBill(String name, String accNumber) throws IOException, SQLException {
        String deleteQuery = "DELETE FROM bills WHERE Bill_Name = ? AND Customer = ?";
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(deleteQuery);
                pstmt.setString(1, name);
                pstmt.setString(2, accNumber);
                if(pstmt.executeUpdate() == 1) {
                    return "Successfully deleted bill " + name;
                } else {
                    return "Error in deleting bill";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException();
            }
        }
    }

    public static List<Bill> getAllBills(int custPin) throws IOException, SQLException {
        String getQuery = "SELECT * FROM bills WHERE Customer = ?";
        List<Bill> allBills = new ArrayList<>();
        conn = SourceConnection.getConnection();
        if(conn == null) {
            throw new IOException("Cannot establish Connection");
        } else {
            try {
                conn.setCatalog("bank_db");
                PreparedStatement pstmt = conn.prepareStatement(getQuery);
                pstmt.setInt(1, custPin);
                ResultSet bills = pstmt.executeQuery();
                while (bills.next()) {
                    String billName = bills.getString("Bill_Name");
                    Date billDate = bills.getDate("Bill_Due_Date");
                    double billAmount = bills.getDouble("Bill_Amount");
                    String billType = bills.getString("Bill_Type");
                    String originAccount = bills.getString("Origin_Account");

                    allBills.add(new Bill(billName, billDate, billAmount, billType, originAccount));
                }
                bills.close();
                pstmt.close();
                conn.close();
                return allBills;
            } catch (SQLException e) {
                e.printStackTrace();
                throw new SQLException();
            }
        }

    }

    // this method will be called after ever bank action for real time updates
    public BankUser refresh(String username) {
        BankUser updatedUser = null;

        return updatedUser;
    }
    
}
