package com.kisansaathi.app.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import com.kisansaathi.app.ui.auth.LoginActivity;

public class LanguageActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        findViewById(R.id.btn_lang_english).setOnClickListener(v -> setLangAndAuth("en"));
        findViewById(R.id.btn_lang_marathi).setOnClickListener(v -> setLangAndAuth("mr"));
        findViewById(R.id.btn_lang_hindi).setOnClickListener(v -> setLangAndAuth("hi"));
    }

    private void setLangAndAuth(String langCode) {
        // 1. Language apply karo
        LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(langCode);
        AppCompatDelegate.setApplicationLocales(appLocale);

        SessionManager session = new SessionManager(this);
        Intent intent;

        // 2. FLOW CONTROL
        if (session.isUserAuthorized()) {
            // Case: Profile se aaya hai (Already logged in/guest) -> Dashboard
            intent = new Intent(this, com.kisansaathi.app.MainActivity.class);
        } else {
            // Case: App Start -> Fresh User -> Login/Register Flow
            intent = new Intent(this, LoginActivity.class);
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}