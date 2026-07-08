package com.example.wargart.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.ActivityOtpVerificationBinding;
import com.example.wargart.models.OtpRequestData;
import com.example.wargart.models.User;
import com.example.wargart.util.AuthSession;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerificationActivity extends AppCompatActivity {
    public static final String EXTRA_REQUEST_ID = "request_id";
    public static final String EXTRA_IDENTIFIER = "identifier";
    public static final String EXTRA_PURPOSE = "purpose";
    public static final String EXTRA_PASSWORD = "password";
    public static final String EXTRA_MASKED_PHONE = "masked_phone";
    public static final String EXTRA_RETRY_AFTER = "retry_after";
    public static final String EXTRA_DEBUG_OTP = "debug_otp";

    private ActivityOtpVerificationBinding binding;
    private String requestId;
    private String identifier;
    private String purpose;
    private String password;
    private String maskedPhone;
    private String debugOtp;
    private CountDownTimer resendTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        requestId = getIntent().getStringExtra(EXTRA_REQUEST_ID);
        identifier = getIntent().getStringExtra(EXTRA_IDENTIFIER);
        purpose = getIntent().getStringExtra(EXTRA_PURPOSE);
        password = getIntent().getStringExtra(EXTRA_PASSWORD);
        maskedPhone = getIntent().getStringExtra(EXTRA_MASKED_PHONE);
        debugOtp = getIntent().getStringExtra(EXTRA_DEBUG_OTP);
        int retryAfter = getIntent().getIntExtra(EXTRA_RETRY_AFTER, 60);

        binding.tvOtpSubtitle.setText("Kode OTP dikirim ke WhatsApp " + (maskedPhone == null ? "-" : maskedPhone));
        if (debugOtp != null && !debugOtp.isEmpty()) {
            binding.tvDebugOtp.setVisibility(View.VISIBLE);
            binding.tvDebugOtp.setText("Debug OTP: " + debugOtp);
        }

        binding.btnVerify.setOnClickListener(v -> verifyOtp());
        binding.btnResend.setOnClickListener(v -> requestOtpAgain());
        startResendCountdown(retryAfter);
    }

    @Override
    protected void onDestroy() {
        if (resendTimer != null) {
            resendTimer.cancel();
        }
        super.onDestroy();
    }

    private void verifyOtp() {
        String otp = binding.etOtp.getText().toString().trim();
        if (otp.length() < 4) {
            Toast.makeText(this, "Masukkan kode OTP yang valid", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        Map<String, String> body = new HashMap<>();
        body.put("request_id", requestId);
        body.put("otp", otp);

        ApiClient.getService().verifyOtp(body).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User user = response.body().getData();
                    AuthSession.save(OtpVerificationActivity.this, user);
                    if ("register".equals(purpose) && (user.getNik() == null || user.getNik().isEmpty())) {
                        Intent intent = new Intent(OtpVerificationActivity.this, TambahDataActivity.class);
                        intent.putExtra("username", user.getUsername());
                        startActivity(intent);
                    } else {
                        startActivity(new Intent(OtpVerificationActivity.this, MainActivity.class));
                    }
                    finishAffinity();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "OTP tidak valid";
                    Toast.makeText(OtpVerificationActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                setLoading(false);
                String message = t.getMessage() != null ? t.getMessage() : "Gagal konek ke server";
                Toast.makeText(OtpVerificationActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void requestOtpAgain() {
        setLoading(true);
        Map<String, String> body = new HashMap<>();
        body.put("identifier", identifier);
        body.put("purpose", purpose);
        if ("login".equals(purpose) && password != null && !password.isEmpty()) {
            body.put("password", password);
        }

        ApiClient.getService().requestOtp(body).enqueue(new Callback<ApiResponse<OtpRequestData>>() {
            @Override
            public void onResponse(Call<ApiResponse<OtpRequestData>> call, Response<ApiResponse<OtpRequestData>> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    OtpRequestData data = response.body().getData();
                    requestId = data.getRequestId();
                    maskedPhone = data.getMaskedPhone();
                    debugOtp = data.getDebugOtp();
                    binding.tvOtpSubtitle.setText("Kode OTP dikirim ke WhatsApp " + maskedPhone);
                    if (debugOtp != null && !debugOtp.isEmpty()) {
                        binding.tvDebugOtp.setVisibility(View.VISIBLE);
                        binding.tvDebugOtp.setText("Debug OTP: " + debugOtp);
                    }
                    startResendCountdown(data.getRetryAfter());
                    Toast.makeText(OtpVerificationActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Gagal kirim ulang OTP";
                    Toast.makeText(OtpVerificationActivity.this, msg, Toast.LENGTH_SHORT).show();
                    int retryAfter = response.body() != null ? response.body().getRetryAfter() : 60;
                    startResendCountdown(retryAfter);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OtpRequestData>> call, Throwable t) {
                setLoading(false);
                String message = t.getMessage() != null ? t.getMessage() : "Gagal konek ke server";
                Toast.makeText(OtpVerificationActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startResendCountdown(int seconds) {
        binding.btnResend.setEnabled(false);
        if (resendTimer != null) {
            resendTimer.cancel();
        }
        resendTimer = new CountDownTimer(seconds * 1000L, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long remaining = millisUntilFinished / 1000L;
                binding.btnResend.setText("Kirim ulang OTP (" + remaining + "s)");
            }

            @Override
            public void onFinish() {
                binding.btnResend.setEnabled(true);
                binding.btnResend.setText("Kirim ulang OTP");
            }
        }.start();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnVerify.setEnabled(!loading);
        if (!loading && !binding.btnResend.isEnabled() && resendTimer == null) {
            binding.btnResend.setEnabled(true);
        }
    }
}
