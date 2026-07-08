package com.example.wargart.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.ActivityRegisterBinding;
import com.example.wargart.models.OtpRequestData;
import com.example.wargart.models.User;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(v -> register());
        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void register() {
        String username = binding.etUsername.getText().toString().trim();
        String phoneNumber = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirm  = binding.etConfirm.getText().toString().trim();

        if (username.isEmpty() || phoneNumber.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, "Password tidak cocok!", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnRegister.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("phone_number", phoneNumber);
        body.put("password", password);

        ApiClient.getService().register(body).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnRegister.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    requestRegisterOtp(username);
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Registrasi gagal";
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void requestRegisterOtp(String username) {
        binding.btnRegister.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("identifier", username);
        body.put("purpose", "register");

        ApiClient.getService().requestOtp(body).enqueue(new Callback<ApiResponse<OtpRequestData>>() {
            @Override
            public void onResponse(Call<ApiResponse<OtpRequestData>> call, Response<ApiResponse<OtpRequestData>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnRegister.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    OtpRequestData otpData = response.body().getData();
                    Intent intent = new Intent(RegisterActivity.this, OtpVerificationActivity.class);
                    intent.putExtra(OtpVerificationActivity.EXTRA_REQUEST_ID, otpData.getRequestId());
                    intent.putExtra(OtpVerificationActivity.EXTRA_IDENTIFIER, username);
                    intent.putExtra(OtpVerificationActivity.EXTRA_PURPOSE, "register");
                    intent.putExtra(OtpVerificationActivity.EXTRA_MASKED_PHONE, otpData.getMaskedPhone());
                    intent.putExtra(OtpVerificationActivity.EXTRA_RETRY_AFTER, otpData.getRetryAfter());
                    intent.putExtra(OtpVerificationActivity.EXTRA_DEBUG_OTP, otpData.getDebugOtp());
                    startActivity(intent);
                    finish();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "OTP gagal dikirim";
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OtpRequestData>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
