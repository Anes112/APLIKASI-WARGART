package com.example.wargart.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.FragmentCariWargaBinding;
import com.example.wargart.models.Warga;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CariWargaFragment extends Fragment {
    FragmentCariWargaBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCariWargaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnCari.setOnClickListener(v -> cariWarga());
    }

    private void cariWarga() {
        String nik = binding.etNik.getText().toString().trim();
        if (nik.isEmpty()) {
            Toast.makeText(getContext(), "Masukkan NIK terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.layoutResult.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnCari.setEnabled(false);

        ApiClient.getService().cariWarga(nik).enqueue(new Callback<ApiResponse<Warga>>() {
            @Override
            public void onResponse(Call<ApiResponse<Warga>> call, Response<ApiResponse<Warga>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnCari.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    tampilHasil(response.body().getData());
                } else {
                    binding.layoutResult.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Data NIK " + nik + " tidak ditemukan!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Warga>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnCari.setEnabled(true);
                binding.layoutResult.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void tampilHasil(Warga w) {
        binding.layoutResult.setVisibility(View.VISIBLE);
        binding.tvResultTitle.setText(w.getNama());
        binding.tvResultSubtitle.setText("NIK " + safe(w.getNik()) + " | " + safe(w.getStatusHubungan()));
        binding.tvResultBody.setText(
                "Tempat lahir: " + safe(w.getTempatLahir()) + "\n" +
                "Tanggal lahir: " + safe(w.getTanggalLahir()) + "\n" +
                "Jenis kelamin: " + safe(w.getJenisKelamin()) + "\n" +
                "Alamat: " + safe(w.getAlamat()) + "\n" +
                "Agama: " + safe(w.getAgama()) + "\n" +
                "Status kawin: " + safe(w.getStatusPerkawinan()) + "\n" +
                "Pekerjaan: " + safe(w.getPekerjaan()) + "\n" +
                "No. KK: " + safe(w.getNoKk()));
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
