package com.example.wargart.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.wargart.R;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.FragmentLayananBinding;
import com.example.wargart.models.PengajuanSurat;
import com.example.wargart.models.TagihanIuran;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LayananFragment extends Fragment {
    private FragmentLayananBinding binding;
    private String nik;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLayananBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("wargaRT", MODE_PRIVATE);
        nik = prefs.getString("nik", "");

        String[] jenisSurat = {
                "Surat Pengantar RT",
                "Surat Domisili",
                "Surat Keterangan Tidak Mampu",
                "Surat Keterangan Usaha"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, jenisSurat);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerJenisSurat.setAdapter(adapter);

        binding.btnAjukanSurat.setOnClickListener(v -> ajukanSurat());
        binding.btnRefreshTagihan.setOnClickListener(v -> loadTagihan());
        binding.btnTabSurat.setOnClickListener(v -> setTab("surat"));
        binding.btnTabIuran.setOnClickListener(v -> setTab("iuran"));
        binding.btnTabSampah.setOnClickListener(v -> setTab("sampah"));

        setTab("surat");
        loadPengajuan();
        loadTagihan();
    }

    private void setTab(String tab) {
        if (binding == null) return;
        boolean surat = "surat".equals(tab);
        boolean iuran = "iuran".equals(tab);
        boolean sampah = "sampah".equals(tab);

        binding.layoutSuratSection.setVisibility(surat ? View.VISIBLE : View.GONE);
        binding.layoutIuranSection.setVisibility(iuran ? View.VISIBLE : View.GONE);
        binding.layoutSampahSection.setVisibility(sampah ? View.VISIBLE : View.GONE);

        styleTab(binding.btnTabSurat, surat);
        styleTab(binding.btnTabIuran, iuran);
        styleTab(binding.btnTabSampah, sampah);
    }

    private void styleTab(Button button, boolean active) {
        button.setBackgroundResource(active ? R.drawable.bg_primary_button : R.drawable.bg_secondary_button);
        button.setTextColor(active ? Color.parseColor("#071018") : Color.WHITE);
    }

    private void ajukanSurat() {
        if (nik == null || nik.isEmpty()) {
            Toast.makeText(getContext(), "Lengkapi data diri dulu sebelum mengajukan surat.", Toast.LENGTH_SHORT).show();
            return;
        }

        String jenis = binding.spinnerJenisSurat.getSelectedItem().toString();
        String keperluan = binding.etKeperluan.getText().toString().trim();
        if (keperluan.isEmpty()) {
            Toast.makeText(getContext(), "Keperluan wajib diisi.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressSurat.setVisibility(View.VISIBLE);
        binding.btnAjukanSurat.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("nik", nik);
        body.put("jenis_surat", jenis);
        body.put("keperluan", keperluan);

        ApiClient.getService().ajukanSurat(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                if (binding == null) return;
                binding.progressSurat.setVisibility(View.GONE);
                binding.btnAjukanSurat.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    binding.etKeperluan.setText("");
                    Toast.makeText(getContext(), "Pengajuan surat berhasil dikirim.", Toast.LENGTH_SHORT).show();
                    loadPengajuan();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Gagal mengirim pengajuan";
                    Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (binding == null) return;
                binding.progressSurat.setVisibility(View.GONE);
                binding.btnAjukanSurat.setEnabled(true);
                Toast.makeText(getContext(), "Gagal konek ke server.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPengajuan() {
        if (binding == null) return;
        binding.llPengajuan.removeAllViews();
        if (nik == null || nik.isEmpty()) {
            binding.tvPengajuanKosong.setVisibility(View.VISIBLE);
            binding.tvPengajuanKosong.setText("Lengkapi data diri dulu untuk memakai layanan surat.");
            return;
        }

        ApiClient.getService().getPengajuanSurat(nik).enqueue(new Callback<ApiResponse<List<PengajuanSurat>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<PengajuanSurat>>> call, Response<ApiResponse<List<PengajuanSurat>>> response) {
                if (binding == null) return;
                binding.llPengajuan.removeAllViews();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<PengajuanSurat> list = response.body().getData();
                    if (list == null || list.isEmpty()) {
                        binding.tvPengajuanKosong.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvPengajuanKosong.setVisibility(View.GONE);
                        for (PengajuanSurat item : list) addPengajuanCard(item);
                    }
                } else {
                    binding.tvPengajuanKosong.setVisibility(View.VISIBLE);
                    binding.tvPengajuanKosong.setText("Gagal memuat riwayat pengajuan.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<PengajuanSurat>>> call, Throwable t) {
                if (binding == null) return;
                binding.tvPengajuanKosong.setVisibility(View.VISIBLE);
                binding.tvPengajuanKosong.setText("Gagal konek ke server.");
            }
        });
    }

    private void loadTagihan() {
        if (binding == null) return;
        binding.llIuran.removeAllViews();
        binding.llSampah.removeAllViews();
        if (nik == null || nik.isEmpty()) {
            binding.tvIuranKosong.setVisibility(View.VISIBLE);
            binding.tvIuranKosong.setText("Lengkapi data diri dulu untuk melihat iuran.");
            binding.tvSampahKosong.setVisibility(View.VISIBLE);
            binding.tvSampahKosong.setText("Lengkapi data diri dulu untuk melihat uang sampah.");
            return;
        }

        binding.progressTagihan.setVisibility(View.VISIBLE);
        ApiClient.getService().getTagihan(nik).enqueue(new Callback<ApiResponse<List<TagihanIuran>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<TagihanIuran>>> call, Response<ApiResponse<List<TagihanIuran>>> response) {
                if (binding == null) return;
                binding.progressTagihan.setVisibility(View.GONE);
                binding.llIuran.removeAllViews();
                binding.llSampah.removeAllViews();
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<TagihanIuran> list = response.body().getData();
                    if (list == null || list.isEmpty()) {
                        binding.tvIuranKosong.setVisibility(View.VISIBLE);
                        binding.tvSampahKosong.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvIuranKosong.setVisibility(View.GONE);
                        binding.tvSampahKosong.setVisibility(View.GONE);
                        for (TagihanIuran item : list) {
                            binding.llIuran.addView(createBillCard(item, true));
                            binding.llSampah.addView(createBillCard(item, false));
                        }
                    }
                } else {
                    binding.tvIuranKosong.setVisibility(View.VISIBLE);
                    binding.tvSampahKosong.setVisibility(View.VISIBLE);
                    binding.tvIuranKosong.setText("Gagal memuat iuran.");
                    binding.tvSampahKosong.setText("Gagal memuat uang sampah.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<TagihanIuran>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressTagihan.setVisibility(View.GONE);
                binding.tvIuranKosong.setVisibility(View.VISIBLE);
                binding.tvSampahKosong.setVisibility(View.VISIBLE);
                binding.tvIuranKosong.setText("Gagal konek ke server.");
                binding.tvSampahKosong.setText("Gagal konek ke server.");
            }
        });
    }

    private void addPengajuanCard(PengajuanSurat item) {
        LinearLayout card = makeCard();
        card.addView(text(item.getJenisSurat(), 15, "#FFFFFF", true));
        card.addView(text("Status: " + prettyStatus(item.getStatus()), 13, statusColor(item.getStatus()), true));
        if (item.getNomorSurat() != null && !item.getNomorSurat().isEmpty()) {
            card.addView(text("Nomor surat: " + item.getNomorSurat(), 12, "#7DD3FC", false));
        }
        card.addView(text("Tanggal: " + safe(item.getTanggalPengajuan()), 12, "#8CA0C8", false));
        card.addView(text("Keperluan: " + safe(item.getKeperluan()), 13, "#C8D7F0", false));
        if (item.getCatatanAdmin() != null && !item.getCatatanAdmin().isEmpty()) {
            card.addView(text("Catatan admin: " + item.getCatatanAdmin(), 13, "#C8D7F0", false));
        }
        if (item.getFilePath() != null && !item.getFilePath().isEmpty()) {
            card.addView(text("File siap diunduh", 12, "#55F0D8", true));
            Button download = new Button(requireContext());
            download.setText("Download surat");
            download.setTextSize(12);
            download.setAllCaps(false);
            download.setTextColor(Color.parseColor("#071018"));
            download.setTypeface(download.getTypeface(), android.graphics.Typeface.BOLD);
            download.setBackgroundResource(R.drawable.bg_primary_button);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(44));
            p.setMargins(0, dp(10), 0, 0);
            download.setLayoutParams(p);
            download.setOnClickListener(v -> openLetter(item.getFilePath()));
            card.addView(download);
        }
        binding.llPengajuan.addView(card);
    }

    private LinearLayout createBillCard(TagihanIuran item, boolean iuran) {
        LinearLayout card = makeCard();
        String label = iuran ? "Iuran RT" : "Uang Sampah";
        String nominal = iuran ? money(item.getIuranRt()) : money(item.getUangSampah());
        card.addView(text(label + " - " + safe(item.getBulan()), 15, "#FFFFFF", true));
        card.addView(text("Nominal: " + nominal, 13, "#C8D7F0", false));
        card.addView(text("Status: " + prettyStatus(item.getStatus()), 13, statusColor(item.getStatus()), true));
        if (item.getTanggalBayar() != null && !item.getTanggalBayar().isEmpty()) {
            card.addView(text("Tanggal bayar: " + item.getTanggalBayar(), 12, "#8CA0C8", false));
        }
        if (item.getCatatan() != null && !item.getCatatan().isEmpty()) {
            card.addView(text("Catatan: " + item.getCatatan(), 13, "#C8D7F0", false));
        }
        return card;
    }

    private void openLetter(String relativePath) {
        try {
            String url = ApiClient.getBaseUrl() + relativePath.replaceFirst("^/+", "");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(getContext(), "Gagal membuka file surat.", Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(10), 0, 0);
        card.setLayoutParams(params);
        return card;
    }

    private TextView text(String value, int sp, String color, boolean bold) {
        TextView tv = new TextView(requireContext());
        tv.setText(value);
        tv.setTextColor(Color.parseColor(color));
        tv.setTextSize(sp);
        if (bold) tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        tv.setPadding(0, dp(2), 0, dp(2));
        return tv;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private String prettyStatus(String status) {
        return safe(status).replace("_", " ");
    }

    private String statusColor(String status) {
        if ("disetujui".equals(status) || "sudah_bayar".equals(status)) return "#38C182";
        if ("ditolak".equals(status)) return "#DC4B4B";
        if ("diproses".equals(status)) return "#E6A23C";
        return "#8CA0C8";
    }

    private String safe(String value) {
        return value != null && !value.isEmpty() ? value : "-";
    }

    private String money(String value) {
        try {
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            nf.setMaximumFractionDigits(0);
            return nf.format(new BigDecimal(value != null ? value : "0"));
        } catch (Exception e) {
            return "Rp " + safe(value);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
