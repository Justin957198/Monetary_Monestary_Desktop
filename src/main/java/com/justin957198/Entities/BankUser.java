package com.justin957198.Entities;

// A class to represent a bank user entity, when a user loggs in all relavant info will be stored in an object represented below.
public class BankUser {
    private String username;
    private String[] info;
    private int pin;
    private String status;
    private String email;

    public BankUser(String user, String info, int pin, String status, String email) {
        this.username = user;
        fixInfo(info);
        this.pin = pin;
        this.status = status;
        this.email = email;
    }

    public void setUsername(String user) {
        this.username = user;
    }

    public void fixInfo(String info) {
        this.info = info.split("[:,]");
        String[] completedInfo = new String[]{this.info[1], this.info[3], this.info[5], this.info[7], this.info[9]};
        this.info = completedInfo;
    }

    public void setPin(int pin) {
        this.pin = pin;
    }

    public void setStatus(String stat) {
        this.status = stat;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return this.username;
    }

    public String[] getInfo() {
        return this.info;
    }

    public int getCustPin() {
        return this.pin;
    }

    public String getUserStats() {
        return this.status;
    }

    public String getEmail() {
        return this.email;
    }

    public String toString() {
        return "User: " + this.username + " Status: " + this.status + " Pin: " + this.pin;
    }
}
