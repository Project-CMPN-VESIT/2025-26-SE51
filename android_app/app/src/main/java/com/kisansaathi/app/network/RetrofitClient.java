package com.kisansaathi.app.network;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String TAG = "KisanSaathi_Net";
    private static volatile Retrofit retrofit = null;

    private static String getBaseUrl() {
        if (isEmulator()) {
            Log.d(TAG, "Environment: Emulator. Using 10.0.2.2");
            return "http://10.0.2.2:8000/";
        } else {
            // TERA CURRENT WIFI IP (Ensure it's correct)
            Log.d(TAG, "Environment: Physical Device. Using WiFi IP");
            return "http://172.24.153.74:8000/";
        }
    }

    private static boolean isEmulator() {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu");
    }

    // MANDATORY: Context add kiya hai
    public static ApiService getApiService(Context context) {
        if (retrofit == null) {
            synchronized (RetrofitClient.class) {
                if (retrofit == null) {
                    // 1. 10MB Cache Allocation on Device Storage
                    File httpCacheDirectory = new File(context.getApplicationContext().getCacheDir(), "kisansaathi_offline_cache");
                    Cache cache = new Cache(httpCacheDirectory, 10 * 1024 * 1024);

                    // 2. Online Interceptor: Forces caching even if backend says "no-cache"
                    Interceptor onlineInterceptor = chain -> {
                        Response response = chain.proceed(chain.request());
                        int maxAge = 60 * 5; // Online hone par 5 min tak purana data use karega (Saves API calls)
                        return response.newBuilder()
                                .header("Cache-Control", "public, max-age=" + maxAge)
                                .removeHeader("Pragma")
                                .build();
                    };

                    // 3. Attach Everything to OkHttpClient
                    OkHttpClient okHttpClient = new OkHttpClient.Builder()
                            .cache(cache)
                            .addInterceptor(new OfflineCacheInterceptor(context.getApplicationContext())) // For Offline
                            .addNetworkInterceptor(onlineInterceptor)             // For Online
                            .connectTimeout(60, TimeUnit.SECONDS)                 // Gov API Buffer
                            .readTimeout(60, TimeUnit.SECONDS)
                            .writeTimeout(60, TimeUnit.SECONDS)
                            .build();

                    retrofit = new Retrofit.Builder()
                            .baseUrl(getBaseUrl())
                            .client(okHttpClient)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit.create(ApiService.class);
    }
}
