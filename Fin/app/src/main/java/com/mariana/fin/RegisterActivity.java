package com.mariana.fin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mariana.fin.model.AuthResponse;
import com.mariana.fin.model.RegisterRequest;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName;
    private EditText etPhone;
    private Button btnRegister;
    private Button btnGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);

        btnRegister.setOnClickListener(v -> attemptRegister());
        btnGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        String fullName = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (fullName.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Введите имя и телефон", Toast.LENGTH_SHORT).show();
            return;
        }

        // Простая валидация телефона — можно расширить
        if (phone.length() < 5) {
            Toast.makeText(this, "Неверный телефон", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService api = RetrofitClient.getApiService(this);
        RegisterRequest req = new RegisterRequest(fullName, phone);

        Call<AuthResponse> call = api.register(req);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful()) {
                    // Если бэк вернул токен — сохраним и войдём
                    if (response.body() != null && response.body().getToken() != null) {
                        saveToken(response.body().getToken());
                        Toast.makeText(RegisterActivity.this, "Регистрация выполнена, вы вошли в систему", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                        return;
                    }

                    // Если бэк вернул сообщение в body или пустой body — читаем сырое тело или сообщение
                    try {
                        String raw = null;
                        if (response.raw() != null && response.raw().body() != null) {
                            raw = response.raw().body().string();
                        }
                        if (raw != null && !raw.isEmpty()) {
                            Toast.makeText(RegisterActivity.this, raw, Toast.LENGTH_SHORT).show();
                        } else {
                            // Если у AuthResponse есть message
                            if (response.body() != null && response.body().getMessage() != null) {
                                Toast.makeText(RegisterActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(RegisterActivity.this, "Регистрация успешна", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(RegisterActivity.this, "Регистрация успешна", Toast.LENGTH_SHORT).show();
                    }

                    // Переходим на логин (так как токена нет)
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                } else {
                    // Попытка прочитать errorBody
                    String err = "Ошибка регистрации: HTTP " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            err += " - " + response.errorBody().string();
                        }
                    } catch (IOException ignored) { }
                    Toast.makeText(RegisterActivity.this, err, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                String msg = "Сетевая ошибка: " + t.getClass().getSimpleName() + " - " + t.getMessage();
                Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveToken(String token) {
        if (token == null) return;
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().putString("jwt_token", token).apply();
    }
}
