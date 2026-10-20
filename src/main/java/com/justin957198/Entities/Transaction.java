package com.justin957198.Entities;

import java.time.LocalDateTime;

public class Transaction {
    
    private LocalDateTime transactionDate;
    private String transactionType;
    private double transactionAmount;
    private String originAccount;
    private String transactionStatus;

    public Transaction(String type, double money, String account) {
        this.transactionDate = LocalDateTime.now();
        this.transactionType = type;
        this.transactionAmount = money;
        this.originAccount = account;
        this.transactionStatus = "Completed";
    }

    public LocalDateTime getDateTime() {
        return this.transactionDate;
    }

    public String getType() {
        return this.transactionType;
    }

    public double getMoney() {
        return this.transactionAmount;
    }

    public String getOrigin() {
        return this.originAccount;
    }

    public String getStatus() {
        return this.transactionStatus;
    }

    public void setType(String newType) {
        this.transactionType = newType;
    }

    public void setMoney(double newAmount) {
        this.transactionAmount = newAmount;
    }

    public void setAccount(String newAccount) {
        this.originAccount = newAccount;
    }
}
