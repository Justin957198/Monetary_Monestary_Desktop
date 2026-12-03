package com.justin957198.Entities;

import java.util.Date;

public class Bill {
    
    private String billName;
    private Date dueDate;
    private double amountDue;
    private String billType;
    private String accOnBill;

    public Bill(String billName, Date dueDate, double amountDue, String billType, String accOnBill) {
        this.billName = billName;
        this.dueDate = dueDate;
        this.amountDue = amountDue;
        this.billType = billType;
        this.accOnBill = accOnBill;
    }

    public String getBillName() {
        return this.billName;
    }

    public Date getDueDate() {
        return this.dueDate;
    }

    public double getAmountDue() {
        return this.amountDue;
    }

    public String getType() {
        return this.billType;
    }

    public String getAttachedAccount() {
        return this.accOnBill;
    }

        public void setBillName(String newName) {
        this.billName = newName;
    }

    public void setDueDate(Date newDate) {
        this.dueDate = newDate;
    }

    public void setAmountDue(double newAmount) {
        this.amountDue = newAmount;
    }

    public void setType(String newBillType) {
        this.billType = newBillType;
    }

    public void setAttachedAccount(String newAcc) {
        this.accOnBill = newAcc;
    }

    public String toString() {
        return this.billName + " | $ " + this.amountDue + " | From Account " + this.accOnBill + " | Type: " + this.billType;
    }
}
