package com.mariana.fin.network;

import com.mariana.fin.model.Account;
import com.mariana.fin.model.AuthResponse;
import com.mariana.fin.model.AdminLoginRequest;
import com.mariana.fin.model.CreateAccountRequest;
import com.mariana.fin.model.RegisterRequest;
import com.mariana.fin.model.Transaction;
import com.mariana.fin.model.TransactionDto;
import com.mariana.fin.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * Интерфейс, описывающий все API-эндпоинты.
 * Retrofit использует его для генерации кода для сетевых запросов.
 */
public interface ApiService {

    /**
     * Вход для администратора по логину и паролю.
     */
    @POST("api/auth/admin-login")
    Call<AuthResponse> login(@Body AdminLoginRequest req);

    /**
     * Регистрация нового пользователя по имени и телефону.
     */
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest req);

    /**
     * Упрощенный вход для уже зарегистрированного пользователя по телефону.
     */
    @POST("api/auth/auto-login")
    Call<AuthResponse> autoLogin(@Body RegisterRequest req);

    /**
     * Получение списка всех транзакций текущего пользователя.
     */
    @GET("api/transactions")
    Call<List<Transaction>> getTransactions();

    /**
     * Создание новой транзакции.
     */
    @POST("api/transactions")
    Call<Transaction> createTransaction(@Body TransactionDto dto);

    /**
     * Получение списка всех счетов текущего пользователя.
     */
    @GET("api/accounts")
    Call<List<Account>> getAccounts();

    /**
     * Создание нового счета.
     */
    @POST("api/accounts")
    Call<Account> createAccount(@Body CreateAccountRequest request);

    /**
     * (Админ) Получение списка всех пользователей в системе.
     */
    @GET("api/admin/users")
    Call<List<User>> getUsers();

    /**
     * (Админ) Получение детальной информации о пользователе по его ID.
     */
    @GET("api/admin/users/{id}")
    Call<User> getUser(@Path("id") long id);

    /**
     * Создание администратора. Вызывается один раз при старте приложения.
     */
    @POST("api/auth/create-admin")
    Call<AuthResponse> createAdmin(@Body AdminLoginRequest req);
}
