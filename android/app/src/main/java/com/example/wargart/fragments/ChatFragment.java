package com.example.wargart.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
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
import com.example.wargart.databinding.FragmentChatBinding;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatFragment extends Fragment {
    FragmentChatBinding binding;
    String sessionId = "";
    String lastId = "0";
    String username;
    String nik;
    Handler pollingHandler = new Handler();
    Runnable pollingRunnable;
    List<Map<String, String>> messageList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("wargaRT", MODE_PRIVATE);
        username = prefs.getString("username", "");
        nik = prefs.getString("nik", "");

        binding.layoutStart.setVisibility(View.VISIBLE);
        binding.layoutLoading.setVisibility(View.GONE);
        binding.layoutChat.setVisibility(View.GONE);
        binding.btnTutupChat.setVisibility(View.GONE);
        binding.btnMulaiChat.setOnClickListener(v -> startChat());
        binding.btnKirim.setOnClickListener(v -> kirimPesan());
        binding.btnTutupChat.setOnClickListener(v -> tutupChat());
    }

    private void startChat() {
        if (!sessionId.isEmpty()) return;
        binding.layoutStart.setVisibility(View.GONE);
        binding.layoutLoading.setVisibility(View.VISIBLE);
        binding.layoutChat.setVisibility(View.GONE);
        binding.btnTutupChat.setVisibility(View.GONE);

        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("user_nik", nik);

        ApiClient.getService().startChat(body).enqueue(new Callback<ApiResponse<Map<String, String>>>() {
            @Override
            public void onResponse(Call<ApiResponse<Map<String, String>>> call, Response<ApiResponse<Map<String, String>>> response) {
                if (binding == null) return;
                binding.layoutLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Map<String, String> data = response.body().getData();
                    sessionId = data.get("id");
                    String status = data.get("status");

                    binding.layoutChat.setVisibility(View.VISIBLE);
                    binding.btnTutupChat.setVisibility(View.VISIBLE);

                    if ("waiting".equals(status)) {
                        binding.tvStatus.setText("Menunggu admin tersedia...");
                        binding.tvStatus.setTextColor(0xFFE6A23C);
                    } else {
                        binding.tvStatus.setText("Terhubung dengan admin");
                        binding.tvStatus.setTextColor(0xFF38C182);
                    }

                    startPolling();
                } else {
                    binding.layoutStart.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Gagal memulai chat!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
                binding.layoutLoading.setVisibility(View.GONE);
                binding.layoutStart.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Gagal konek ke server!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startPolling() {
        pollingRunnable = new Runnable() {
            @Override
            public void run() {
                if (sessionId.isEmpty()) return;
                ApiClient.getService().getMessages(sessionId, lastId).enqueue(new Callback<ApiResponse<List<Map<String, String>>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<Map<String, String>>>> call, Response<ApiResponse<List<Map<String, String>>>> response) {
                        if (binding == null) return;
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            List<Map<String, String>> messages = response.body().getData();
                            if (messages != null && !messages.isEmpty()) {
                                for (Map<String, String> msg : messages) {
                                    messageList.add(msg);
                                    lastId = msg.get("id");
                                    tampilPesan(msg);
                                }
                                binding.scrollView.post(() -> binding.scrollView.fullScroll(View.FOCUS_DOWN));
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<Map<String, String>>>> call, Throwable t) {
                    }
                });
                pollingHandler.postDelayed(this, 3000);
            }
        };
        pollingHandler.post(pollingRunnable);
    }

    private void tampilPesan(Map<String, String> msg) {
        boolean isMe = "user".equals(msg.get("sender"));
        View bubble = LayoutInflater.from(getContext()).inflate(
                isMe ? R.layout.item_chat_right : R.layout.item_chat_left,
                binding.llMessages, false);

        android.widget.TextView tvPesan = bubble.findViewById(R.id.tvPesan);
        android.widget.TextView tvWaktu = bubble.findViewById(R.id.tvWaktu);
        android.widget.TextView tvNama = bubble.findViewById(R.id.tvNama);

        tvPesan.setText(msg.get("pesan"));
        tvWaktu.setText(msg.get("created_at") != null ? msg.get("created_at").substring(11, 16) : "");
        if (tvNama != null) {
            tvNama.setText(msg.get("sender_name"));
        }

        binding.llMessages.addView(bubble);
    }

    private void kirimPesan() {
        String pesan = binding.etPesan.getText().toString().trim();
        if (pesan.isEmpty()) return;
        if (sessionId.isEmpty()) {
            Toast.makeText(getContext(), "Sesi chat belum aktif!", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.etPesan.setText("");
        binding.btnKirim.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("session_id", sessionId);
        body.put("sender", "user");
        body.put("sender_name", username);
        body.put("pesan", pesan);

        ApiClient.getService().sendMessage(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                binding.btnKirim.setEnabled(true);
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                binding.btnKirim.setEnabled(true);
                Toast.makeText(getContext(), "Gagal kirim pesan!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void tutupChat() {
        if (sessionId.isEmpty()) return;

        Map<String, String> body = new HashMap<>();
        body.put("session_id", sessionId);

        ApiClient.getService().closeChat(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                if (binding == null) return;
                Toast.makeText(getContext(), "Chat selesai. Terima kasih!", Toast.LENGTH_SHORT).show();
                sessionId = "";
                lastId = "0";
                messageList.clear();
                binding.llMessages.removeAllViews();
                binding.layoutChat.setVisibility(View.GONE);
                binding.layoutStart.setVisibility(View.VISIBLE);
                binding.btnTutupChat.setVisibility(View.GONE);
                binding.tvStatus.setText("Belum ada sesi chat aktif");
                binding.tvStatus.setTextColor(0xFFA7C2CC);
                stopPolling();
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Toast.makeText(getContext(), "Gagal menutup chat!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void stopPolling() {
        if (pollingHandler != null && pollingRunnable != null) {
            pollingHandler.removeCallbacks(pollingRunnable);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopPolling();
        binding = null;
    }

    @Override
    public void onStop() {
        super.onStop();
        stopPolling();
    }
}
