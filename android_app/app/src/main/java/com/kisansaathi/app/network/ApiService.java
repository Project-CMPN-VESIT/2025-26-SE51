package com.kisansaathi.app.network;

import com.kisansaathi.app.models.CurrentWeather;
import com.kisansaathi.app.models.DailyWeather;
import com.kisansaathi.app.models.MarketPrice;
import com.kisansaathi.app.models.AuthResponse;
import com.kisansaathi.app.models.RegisterRequest;
import com.kisansaathi.app.models.LoginRequest;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @GET("api/weather/current")
    Call<CurrentWeather> getCurrentWeather(
            @Query("location") String location,
            @Query("lang") String lang
    );

    @GET("api/weather/forecast")
    Call<List<DailyWeather>> getWeatherForecast(@Query("location") String location);

    @POST("api/auth/register")
    Call<AuthResponse> registerUser(@Body RegisterRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> loginUser(@Body LoginRequest request);

    @GET("api/market/prices")
    Call<List<MarketPrice>> getMarketPricesWithLocation(
            @Query("crop") String crop,
            @Query("lat") double lat,
            @Query("lon") double lon,
            @Query("lang") String lang
    );
}