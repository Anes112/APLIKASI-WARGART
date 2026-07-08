package com.example.wargart.models;

public class PengajuanSurat {
    private int id;
    private String nik;
    private String jenis_surat;
    private String keperluan;
    private String status;
    private String catatan_admin;
    private String nomor_surat;
    private String file_path;
    private String file_name;
    private String generated_at;
    private String tanggal_pengajuan;
    private String tanggal_update;

    public int getId() { return id; }
    public String getNik() { return nik; }
    public String getJenisSurat() { return jenis_surat; }
    public String getKeperluan() { return keperluan; }
    public String getStatus() { return status; }
    public String getCatatanAdmin() { return catatan_admin; }
    public String getNomorSurat() { return nomor_surat; }
    public String getFilePath() { return file_path; }
    public String getFileName() { return file_name; }
    public String getGeneratedAt() { return generated_at; }
    public String getTanggalPengajuan() { return tanggal_pengajuan; }
    public String getTanggalUpdate() { return tanggal_update; }
}
