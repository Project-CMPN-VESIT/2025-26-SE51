package com.kisansaathi.app.models;

public class LoginRequest {
    private String mobile;
    private String pin;

    public LoginRequest(String mobile, String pin) {
        this.mobile = mobile;
        this.pin = pin;
    }
}