package com.kisansaathi.app.models;

import com.google.gson.annotations.SerializedName;

public class DailyWeather {

    @SerializedName("Date")
    private String date;

    @SerializedName("Temperature (°C)")
    private double temperature;

    @SerializedName("Condition")
    private String condition;

    @SerializedName("Precipitation (mm)")
    private double precipitation;

    public String getDate() { return date; }
    public double getTemperature() { return temperature; }
    public String getCondition() { return condition; }
    public double getPrecipitation() { return precipitation; }
}