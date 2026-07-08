package com.example.wargart.models;

public class ChatSession {
    private String id;
    private String user_nik;
    private String username;
    private String admin_id;
    private String status;
    private String created_at;
    private String last_message;
    private String last_time;

    public String getId() { return id; }
    public String getUserNik() { return user_nik; }
    public String getUsername() { return username; }
    public String getAdminId() { return admin_id; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return created_at; }
    public String getLastMessage() { return last_message; }
    public String getLastTime() { return last_time; }
}