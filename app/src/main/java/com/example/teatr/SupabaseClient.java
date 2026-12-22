package com.example.teatr;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.teatr.api.SupabaseApi;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SupabaseClient {

    private static final String SUPABASE_URL = BuildConfig.API_URL;
    private static final String SUPABASE_ANON_KEY = BuildConfig.ANON_KEY;

    private static final String PREFS_NAME = "supabase_prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_ID = "user_id";

    private static SupabaseClient instance;
    private final Context context;
    private final SupabaseApi api;
    private String accessToken;
    private String refreshToken;
    private String userId;

    private SupabaseClient(Context context) {
        this.context = context.getApplicationContext();
        loadFromPreferences();

        // Настройка OkHttpClient с интерцептором для добавления заголовков
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(BuildConfig.DEMO ? new com.example.teatr.demo.DemoBackend() : new AuthInterceptor())
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(SUPABASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
                .build();

        api = retrofit.create(SupabaseApi.class);
    }

    // Интерцептор для автоматической установки заголовков apikey и Authorization
    private class AuthInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder()
                    .header("apikey", SUPABASE_ANON_KEY)
                    .header("Content-Type", "application/json");

            String tokenSnapshot = accessToken;
            if (tokenSnapshot != null && !tokenSnapshot.isEmpty()) {
                builder.header("Authorization", "Bearer " + tokenSnapshot);
            }

            Response response = chain.proceed(builder.build());
            if (response.code() != 401 || refreshToken == null || refreshToken.isEmpty()) {
                return response;
            }

            response.close();
            String newAccessToken = refreshAccessToken();
            if (newAccessToken == null) {
                return chain.proceed(builder.build());
            }

            Request retryRequest = original.newBuilder()
                    .header("apikey", SUPABASE_ANON_KEY)
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + newAccessToken)
                    .build();
            return chain.proceed(retryRequest);
        }
    }

    // Singleton
    public static synchronized SupabaseClient getInstance(Context context) {
        if (instance == null) {
            instance = new SupabaseClient(context);
        }
        return instance;
    }

    // Получить API-интерфейс
    public SupabaseApi getApi() {
        return api;
    }

    // Сохранить токен и userId после успешного входа/регистрации
    public void setSession(String accessToken, String userId) {
        setSession(accessToken, null, userId);
    }

    public void setSession(String accessToken, String refreshToken, String userId) {
        this.accessToken = accessToken;
        if (refreshToken != null && !refreshToken.isEmpty()) {
            this.refreshToken = refreshToken;
        }
        this.userId = userId;
        SharedPreferences prefs = context.getSharedPreferences("supabase_prefs", MODE_PRIVATE);
        prefs.edit()
                .putString("access_token", accessToken)
                .putString("refresh_token", this.refreshToken)
                .putString("user_id", userId)
                .apply();
    }

    // Очистить сессию (выход)
    public void clearSession() {
        this.accessToken = null;
        this.refreshToken = null;
        this.userId = null;
        saveToPreferences();
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getUserId() {
        return userId;
    }

    public boolean isAuthenticated() {
        return accessToken != null && !accessToken.isEmpty();
    }

    // Работа с SharedPreferences
    private void saveToPreferences() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_ACCESS_TOKEN, accessToken);
        editor.putString(KEY_REFRESH_TOKEN, refreshToken);
        editor.putString(KEY_USER_ID, userId);
        editor.apply();
    }

    private void loadFromPreferences() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        accessToken = prefs.getString(KEY_ACCESS_TOKEN, null);
        refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null);
        userId = prefs.getString(KEY_USER_ID, null);
    }

    private synchronized String refreshAccessToken() {
        if (refreshToken == null || refreshToken.isEmpty()) return null;

        try {
            OkHttpClient refreshClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            JsonObject bodyJson = new JsonObject();
            bodyJson.addProperty("refresh_token", refreshToken);

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json"),
                    bodyJson.toString()
            );

            Request request = new Request.Builder()
                    .url(SUPABASE_URL + "/auth/v1/token?grant_type=refresh_token")
                    .header("apikey", SUPABASE_ANON_KEY)
                    .header("Content-Type", "application/json")
                    .post(body)
                    .build();

            try (Response response = refreshClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    clearSession();
                    return null;
                }

                JsonObject json = JsonParser.parseString(response.body().string()).getAsJsonObject();
                String newAccessToken = json.has("access_token") && !json.get("access_token").isJsonNull()
                        ? json.get("access_token").getAsString()
                        : null;
                String newRefreshToken = json.has("refresh_token") && !json.get("refresh_token").isJsonNull()
                        ? json.get("refresh_token").getAsString()
                        : refreshToken;

                if (newAccessToken == null || newAccessToken.isEmpty()) {
                    clearSession();
                    return null;
                }

                setSession(newAccessToken, newRefreshToken, userId);
                return newAccessToken;
            }
        } catch (Exception e) {
            return null;
        }
    }

    // Получить anon ключ (для запросов без токена)
    public static String getAnonKey() {
        return SUPABASE_ANON_KEY;
    }
}
