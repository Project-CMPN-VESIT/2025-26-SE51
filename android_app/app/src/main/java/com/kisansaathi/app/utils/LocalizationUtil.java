package com.kisansaathi.app.utils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LocalizationUtil {

    private static final Map<String, String> cityMapHi = new HashMap<>();
    private static final Map<String, String> cityMapMr = new HashMap<>();

    private static final Map<String, String> cropMapHi = new HashMap<>();
    private static final Map<String, String> cropMapMr = new HashMap<>();

    static {
        // Cities - Hindi
        cityMapHi.put("Nagpur", "नागपुर");
        cityMapHi.put("Yavatmal", "यवतमाल");
        cityMapHi.put("Pune", "पुणे");
        cityMapHi.put("Mumbai", "मुंबई");

        // Cities - Marathi
        cityMapMr.put("Nagpur", "नागपूर");
        cityMapMr.put("Yavatmal", "यवतमाळ");
        cityMapMr.put("Pune", "पुणे");
        cityMapMr.put("Mumbai", "मुंबई");

        // Crops - Hindi
        cropMapHi.put("Cotton", "कपास");
        cropMapHi.put("Soyabean", "सोयाबीन");
        cropMapHi.put("Tur", "तुअर");
        cropMapHi.put("Chana", "चना");
        cropMapHi.put("Wheat", "गेहूं");

        // Crops - Marathi
        cropMapMr.put("Cotton", "कापूस");
        cropMapMr.put("Soyabean", "सोयाबीन");
        cropMapMr.put("Tur", "तूर");
        cropMapMr.put("Chana", "हरभरा");
        cropMapMr.put("Wheat", "गहू");
    }

    public static String getLang() {
        return Locale.getDefault().getLanguage();
    }

    // Backend API -> Android UI (Displaying localized names)
    public static String localizeCity(String city) {
        if (city == null) return "";
        String lang = getLang();
        if ("hi".equals(lang)) return cityMapHi.getOrDefault(city, city);
        if ("mr".equals(lang)) return cityMapMr.getOrDefault(city, city);
        return city; // Default English
    }

    public static String localizeCrop(String crop) {
        if (crop == null) return "";
        String lang = getLang();
        if ("hi".equals(lang)) return cropMapHi.getOrDefault(crop, crop);
        if ("mr".equals(lang)) return cropMapMr.getOrDefault(crop, crop);
        return crop;
    }

    // Android UI -> Backend API (Sending exact English names to server)
    public static String getApiCity(String uiCity) {
        if (uiCity == null) return "Nagpur";
        for (Map.Entry<String, String> entry : cityMapHi.entrySet()) {
            if (entry.getValue().equals(uiCity)) return entry.getKey();
        }
        for (Map.Entry<String, String> entry : cityMapMr.entrySet()) {
            if (entry.getValue().equals(uiCity)) return entry.getKey();
        }
        return uiCity; // If already English
    }

    public static String getApiCrop(String uiCrop) {
        if (uiCrop == null) return "Cotton";
        for (Map.Entry<String, String> entry : cropMapHi.entrySet()) {
            if (entry.getValue().equals(uiCrop)) return entry.getKey();
        }
        for (Map.Entry<String, String> entry : cropMapMr.entrySet()) {
            if (entry.getValue().equals(uiCrop)) return entry.getKey();
        }
        return uiCrop;
    }
}