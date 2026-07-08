package com.example.wargart.models;

public class ChatMessage {
    private String id;
    private String session_id;
    private String sender;
    private String sender_name;
    private String pesan;
    private String file_path;
    private String file_type;
    private String created_at;

    public String getId() { return id; }
    public String getSessionId() { return session_id; }
    public String getSender() { return sender; }
    public String getSenderName() { return sender_name; }
    public String getPesan() { return pesan; }
    public String getFilePath() { return file_path; }
    public String getFileType() { return file_type; }
    public String getCreatedAt() { return created_at; }
}