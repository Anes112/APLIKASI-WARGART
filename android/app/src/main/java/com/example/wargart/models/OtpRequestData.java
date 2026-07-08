package com.example.wargart.models;

import com.google.gson.annotations.SerializedName;

public class OtpRequestData {
    @SerializedName("request_id")
    private String requestId;

    @SerializedName("identifier")
    private String identifier;

    @SerializedName("purpose")
    private String purpose;

    @SerializedName("masked_phone")
    private String maskedPhone;

    @SerializedName("expires_in")
    private int expiresIn;

    @SerializedName("retry_after")
    private int retryAfter;

    @SerializedName("debug_otp")
    private String debugOtp;

    public String getRequestId() { return requestId; }
    public String getIdentifier() { return identifier; }
    public String getPurpose() { return purpose; }
    public String getMaskedPhone() { return maskedPhone; }
    public int getExpiresIn() { return expiresIn; }
    public int getRetryAfter() { return retryAfter; }
    public String getDebugOtp() { return debugOtp; }
}
