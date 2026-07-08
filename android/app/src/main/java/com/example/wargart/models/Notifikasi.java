package com.example.wargart.models;

public class Notifikasi {
    private int id;
    private String nik;
    private String judul;
    private String pesan;
    private String tipe;
    private String ref_id;
    private int dibaca;
    private String created_at;

    public int getId() { return id; }
    public String getNik() { return nik; }
    public String getJudul() { return judul; }
    public String getPesan() { return pesan; }
    public String getTipe() { return tipe; }
    public String getRefId() { return ref_id; }
    public int getDibaca() { return dibaca; }
    public String getCreatedAt() { return created_at; }
}
