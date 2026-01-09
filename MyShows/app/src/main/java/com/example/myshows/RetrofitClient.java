package com.example.myshows;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static final String BASE_URL =
            "https://kinopoiskapiunofficial.tech/";

    private static Retrofit retrofit;

    private RetrofitClient() {
        // запрет на создание экземпляра
    }

    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static KinopoiskApi getApi() {
        return getRetrofit().create(KinopoiskApi.class);
    }
}

