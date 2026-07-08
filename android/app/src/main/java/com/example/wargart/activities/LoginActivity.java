package com.example.wargart.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.ActivityLoginBinding;
import com.example.wargart.models.OtpRequestData;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    public static final String EXTRA_PASSWORD = "password";
    ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnLogin.setOnClickListener(v -> login());
        binding.tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String identifier = binding.etUsername.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (identifier.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Username/nomor WhatsApp dan password wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnLogin.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("identifier", identifier);
        body.put("password", password);
        body.put("purpose", "login");

        ApiClient.getService().requestOtp(body).enqueue(new Callback<ApiResponse<OtpRequestData>>() {
            @Override
            public void onResponse(Call<ApiResponse<OtpRequestData>> call, Response<ApiResponse<OtpRequestData>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnLogin.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    OtpRequestData otpData = response.body().getData();
                    Intent intent = new Intent(LoginActivity.this, OtpVerificationActivity.class);
                    intent.putExtra(OtpVerificationActivity.EXTRA_REQUEST_ID, otpData.getRequestId());
                    intent.putExtra(OtpVerificationActivity.EXTRA_IDENTIFIER, identifier);
                    intent.putExtra(OtpVerificationActivity.EXTRA_PURPOSE, "login");
                    intent.putExtra(OtpVerificationActivity.EXTRA_PASSWORD, password);
                    intent.putExtra(OtpVerificationActivity.EXTRA_MASKED_PHONE, otpData.getMaskedPhone());
                    intent.putExtra(OtpVerificationActivity.EXTRA_RETRY_AFTER, otpData.getRetryAfter());
                    intent.putExtra(OtpVerificationActivity.EXTRA_DEBUG_OTP, otpData.getDebugOtp());
                    startActivity(intent);
                } else {
                    String message = response.body() != null ? response.body().getMessage() : "Gagal mengirim OTP";
                    Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OtpRequestData>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnLogin.setEnabled(true);
                String message = t.getMessage() != null ? t.getMessage() : "Gagal konek ke server";
                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
