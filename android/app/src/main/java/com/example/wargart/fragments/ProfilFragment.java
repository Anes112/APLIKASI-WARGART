package com.example.wargart.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.example.wargart.R;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.FragmentProfilBinding;
import com.example.wargart.models.Notifikasi;
import com.example.wargart.models.Warga;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfilFragment extends Fragment {
    FragmentProfilBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("wargaRT", MODE_PRIVATE);
        String nik = prefs.getString("nik", "");
        String username = prefs.getString("username", "");

        binding.tvUsername.setText(username == null || username.isEmpty() ? "Akun warga" : username);
        binding.btnLayanan.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new LayananFragment())
                        .addToBackStack(null)
                        .commit());

        if (nik == null || nik.isEmpty()) {
            binding.layoutDataKosong.setVisibility(View.VISIBLE);
            binding.layoutProfil.setVisibility(View.GONE);
            binding.layoutNotifikasi.setVisibility(View.GONE);
            binding.tvNama.setText("Profil belum lengkap");
            binding.tvHubungan.setText("Lengkapi data diri untuk mulai memakai semua layanan.");
        } else {
            loadNotifikasi(nik);
            loadProfil(nik);
        }
    }

    private void loadNotifikasi(String nik) {
        ApiClient.getService().getNotifikasi(nik).enqueue(new Callback<ApiResponse<List<Notifikasi>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Notifikasi>>> call, Response<ApiResponse<List<Notifikasi>>> response) {
                if (binding == null) return;
                binding.llNotifikasi.removeAllViews();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Notifikasi> list = response.body().getData();
                    if (list != null && !list.isEmpty()) {
                        binding.layoutNotifikasi.setVisibility(View.VISIBLE);
                        int limit = Math.min(list.size(), 3);
                        for (int i = 0; i < limit; i++) {
                            addNotifikasiCard(list.get(i));
                        }
                    } else {
                        binding.layoutNotifikasi.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Notifikasi>>> call, Throwable t) {
                if (binding != null) {
                    binding.layoutNotifikasi.setVisibility(View.GONE);
                }
            }
        });
    }

    private void addNotifikasiCard(Notifikasi item) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(10), 0, 0);
        card.setLayoutParams(params);

        TextView judul = new TextView(requireContext());
        judul.setText(item.getJudul());
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(14);
        judul.setTypeface(judul.getTypeface(), android.graphics.Typeface.BOLD);

        TextView pesan = new TextView(requireContext());
        pesan.setText(item.getPesan());
        pesan.setTextColor(Color.parseColor("#A7C2CC"));
        pesan.setTextSize(13);

        TextView waktu = new TextView(requireContext());
        waktu.setText(item.getCreatedAt() != null ? item.getCreatedAt() : "");
        waktu.setTextColor(Color.parseColor("#73919B"));
        waktu.setTextSize(11);

        card.addView(judul);
        card.addView(pesan);
        card.addView(waktu);
        binding.llNotifikasi.addView(card);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void loadProfil(String nik) {
        binding.progressBar.setVisibility(View.VISIBLE);
        ApiClient.getService().getProfil(nik).enqueue(new Callback<ApiResponse<Warga>>() {
            @Override
            public void onResponse(Call<ApiResponse<Warga>> call, Response<ApiResponse<Warga>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Warga w = response.body().getData();
                    binding.layoutDataKosong.setVisibility(View.GONE);
                    binding.layoutProfil.setVisibility(View.VISIBLE);
                    binding.tvNama.setText(w.getNama());
                    binding.tvNik.setText(w.getNik());
                    binding.tvTtl.setText(safeJoin(w.getTempatLahir(), w.getTanggalLahir()));
                    binding.tvAlamat.setText(emptyFallback(w.getAlamat()));
                    binding.tvAgama.setText(emptyFallback(w.getAgama()));
                    binding.tvStatus.setText(emptyFallback(w.getStatusPerkawinan()));
                    binding.tvPekerjaan.setText(emptyFallback(w.getPekerjaan()));
                    binding.tvKewarganegaraan.setText(emptyFallback(w.getKewarganegaraan()));
                    binding.tvNoKk.setText(emptyFallback(w.getNoKk()));
                    binding.tvHubungan.setText(emptyFallback(w.getStatusHubungan()));
                    loadProfilePhoto(w.getFoto());
                    binding.llKeluargaList.removeAllViews();

                    if (response.body().getKeluarga() != null && !response.body().getKeluarga().isEmpty()) {
                        List<Warga> keluarga = response.body().getKeluarga();
                        binding.tvKeluargaSummary.setText(keluarga.size() + " anggota keluarga");
                        for (Warga k : keluarga) {
                            binding.llKeluargaList.addView(createFamilyCard(k));
                        }
                        binding.layoutKeluarga.setVisibility(View.VISIBLE);
                    } else {
                        binding.layoutKeluarga.setVisibility(View.GONE);
                    }
                } else {
                    binding.layoutDataKosong.setVisibility(View.VISIBLE);
                    binding.layoutProfil.setVisibility(View.GONE);
                    binding.tvNama.setText("Profil belum lengkap");
                    binding.tvHubungan.setText("Lengkapi data diri untuk mulai memakai semua layanan.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Warga>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProfilePhoto(String foto) {
        if (foto == null || foto.trim().isEmpty()) {
            binding.ivFoto.setImageResource(android.R.drawable.ic_menu_gallery);
            return;
        }
        String url = foto.startsWith("http://") || foto.startsWith("https://")
                ? foto
                : ApiClient.getBaseUrl() + foto.replaceFirst("^/+", "");
        Glide.with(this)
                .load(url)
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.ivFoto);
    }

    private String emptyFallback(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }

    private String safeJoin(String left, String right) {
        String a = emptyFallback(left);
        String b = emptyFallback(right);
        if ("-".equals(a)) return b;
        if ("-".equals(b)) return a;
        return a + ", " + b;
    }

    private View createFamilyCard(Warga keluarga) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);

        TextView nama = new TextView(requireContext());
        nama.setText(emptyFallback(keluarga.getNama()));
        nama.setTextColor(Color.WHITE);
        nama.setTextSize(15);
        nama.setTypeface(nama.getTypeface(), android.graphics.Typeface.BOLD);

        TextView hubungan = new TextView(requireContext());
        hubungan.setText(emptyFallback(keluarga.getStatusHubungan()));
        hubungan.setTextColor(Color.parseColor("#55F0D8"));
        hubungan.setTextSize(12);
        hubungan.setTypeface(hubungan.getTypeface(), android.graphics.Typeface.BOLD);

        TextView detail = new TextView(requireContext());
        detail.setText(
                "NIK " + emptyFallback(keluarga.getNik()) +
                "\n" + safeJoin(keluarga.getTempatLahir(), keluarga.getTanggalLahir()) +
                "\n" + emptyFallback(keluarga.getPekerjaan())
        );
        detail.setTextColor(Color.parseColor("#A7C2CC"));
        detail.setTextSize(12);
        detail.setLineSpacing(0f, 1.2f);

        card.addView(nama);
        card.addView(hubungan);
        card.addView(detail);
        return card;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
