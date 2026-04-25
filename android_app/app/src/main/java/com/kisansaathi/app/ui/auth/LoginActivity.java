package com.kisansaathi.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import com.kisansaathi.app.models.AuthResponse;
import com.kisansaathi.app.models.LoginRequest;
import com.kisansaathi.app.network.RetrofitClient;
import com.kisansaathi.app.ui.onboarding.LocationActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etMobile, etPin;
    private MaterialButton btnLogin, btnGuest;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);
        etMobile = findViewById(R.id.et_login_mobile);
        etPin = findViewById(R.id.et_login_pin);
        btnLogin = findViewById(R.id.btn_login);
        btnGuest = findViewById(R.id.btn_guest_login);

        btnLogin.setOnClickListener(v -> {
            String mobile = etMobile.getText().toString().trim();
            String pin = etPin.getText().toString().trim();
            if (mobile.length() == 10 && pin.length() == 4) loginUserApi(mobile, pin);
            else Toast.makeText(this, getString(R.string.check_fields), Toast.LENGTH_SHORT).show();
        });

        btnGuest.setOnClickListener(v -> {
            sessionManager.setGuestMode(true);
            sessionManager.saveUserDetails(getString(R.string.guest_farmer), getString(R.string.default_city), "");
            startActivity(new Intent(this, LocationActivity.class));
            finish();
        });

        View tvRegister = findViewById(R.id.tv_register_link);
        if (tvRegister != null) {
            tvRegister.setOnClickListener(v -> {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            });
        }
    }

    private void loginUserApi(String mobile, String pin) {
        btnLogin.setEnabled(false);
        RetrofitClient.getApiService(this).loginUser(new LoginRequest(mobile, pin)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                btnLogin.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.setGuestMode(false);
                    sessionManager.saveUserDetails(response.body().getUserName(), getString(R.string.default_city), "dummy_token");
                    startActivity(new Intent(LoginActivity.this, LocationActivity.class));
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, getString(R.string.login_failed), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this, getString(R.string.network_error), Toast.LENGTH_SHORT).show();
            }
        });
    }
}