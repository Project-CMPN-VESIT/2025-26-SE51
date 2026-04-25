package com.kisansaathi.app.ui.onboarding;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.button.MaterialButton;
import com.kisansaathi.app.MainActivity;
import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LocationActivity extends AppCompatActivity {
    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvResult;
    private MaterialButton btnContinue, btnDetect;
    private AutoCompleteTextView citySpinner;
    private String cityName = "Nagpur";
    private double currentLat = 21.1458, currentLon = 79.0882;
    private SessionManager sessionManager;
    private final Map<String, double[]> cityCoords = new HashMap<>();

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) getFreshLocation();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);
        sessionManager = new SessionManager(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnDetect = findViewById(R.id.btn_detect_location);
        tvResult = findViewById(R.id.tv_location_result);
        btnContinue = findViewById(R.id.btn_continue);
        citySpinner = findViewById(R.id.spinner_manual_city);

        setupManualSelection();
        btnDetect.setOnClickListener(v -> checkLocationPermission());
        btnContinue.setOnClickListener(v -> saveAndFinish());
    }

    private void setupManualSelection() {
        cityCoords.put("Nagpur", new double[]{21.1458, 79.0882});
        cityCoords.put("Yavatmal", new double[]{20.3888, 78.1204});
        cityCoords.put("Pune", new double[]{18.5204, 73.8567});
        cityCoords.put("Mumbai", new double[]{19.0760, 72.8777});

        String[] cities = cityCoords.keySet().toArray(new String[0]);
        citySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities));
        citySpinner.setOnItemClickListener((p, v, pos, id) -> {
            cityName = (String) p.getItemAtPosition(pos);
            double[] c = cityCoords.get(cityName);
            currentLat = c[0]; currentLon = c[1];
            updateUI();
        });
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getFreshLocation();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    @SuppressLint("MissingPermission")
    private void getFreshLocation() {
        btnDetect.setText(getString(R.string.fetching_gps));
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(loc -> {
                    btnDetect.setText(getString(R.string.detect_location));
                    if (loc != null) {
                        currentLat = loc.getLatitude(); currentLon = loc.getLongitude();
                        fetchAddress(currentLat, currentLon);
                    }
                });
    }

    private void fetchAddress(double lat, double lon) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            geocoder.getFromLocation(lat, lon, 1, addresses -> {
                if (!addresses.isEmpty()) {
                    cityName = addresses.get(0).getLocality();
                    runOnUiThread(this::updateUI);
                }
            });
        } else {
            try {
                List<Address> addresses = geocoder.getFromLocation(lat, lon, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    cityName = addresses.get(0).getLocality();
                    updateUI();
                }
            } catch (Exception e) { cityName = getString(R.string.location_detected); updateUI(); }
        }
    }

    private void updateUI() {
        tvResult.setVisibility(View.VISIBLE);
        tvResult.setText(getString(R.string.location_format, cityName, "Maharashtra"));
        btnContinue.setVisibility(View.VISIBLE);
    }

    private void saveAndFinish() {
        sessionManager.setCityDetails(cityName, (float)currentLat, (float)currentLon);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}