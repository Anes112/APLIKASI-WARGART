package com.example.wargart.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.wargart.R;
import com.example.wargart.api.ApiClient;
import com.example.wargart.api.ApiResponse;
import com.example.wargart.databinding.FragmentBeritaBinding;
import com.example.wargart.models.Berita;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BeritaFragment extends Fragment {
    FragmentBeritaBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBeritaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadBerita();
        binding.swipeRefresh.setOnRefreshListener(this::loadBerita);
    }

    private void loadBerita() {
        binding.progressBar.setVisibility(View.VISIBLE);
        ApiClient.getService().getBerita().enqueue(new Callback<ApiResponse<List<Berita>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Berita>>> call, Response<ApiResponse<List<Berita>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Berita> list = response.body().getData();
                    binding.llBerita.removeAllViews();
                    if (list.isEmpty()) {
                        binding.tvKosong.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvKosong.setVisibility(View.GONE);
                        for (Berita b : list) {
                            addBeritaCard(b);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Berita>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addBeritaCard(Berita b) {
        View card = LayoutInflater.from(getContext()).inflate(R.layout.item_berita, binding.llBerita, false);
        android.widget.TextView tvJudul = card.findViewById(R.id.tvJudul);
        android.widget.TextView tvIsi = card.findViewById(R.id.tvIsi);
        android.widget.TextView tvTanggal = card.findViewById(R.id.tvTanggal);
        tvJudul.setText(b.getJudul());
        tvIsi.setText(b.getIsi().length() > 150 ? b.getIsi().substring(0, 150) + "..." : b.getIsi());
        tvTanggal.setText(b.getTanggalPosting());
        binding.llBerita.addView(card);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
