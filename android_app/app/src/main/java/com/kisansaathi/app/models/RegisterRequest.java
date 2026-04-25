package com.kisansaathi.app.models;

public class RegisterRequest {
    private String name;
    private String mobile;
    private String pin;

    public RegisterRequest(String name, String mobile, String pin) {
        this.name = name;
        this.mobile = mobile;
        this.pin = pin;
    }
}