package com.example.ecommerce.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://fakestoreapi.com/";
    private static Retrofit retrofit = null;

    public static com.example.ecommerce.api.ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(com.example.ecommerce.api.ApiService.class);
    }
}