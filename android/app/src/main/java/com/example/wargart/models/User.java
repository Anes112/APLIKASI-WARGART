package com.example.wargart.models;

public class User {
    private int id;
    private String username;
    private String role;
    private String nik;
    private String phone_number;
    private int phone_verified;

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getNik() { return nik; }
    public String getPhoneNumber() { return phone_number; }
    public boolean isPhoneVerified() { return phone_verified == 1; }
}
