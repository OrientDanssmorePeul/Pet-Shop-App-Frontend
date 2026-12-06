package com.example.adurepets;

import android.content.Context;

import com.squareup.moshi.Moshi;
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.moshi.MoshiConverterFactory;

public class RetrofitInstance {
//    Home Wi-Fi
//    http://192.168.0.246:8080/
//    Local PC
//    http://10.0.2.2:8080/
//    Phone Hostpot
//    http://10.42.193.158:8080/
//    Ngrok
//    https://prodigy-armored-succulent.ngrok-free.dev
    public static final String BASE_URL = "https://prodigy-armored-succulent.ngrok-free.dev/";

    private static final Moshi moshi = new Moshi.Builder()
            .add(new KotlinJsonAdapterFactory())
            .build();

    // Volatile variable for thread safety with double-checked locking
    private static volatile ApiService api;

    // Private constructor to prevent instantiation
    private RetrofitInstance() {}

    // Public method that replaces "by lazy"
    public static ApiService getApi(Context context) {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(context))
                .build();


        if (api == null) {
            synchronized (RetrofitInstance.class) {
                if (api == null) {
                    api = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(client)
                            .addConverterFactory(MoshiConverterFactory.create(moshi))
                            .build()
                            .create(ApiService.class);
                }
            }
        }
        return api;
    }
}
