package com.mariana.fin.network;

import android.content.Context;
import android.content.SharedPreferences;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Класс для создания и настройки Retrofit клиента.
 * Обеспечивает централизованный доступ к ApiService.
 */
public class RetrofitClient {

    // URL вашего бэкенда. 10.0.2.2 - это специальный адрес
    // для доступа к localhost хост-машины из эмулятора Android.
    public static final String BASE_URL = "http://10.0.2.2:8080/";

    /**
     * Создает и настраивает экземпляр ApiService.
     * @param context Контекст приложения для доступа к SharedPreferences.
     * @return Готовый к использованию экземпляр ApiService.
     */
    public static ApiService getApiService(Context context) {
        // Получаем SharedPreferences для доступа к токену
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);

        // Создаем интерцептор для логирования всех сетевых запросов и ответов.
        // Очень полезно для отладки.
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Создаем OkHttpClient и добавляем к нему интерцептор, который будет
        // автоматически добавлять заголовок Authorization с JWT токеном ко всем запросам.
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    // Получаем токен из SharedPreferences
                    String token = prefs.getString("jwt_token", null);
                    Request.Builder builder = chain.request().newBuilder();
                    if (token != null && !token.isEmpty()) {
                        // Если токен есть, добавляем его в заголовок
                        builder.header("Authorization", "Bearer " + token);
                    }
                    return chain.proceed(builder.build());
                })
                .addInterceptor(logging) // Добавляем логирование
                .build();

        // Создаем экземпляр Retrofit.
        // Каждый раз создаем новый, чтобы OkHttpClient с актуальным токеном был передан.
        return new Retrofit.Builder()
                .baseUrl(BASE_URL) // Базовый URL
                .client(client) // Наш настроенный OkHttpClient
                .addConverterFactory(GsonConverterFactory.create()) // Конвертер для JSON
                .build()
                .create(ApiService.class); // Создаем реализацию нашего API интерфейса
    }
}
