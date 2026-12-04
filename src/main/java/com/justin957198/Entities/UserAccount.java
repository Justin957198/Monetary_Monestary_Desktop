package com.justin957198.Entities;

public class UserAccount {
    private String type;
    private String accNumber;
    private double money;
    private String accConstraints;

    public UserAccount(String type, String accountNumber, double currency, String constraints) {
        this.type = type;
        this.accNumber = accountNumber;
        this.money = currency;
        this.accConstraints = constraints;
    }

    public String getType() {
        return this.type;
    }

    public String getAccNumber() {
        return this.accNumber;
    }

    public double getCurrentFunds() {
        return this.money;
    }

    public String getConstraints() {
        return this.accConstraints.replace("Minimum", "Min").replace("Overdraft", "OD").replace("Transfer_Limit", "TL");
    }

    public void setType(String newType) {
        this.type = newType;
    }

    public void setAccNumber(String number) {
        this.accNumber = number;
    }

    public void setCurrency(double money) {
        this.money = money;
    }

    public void setConstraints(String counts) {
        this.accConstraints = counts;
    }

    public String toString() {
        return this.type + " | account #: " + this.accNumber + " | $ " + this.money + " | Limits: " + getConstraints();
    }

    public String toStringLight() {
        double minimum = 0;
        try {
            minimum = Double.parseDouble(getConstraints().substring(7, getConstraints().indexOf(",")));
        } catch (NumberFormatException e) {
            return "Account: " + this.type + " | # " + this.accNumber + " Current funds: " + this.money + " | cannot get minimum status";
        }
        if(this.money < minimum) {
            return "Account: " + this.type + " | # " + this.accNumber + " Current funds: " + this.money + " | ! Below Minimum";
        } else {
            return "Account: " + this.type + " | # " + this.accNumber + " Current funds: " + this.money + " |";
        }
    }
}
