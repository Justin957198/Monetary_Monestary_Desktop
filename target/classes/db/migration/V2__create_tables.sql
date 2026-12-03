CREATE TABLE customers (
    Cust_ID INT PRIMARY KEY AUTO_INCREMENT,
    Cust_User VARCHAR(50) UNIQUE NOT NULL,
    Cust_Password VARCHAR(255) NOT NULL,
    Cust_Information JSON,
    Cust_Pin INT UNIQUE NOT NULL,
    Cust_Account_Type ENUM('SUPERVISED', 'BASIC', 'PREMIUM', 'BUSINESS') DEFAULT 'BASIC' NOT NULL,
    Cust_Status ENUM('UNLOCKED', 'LOCKED') NOT NULL,
    Cust_Email VARCHAR(100) NOT NULL,
    Cust_Creation_Date DATE NOT NULL,
    CONSTRAINT pass_min_len CHECK (LENGTH(Cust_Password) >= 12)
);
CREATE TABLE cust_status_table (
    Status_ID INT PRIMARY KEY AUTO_INCREMENT,
    Cust_ID INT NOT NULL,
    Failed_Bills JSON,
    Debt DECIMAL(10, 2) DEFAULT 0.00 NOT NULL,
    Cust_Rating INT DEFAULT 10 NOT NULL,
    Cust_Role ENUM('USER', 'ADMIN') DEFAULT 'USER' NOT NULL,
    FOREIGN KEY (Cust_ID) REFERENCES customers(Cust_Pin) ON DELETE CASCADE
);
CREATE TABLE accounts (
    Account_Type ENUM('Checking', 'Savings') NOT NULL,
    Cust_Pin INT NOT NULL,
    Account_Number VARCHAR(12) UNIQUE NOT NULL,
    Routing_Number VARCHAR(9) DEFAULT '763495627' NOT NULL,
    Currency_Viewer DECIMAL(10, 2) DEFAULT 0.00 NOT NULL,
    Account_Pin INT PRIMARY KEY UNIQUE NOT NULL,
    Account_Information JSON,
    Account_Status ENUM('UNLOCKED', 'LOCKED', 'SUPERVISED') DEFAULT 'UNLOCKED' NOT NULL,
    Account_Creation_Date DATE NOT NULL,
    FOREIGN KEY (Cust_Pin) REFERENCES customers(Cust_Pin) ON DELETE CASCADE
);
CREATE TABLE transactions (
    Transaction_ID INT PRIMARY KEY AUTO_INCREMENT,
    Transaction_Date DATETIME NOT NULL,
    Transaction_Type VARCHAR(50) NOT NULL,
    Transaction_Amount DECIMAL(10, 2) NOT NULL,
    Transaction_Account VARCHAR(12) NOT NULL,
    Transaction_Status ENUM('INITIATED', 'PENDING', 'COMPLETED') DEFAULT 'INITIATED' NOT NULL,
    FOREIGN KEY (Transaction_Account) REFERENCES accounts(Account_Number) ON DELETE CASCADE

);
CREATE TABLE bills (
    Bill_Name VARCHAR(255) NOT NULL,
    Bill_Due_Date DATE NOT NULL,
    Bill_Amount DECIMAL(10, 2) DEFAULT 0.00 NOT NULL,
    Bill_Type ENUM('REPEATING', 'ONE-TIME') DEFAULT 'REPEATING' NOT NULL,
    Origin_Account VARCHAR(12) NOT NULL,
    Customer INT NOT NULL,
    FOREIGN KEY (Customer) REFERENCES customers(Cust_Pin) ON DELETE CASCADE
);
-- CREATE TABLE debit_cards (
--    Card_Number VARCHAR(16) UNIQUE NOT NULL,
--    Card_EXP VARCHAR(5) NOT NULL,
--    Card_Security_Code VARCHAR(3) UNIQUE NOT NULL,
--    Card_Account_Pin INT UNIQUE NOT NULL,
--    Card_Holder VARCHAR(255) NOT NULL,
--    Bank_On_Card VARCHAR(255) DEFAULT 'Monetary Monastery' NOT NULL,
--    FOREIGN KEY (Card_Account_Pin) REFERENCES accounts(Account_Pin) ON DELETE CASCADE
--);
CREATE TABLE admin_Table (
    Admin_ID INT AUTO_INCREMENT UNIQUE PRIMARY KEY,
    Admin_User VARCHAR(50) UNIQUE,
    Admin_Pin INT UNIQUE NOT NULL,
    Admin_Date DATE NOT NULL
);