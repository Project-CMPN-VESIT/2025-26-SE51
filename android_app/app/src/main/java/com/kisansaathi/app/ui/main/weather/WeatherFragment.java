package com.kisansaathi.app.ui.main.weather;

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
import com.kisansaathi.app.R;
import com.kisansaathi.app.data.prefs.SessionManager;
import com.kisansaathi.app.models.CurrentWeather;
import com.kisansaathi.app.network.RetrofitClient;
import com.kisansaathi.app.utils.LocalizationUtil;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WeatherFragment extends Fragment {

    private TextView tvSearchLocation, tvMainTemp, tvMainCondition, tvHighLow;
    private TextView tvDetailHumidity, tvDetailWind, tvDetailRain, tvFarmAdvice;
    private String currentLocation;

    public WeatherFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_weather, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessionManager = new SessionManager(requireContext());
        currentLocation = sessionManager.getCityName();

        tvSearchLocation = view.findViewById(R.id.tv_search_location);
        tvMainTemp = view.findViewById(R.id.tv_main_temp);
        tvMainCondition = view.findViewById(R.id.tv_main_condition);
        tvHighLow = view.findViewById(R.id.tv_high_low);
        tvDetailHumidity = view.findViewById(R.id.tv_detail_humidity);
        tvDetailWind = view.findViewById(R.id.tv_detail_wind);
        tvDetailRain = view.findViewById(R.id.tv_detail_rain);
        tvFarmAdvice = view.findViewById(R.id.tv_farm_advice);

        // 🟢 UI Localized Fix
        tvSearchLocation.setText(LocalizationUtil.localizeCity(currentLocation));
        fetchWeatherData();
    }

    private void fetchWeatherData() {
        Context context = getContext();
        if (context == null) return;

        // 🟢 Clean Architecture usage
        String apiLocation = LocalizationUtil.getApiCity(currentLocation);
        String lang = LocalizationUtil.getLang();

        RetrofitClient.getApiService(context).getCurrentWeather(apiLocation, lang).enqueue(new Callback<CurrentWeather>() {
            @Override
            public void onResponse(@NonNull Call<CurrentWeather> call, @NonNull Response<CurrentWeather> response) {
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    CurrentWeather weather = response.body();

                    int temp = (int) weather.getTemperature();
                    int hum = weather.getHumidity();
                    double wind = weather.getWindSpeed();
                    double rain = weather.getPrecipitation();

                    tvMainTemp.setText(getString(R.string.temp_celsius_format, (float)temp));
                    tvHighLow.setText(getString(R.string.weather_high_low, (temp + 3) + "°", (temp - 4) + "°"));

                    tvDetailHumidity.setText(getString(R.string.humidity_format, hum));
                    tvDetailWind.setText(wind + " " + getString(R.string.wind_unit));
                    tvDetailRain.setText(rain + " " + getString(R.string.rain_unit));

                    String condition = (weather.getCondition() != null) ? weather.getCondition().toLowerCase() : "";
                    String emoji = "🌤️";
                    if(condition.contains("rain") || condition.contains("drizzle") || condition.contains("पाऊस") || condition.contains("बारिश")) emoji = "🌧️";
                    else if(condition.contains("cloud") || condition.contains("overcast") || condition.contains("बादल") || condition.contains("ढग")) emoji = "☁️";
                    else if(condition.contains("clear") || condition.contains("sun") || condition.contains("साफ")) emoji = "☀️";
                    else if(condition.contains("haze") || condition.contains("mist") || condition.contains("fog") || condition.contains("धुंध")) emoji = "🌫️";

                    String condText = weather.getCondition() != null ? weather.getCondition() : getString(R.string.unknown);
                    tvMainCondition.setText(emoji + " " + condText);

                    generateFarmingAdvice(weather);
                } else {
                    tvMainTemp.setText(getString(R.string.temp_placeholder));
                    tvMainCondition.setText(getString(R.string.data_unavailable));
                    Toast.makeText(getContext(), getString(R.string.weather_unavailable), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CurrentWeather> call, @NonNull Throwable t) {
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                }
                Log.e("API_ERROR", "Weather call failed: " + t.getMessage());
            }
        });
    }

    private void generateFarmingAdvice(CurrentWeather weather) {
        if(weather.getPrecipitation() > 5) {
            tvFarmAdvice.setText(getString(R.string.advice_rain));
        } else if(weather.getTemperature() > 35) {
            tvFarmAdvice.setText(getString(R.string.advice_heat));
        } else if(weather.getWindSpeed() > 20) {
            tvFarmAdvice.setText(getString(R.string.advice_wind));
        } else {
            tvFarmAdvice.setText(getString(R.string.advice_default));
        }
    }
}