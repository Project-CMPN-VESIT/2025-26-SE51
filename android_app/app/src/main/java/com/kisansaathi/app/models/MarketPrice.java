package com.kisansaathi.app.models;

import com.google.gson.annotations.SerializedName;

public class MarketPrice {
    @SerializedName("Mandi")
    private String mandi;

    @SerializedName("Price (₹/Quintal)")
    private double price;

    @SerializedName("Distance (km)")
    private String distance;

    @SerializedName("Time")
    private String time;

    // Getters
    public String getMandi() { return mandi; }
    public double getPrice() { return price; }
    public String getDistance() { return distance; }
    public String getTime() { return time; }

    // Setters (Optional for GSON but good to have)
    public void setMandi(String mandi) { this.mandi = mandi; }
    public void setPrice(double price) { this.price = price; }
}