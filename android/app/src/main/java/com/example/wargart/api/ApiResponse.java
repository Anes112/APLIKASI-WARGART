package com.example.wargart.api;

import com.example.wargart.models.Warga;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse<T> {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private T data;

    @SerializedName("keluarga")
    private List<Warga> keluarga;

    @SerializedName("retry_after")
    private int retryAfter;

    @SerializedName("purpose")
    private String purpose;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public List<Warga> getKeluarga() { return keluarga; }
    public int getRetryAfter() { return retryAfter; }
    public String getPurpose() { return purpose; }
}
