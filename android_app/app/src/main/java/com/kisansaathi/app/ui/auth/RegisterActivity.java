package com.kisansaathi.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.kisansaathi.app.R;
import com.kisansaathi.app.models.AuthResponse;
import com.kisansaathi.app.models.RegisterRequest;
import com.kisansaathi.app.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressWarnings("SpellCheckingInspection")
public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "KisanSaathi_Debug";
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        TextInputEditText etName = findViewById(R.id.et_name);
        TextInputEditText etMobile = findViewById(R.id.et_mobile);
        TextInputEditText etPin = findViewById(R.id.et_pin);
        TextView tvLoginLink = findViewById(R.id.tv_login_link);

        btnRegister = findViewById(R.id.btn_register);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String mobile = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
            String pin = etPin.getText() != null ? etPin.getText().toString().trim() : "";

            if (name.isEmpty() || mobile.length() != 10 || pin.length() != 4) {
                Toast.makeText(this, getString(R.string.check_fields), Toast.LENGTH_SHORT).show();
                return;
            }
            registerUserApi(name, mobile, pin);
        });

        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void registerUserApi(String name, String mobile, String pin) {
        btnRegister.setEnabled(false);
        btnRegister.setText(getString(R.string.registering));

        RegisterRequest request = new RegisterRequest(name, mobile, pin);

        RetrofitClient.getApiService(RegisterActivity.this).registerUser(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText(getString(R.string.btn_register));

                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, getString(R.string.register_success), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, getString(R.string.error_code_format, response.code()), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText(getString(R.string.btn_register));
                Toast.makeText(RegisterActivity.this, getString(R.string.network_error), Toast.LENGTH_LONG).show();
            }
        });
    }
}