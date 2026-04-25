package com.kisansaathi.app.data.prefs;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;
import android.util.Log;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class SessionManager {
    private static final String PREF_NAME = "KisanSaathiSecurePrefs";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_CITY = "cityName";
    private static final String KEY_LAT = "lat";
    private static final String KEY_LON = "lon";
    private static final String KEY_TOKEN = "authToken";
    private static final String KEY_IS_GUEST = "isGuest";

    private SharedPreferences prefs;

    public SessionManager(Context context) {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            prefs = EncryptedSharedPreferences.create(
                    PREF_NAME,
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            Log.e("SessionManager", "Error initializing EncryptedSharedPreferences", e);
            // Fallback to regular SharedPreferences if encryption fails (not ideal but avoids crash)
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    public void setGuestMode(boolean isGuest) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_GUEST, isGuest);
        if (isGuest) editor.putString(KEY_TOKEN, null);
        editor.apply();
    }

    public boolean isGuest() {
        return prefs.getBoolean(KEY_IS_GUEST, false);
    }

    public boolean isUserAuthorized() {
        String token = prefs.getString(KEY_TOKEN, null);
        return (token != null && !token.isEmpty()) || prefs.getBoolean(KEY_IS_GUEST, false);
    }

    public void setCityDetails(String name, float lat, float lon) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_CITY, name);
        editor.putFloat(KEY_LAT, lat);
        editor.putFloat(KEY_LON, lon);
        editor.apply();
    }

    public void saveUserDetails(String name, String city, String token) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_CITY, city);
        editor.putString(KEY_TOKEN, token);
        editor.apply();
    }

    public String getUserName() { return prefs.getString(KEY_USER_NAME, "Farmer"); }
    public String getCityName() { return prefs.getString(KEY_CITY, "Nagpur"); }
    public float getLat() { return prefs.getFloat(KEY_LAT, 21.1458f); }
    public float getLon() { return prefs.getFloat(KEY_LON, 79.0882f); }
    public String getAuthToken() { return prefs.getString(KEY_TOKEN, null); }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
