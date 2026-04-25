package com.kisansaathi.app.models;

import com.google.gson.annotations.SerializedName;

public class CurrentWeather {

    // FIX: Updated to match backend's "temp" key
    @SerializedName("temp")
    private double temperature;

    // FIX: Updated to match backend's "hum" key
    @SerializedName("hum")
    private int humidity;

    // FIX: Updated to match backend's "wind" key
    @SerializedName("wind")
    private double windSpeed;

    // FIX: Updated to match backend's "rain" key
    @SerializedName("rain")
    private double precipitation;

    // FIX: Updated to match backend's "cond" key
    @SerializedName("cond")
    private String condition;

    @SerializedName("Status")
    private String status;

    // --- GETTERS ---
    public double getTemperature() { return temperature; }
    public int getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public double getPrecipitation() { return precipitation; }
    public String getCondition() { return condition; }
    public String getStatus() { return status; }

    // --- SETTERS ---
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public void setHumidity(int humidity) { this.humidity = humidity; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
    public void setPrecipitation(double precipitation) { this.precipitation = precipitation; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setStatus(String status) { this.status = status; }
}