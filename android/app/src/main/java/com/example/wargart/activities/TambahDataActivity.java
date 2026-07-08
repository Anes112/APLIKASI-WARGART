package com.example.wargart.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.ActivityTambahDataBinding;
import com.example.wargart.models.Warga;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TambahDataActivity extends AppCompatActivity {
    ActivityTambahDataBinding binding;
    String username;
    String selectedPhotoBase64 = "";
    String selectedPhotoExt = "";
    ActivityResultLauncher<String> photoPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTambahDataBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        username = getIntent().getStringExtra("username");
        setupPhotoPicker();
        setupDateFields();

        String[] jk = {"Laki-laki", "Perempuan"};
        String[] agama = {"Islam", "Kristen", "Katolik", "Hindu", "Buddha", "Konghucu"};
        String[] status = {"Belum Kawin", "Kawin", "Cerai Hidup", "Cerai Mati"};
        String[] wn = {"WNI", "WNA"};
        String[] hubungan = {"Kepala Keluarga", "Suami", "Istri", "Anak", "Menantu", "Cucu", "Orang Tua", "Mertua", "Anggota Keluarga", "Lainnya"};

        binding.spinnerJk.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, jk));
        binding.spinnerAgama.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, agama));
        binding.spinnerStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, status));
        binding.spinnerWn.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, wn));
        binding.spinnerHubungan.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, hubungan));

        binding.btnPilihFoto.setOnClickListener(v -> photoPicker.launch("image/*"));
        binding.btnSimpan.setOnClickListener(v -> simpan());
        binding.btnSkip.setOnClickListener(v -> goToMain());
    }

    private void setupPhotoPicker() {
        photoPicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri == null) {
                return;
            }
            try {
                preparePhoto(uri);
            } catch (Exception e) {
                selectedPhotoBase64 = "";
                selectedPhotoExt = "";
                binding.tvFotoStatus.setText("Foto gagal diproses. Coba file lain.");
                Toast.makeText(this, "Foto gagal diproses", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupDateFields() {
        binding.etTanggalLahir.setOnClickListener(v -> showDatePicker(binding.etTanggalLahir));
        binding.etBerlaku.setOnClickListener(v -> showDatePicker(binding.etBerlaku));
    }

    private void showDatePicker(EditText target) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                target.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        picker.show();
    }

    private void preparePhoto(Uri uri) throws Exception {
        Bitmap bitmap;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            bitmap = BitmapFactory.decodeStream(input);
        }
        if (bitmap == null) {
            throw new IllegalArgumentException("Invalid image");
        }

        Bitmap scaled = scaleBitmap(bitmap, 1080);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 86, output);

        selectedPhotoBase64 = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
        selectedPhotoExt = "jpg";

        Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(binding.ivFotoPreview);
        binding.tvFotoStatus.setText("Foto siap diunggah.");
    }

    private Bitmap scaleBitmap(Bitmap bitmap, int maxSide) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int longest = Math.max(width, height);
        if (longest <= maxSide) {
            return bitmap;
        }
        float ratio = (float) maxSide / (float) longest;
        return Bitmap.createScaledBitmap(bitmap, Math.round(width * ratio), Math.round(height * ratio), true);
    }

    private void simpan() {
        String nik = binding.etNik.getText().toString().trim();
        String nama = binding.etNama.getText().toString().trim();
        String tempatLahir = binding.etTempatLahir.getText().toString().trim();
        String tanggalLahir = binding.etTanggalLahir.getText().toString().trim();
        String alamat = binding.etAlamat.getText().toString().trim();
        String pekerjaan = binding.etPekerjaan.getText().toString().trim();
        String berlaku = binding.etBerlaku.getText().toString().trim();
        String noKk = binding.etNoKk.getText().toString().trim();

        if (nik.isEmpty() || nama.isEmpty()) {
            Toast.makeText(this, "NIK dan nama wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnSimpan.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("nik", nik);
        body.put("nama", nama);
        body.put("tempat_lahir", tempatLahir);
        body.put("tanggal_lahir", tanggalLahir);
        body.put("jenis_kelamin", binding.spinnerJk.getSelectedItem().toString());
        body.put("alamat", alamat);
        body.put("agama", binding.spinnerAgama.getSelectedItem().toString());
        body.put("status_perkawinan", binding.spinnerStatus.getSelectedItem().toString());
        body.put("pekerjaan", pekerjaan);
        body.put("kewarganegaraan", binding.spinnerWn.getSelectedItem().toString());
        body.put("berlaku_hingga", berlaku);
        body.put("no_kk", noKk);
        body.put("status_hubungan", binding.spinnerHubungan.getSelectedItem().toString());
        body.put("foto_base64", selectedPhotoBase64);
        body.put("foto_ext", selectedPhotoExt);

        ApiClient.getService().tambahWarga(body).enqueue(new Callback<ApiResponse<Warga>>() {
            @Override
            public void onResponse(Call<ApiResponse<Warga>> call, Response<ApiResponse<Warga>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSimpan.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    SharedPreferences.Editor editor = getSharedPreferences("wargaRT", MODE_PRIVATE).edit();
                    editor.putString("nik", body.get("nik"));
                    editor.apply();
                    Toast.makeText(TambahDataActivity.this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show();
                    goToMain();
                } else {
                    String msg = response.body() != null ? response.body().getMessage() : "Gagal menyimpan data";
                    Toast.makeText(TambahDataActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Warga>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSimpan.setEnabled(true);
                Toast.makeText(TambahDataActivity.this, "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
