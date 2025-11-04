package com.mariana.fin.network;

import com.mariana.fin.model.Account;
import com.mariana.fin.model.AuthRequest;
import com.mariana.fin.model.AuthResponse;
import com.mariana.fin.model.CreateAccountRequest;
import com.mariana.fin.model.RegisterRequest; // <-- добавлено
import com.mariana.fin.model.Transaction;
import com.mariana.fin.model.TransactionDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    @POST("api/auth/login")
    Call<AuthResponse> login(@Body AuthRequest req);

    // теперь принимаем RegisterRequest с полями fullName и phone
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest req);

    @GET("api/transactions")
    Call<List<Transaction>> getTransactions();

    @POST("api/transactions")
    Call<Transaction> createTransaction(@Body TransactionDto dto);

    @GET("api/accounts")
    Call<List<Account>> getAccounts();

    @POST("api/accounts")
    Call<Account> createAccount(@Body CreateAccountRequest request);
}
