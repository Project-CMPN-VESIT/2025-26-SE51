package com.kisansaathi.app.ui.dashboard;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;

import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import com.kisansaathi.app.models.CurrentWeather;
import com.kisansaathi.app.network.RetrofitClient;
import com.kisansaathi.app.ui.main.market.MarketFragment;
import com.kisansaathi.app.ui.main.weather.WeatherFragment;
import com.kisansaathi.app.utils.LocalizationUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private TextView tvLocation, tvTemperature, tvCondition;
    private TextView tvHumidity, tvWind, tvRain, tvSmartAlert, tvGreeting;
    private MaterialButton btnMarket, btnWeather;
    private String currentLocation;

    public DashboardFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessionManager = new SessionManager(requireContext());
        String userName = sessionManager.getUserName();
        currentLocation = sessionManager.getCityName();

        tvGreeting = view.findViewById(R.id.tv_greeting);
        if (tvGreeting != null) {
            tvGreeting.setText(getString(R.string.welcome_user, userName));
        }

        tvLocation = view.findViewById(R.id.tv_location);
        tvTemperature = view.findViewById(R.id.tv_temperature);
        tvCondition = view.findViewById(R.id.tv_condition);
        tvHumidity = view.findViewById(R.id.tv_humidity);
        tvWind = view.findViewById(R.id.tv_wind);
        tvRain = view.findViewById(R.id.tv_rain);
        tvSmartAlert = view.findViewById(R.id.tv_smart_alert);
        btnMarket = view.findViewById(R.id.btn_quick_market);
        btnWeather = view.findViewById(R.id.btn_quick_weather);

        // 🟢 UI Localized Fix
        tvLocation.setText(LocalizationUtil.localizeCity(currentLocation));

        fetchWeatherData();

        btnMarket.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new MarketFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        btnWeather.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new WeatherFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    private void fetchWeatherData() {
        Context context = getContext();
        if (context == null) return;

        // 🟢 Clean Architecture: Get API safe name and device language
        String apiLocation = LocalizationUtil.getApiCity(currentLocation);
        String lang = LocalizationUtil.getLang();

        Call<CurrentWeather> call = RetrofitClient.getApiService(context).getCurrentWeather(apiLocation, lang);

        call.enqueue(new Callback<CurrentWeather>() {
            @Override
            public void onResponse(@NonNull Call<CurrentWeather> call, @NonNull Response<CurrentWeather> response) {
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    CurrentWeather weather = response.body();

                    tvTemperature.setText(getString(R.string.temp_celsius_format, weather.getTemperature()));
                    tvCondition.setText(weather.getCondition() != null ? weather.getCondition() : getString(R.string.unknown));
                    tvHumidity.setText(getString(R.string.humidity_format, weather.getHumidity()));
                    tvWind.setText(getString(R.string.wind_format, weather.getWindSpeed()));
                    tvRain.setText(getString(R.string.rain_format, weather.getPrecipitation()));

                    if (weather.getTemperature() < 10) {
                        tvSmartAlert.setVisibility(View.VISIBLE);
                        tvSmartAlert.setText(getString(R.string.frost_warning));
                    } else if (weather.getPrecipitation() > 10) {
                        tvSmartAlert.setVisibility(View.VISIBLE);
                        tvSmartAlert.setText(getString(R.string.rain_alert));
                    } else {
                        tvSmartAlert.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(getContext(), getString(R.string.error_weather_load), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CurrentWeather> call, @NonNull Throwable t) {
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                }
                Log.e("API_ERROR", "Network call failed: " + t.getMessage());
            }
        });
    }
}