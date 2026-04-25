package com.kisansaathi.app.network;

import android.content.Context;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class OfflineCacheInterceptor implements Interceptor {
    private Context context;

    public OfflineCacheInterceptor(Context context) {
        this.context = context;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();

        // Agar internet nahi hai, toh cache se uthao (7 days stale data allowed)
        if (!NetworkUtil.isNetworkAvailable(context)) {
            int maxStale = 60 * 60 * 24 * 7;
            request = request.newBuilder()
                    .header("Cache-Control", "public, only-if-cached, max-stale=" + maxStale)
                    .removeHeader("Pragma") // Server ke anti-caching rules ko todne ke liye
                    .build();
        }
        return chain.proceed(request);
    }
}