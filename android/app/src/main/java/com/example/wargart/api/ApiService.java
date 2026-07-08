package com.example.wargart.api;

import com.example.wargart.models.Berita;
import com.example.wargart.models.Notifikasi;
import com.example.wargart.models.OtpRequestData;
import com.example.wargart.models.PengajuanSurat;
import com.example.wargart.models.TagihanIuran;
import com.example.wargart.models.User;
import com.example.wargart.models.Warga;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("login.php")
    Call<ApiResponse<User>> login(@Body Map<String, String> body);

    @POST("register.php")
    Call<ApiResponse<User>> register(@Body Map<String, String> body);

    @POST("request_otp.php")
    Call<ApiResponse<OtpRequestData>> requestOtp(@Body Map<String, String> body);

    @POST("verify_otp.php")
    Call<ApiResponse<User>> verifyOtp(@Body Map<String, String> body);

    @POST("tambah_warga.php")
    Call<ApiResponse<Warga>> tambahWarga(@Body Map<String, String> body);

    @GET("get_profil.php")
    Call<ApiResponse<Warga>> getProfil(@Query("nik") String nik);

    @GET("get_berita.php")
    Call<ApiResponse<List<Berita>>> getBerita();

    @GET("cari_warga.php")
    Call<ApiResponse<Warga>> cariWarga(@Query("nik") String nik);

    // ── CHAT ──────────────────────────────────────────────────────────────────

    @POST("start_chat.php")
    Call<ApiResponse<Map<String, String>>> startChat(@Body Map<String, String> body);

    @POST("send_message.php")
    Call<ApiResponse<Object>> sendMessage(@Body Map<String, String> body);

    @GET("get_messages.php")
    Call<ApiResponse<List<Map<String, String>>>> getMessages(
            @Query("session_id") String sessionId,
            @Query("last_id") String lastId
    );

    @POST("close_chat.php")
    Call<ApiResponse<Object>> closeChat(@Body Map<String, String> body);

    @GET("get_sessions.php")
    Call<ApiResponse<List<Map<String, String>>>> getSessions(@Query("admin_id") String adminId);

    @GET("get_chat_history.php")
    Call<ApiResponse<List<Map<String, String>>>> getChatHistory(@Query("admin_id") String adminId);

    @POST("admin_status.php")
    Call<ApiResponse<Object>> updateAdminStatus(@Body Map<String, String> body);

    @POST("ajukan_surat.php")
    Call<ApiResponse<Object>> ajukanSurat(@Body Map<String, String> body);

    @GET("get_pengajuan_surat.php")
    Call<ApiResponse<List<PengajuanSurat>>> getPengajuanSurat(@Query("nik") String nik);

    @GET("get_tagihan.php")
    Call<ApiResponse<List<TagihanIuran>>> getTagihan(@Query("nik") String nik);

    @GET("get_notifikasi.php")
    Call<ApiResponse<List<Notifikasi>>> getNotifikasi(@Query("nik") String nik);
}
