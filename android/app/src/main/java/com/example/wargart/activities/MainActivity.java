package com.example.wargart.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.wargart.R;
import com.example.wargart.databinding.ActivityMainBinding;
import com.example.wargart.fragments.BeritaFragment;
import com.example.wargart.fragments.CariWargaFragment;
import com.example.wargart.fragments.ChatFragment;
import com.example.wargart.fragments.LayananFragment;
import com.example.wargart.fragments.ProfilFragment;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadFragment(new ProfilFragment(), "Profil Warga", "Data diri, notifikasi, dan akses layanan");
        binding.bottomNav.setSelectedItemId(R.id.nav_profil);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            String title;
            String subtitle;
            int id = item.getItemId();
            if (id == R.id.nav_profil) {
                fragment = new ProfilFragment();
                title = "Profil Warga";
                subtitle = "Data diri, notifikasi, dan akses layanan";
            } else if (id == R.id.nav_berita) {
                fragment = new BeritaFragment();
                title = "Berita RT";
                subtitle = "Informasi terbaru dan pengumuman warga";
            } else if (id == R.id.nav_layanan) {
                fragment = new LayananFragment();
                title = "Layanan Warga";
                subtitle = "Surat, iuran RT, dan uang sampah";
            } else if (id == R.id.nav_cari) {
                fragment = new CariWargaFragment();
                title = "Cari Warga";
                subtitle = "Temukan data warga berdasarkan NIK";
            } else if (id == R.id.nav_chat) {
                fragment = new ChatFragment();
                title = "Live Chat Admin";
                subtitle = "Buat sesi chat saat memang butuh bantuan";
            } else {
                fragment = new ProfilFragment();
                title = "Profil Warga";
                subtitle = "Data diri, notifikasi, dan akses layanan";
            }
            loadFragment(fragment, title, subtitle);
            return true;
        });

        binding.btnLogout.setOnClickListener(v -> {
            getSharedPreferences("wargaRT", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadFragment(Fragment fragment, String title, String subtitle) {
        binding.tvHeaderTitle.setText(title);
        binding.tvHeaderSubtitle.setText(subtitle);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
