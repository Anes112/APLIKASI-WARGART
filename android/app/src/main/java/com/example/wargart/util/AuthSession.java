package com.example.wargart.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.wargart.models.User;

public final class AuthSession {
    private AuthSession() {}

    public static void save(Context context, User user) {
        SharedPreferences.Editor editor = context.getSharedPreferences("wargaRT", Context.MODE_PRIVATE).edit();
        editor.putString("username", user.getUsername() != null ? user.getUsername() : "");
        editor.putString("role", user.getRole() != null ? user.getRole() : "");
        editor.putString("nik", user.getNik() != null ? user.getNik() : "");
        editor.putString("phone_number", user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
        editor.putBoolean("phone_verified", user.isPhoneVerified());
        editor.apply();
    }
}
