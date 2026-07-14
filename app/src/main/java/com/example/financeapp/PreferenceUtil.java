package com.example.financeapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

public class PreferenceUtil {

    private static final String PREF_NAME = "finance_pref";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_USER_ID = "user_id";
    private static final String XOR_KEY = "FinanceAppKey2024";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ---- Credentials ----
    public static void saveCredentials(Context context, String username, String password) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.putString(KEY_USERNAME, username);
        String encrypted = xorEncrypt(password, XOR_KEY);
        editor.putString(KEY_PASSWORD, Base64.encodeToString(
                encrypted.getBytes(), Base64.DEFAULT));
        editor.apply();
    }

    public static String loadUsername(Context context) {
        return getPrefs(context).getString(KEY_USERNAME, "");
    }

    public static String loadPassword(Context context) {
        String encoded = getPrefs(context).getString(KEY_PASSWORD, "");
        if (encoded.isEmpty()) return "";
        try {
            byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
            return xorEncrypt(new String(bytes), XOR_KEY);
        } catch (Exception e) {
            return "";
        }
    }

    // ---- Remember state ----
    public static void saveRememberState(Context context, boolean remember) {
        getPrefs(context).edit().putBoolean(KEY_REMEMBER, remember).apply();
    }

    public static boolean loadRememberState(Context context) {
        return getPrefs(context).getBoolean(KEY_REMEMBER, false);
    }

    // ---- User ID ----
    public static void saveUserId(Context context, int userId) {
        getPrefs(context).edit().putInt(KEY_USER_ID, userId).apply();
    }

    public static int loadUserId(Context context) {
        return getPrefs(context).getInt(KEY_USER_ID, -1);
    }

    // ---- Clear ----
    public static void clearAll(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    public static void clearCredentials(Context context) {
        SharedPreferences.Editor editor = getPrefs(context).edit();
        editor.remove(KEY_USERNAME);
        editor.remove(KEY_PASSWORD);
        editor.remove(KEY_REMEMBER);
        editor.apply();
    }

    // ---- XOR ----
    private static String xorEncrypt(String input, String key) {
        StringBuilder sb = new StringBuilder();
        int kl = key.length();
        for (int i = 0; i < input.length(); i++) {
            sb.append((char) (input.charAt(i) ^ key.charAt(i % kl)));
        }
        return sb.toString();
    }
}
