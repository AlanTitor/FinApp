package com.mariana.fin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mariana.fin.model.Transaction;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Основной экран приложения для обычного пользователя.
 * Отображает список транзакций и позволяет добавлять новые.
 */
public class MainActivity extends AppCompatActivity {

    // UI
    private RecyclerView rv;
    private TransactionAdapter adapter;
    private Button btnAdd, btnLogout;
    private TextView textViewWelcome;

    // Утилиты
    private SharedPreferences prefs;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        api = RetrofitClient.getApiService(this);

        setupUI();
    }

    /**
     * Настраиваем UI и слушатели.
     */
    private void setupUI() {
        // Приветствие пользователя
        String userName = prefs.getString("user_name", "Пользователь");
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewWelcome.setText("Привет, " + userName + "!");

        // Настройка списка транзакций
        rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter();
        rv.setAdapter(adapter);

        // Кнопки
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);

        // Переход на экран добавления транзакции
        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, AddTransactionActivity.class);
            startActivity(i);
        });

        // Выход из аккаунта
        btnLogout.setOnClickListener(v -> {
            // Чистим все данные пользователя
            prefs.edit().clear().apply();

            // Возвращаемся на стартовый экран
            Intent i = new Intent(this, WelcomeActivity.class);
            startActivity(i);
            finish(); // Закрываем этот экран
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Каждый раз при возвращении на экран обновляем список транзакций
        loadTransactions();
    }

    /**
     * Загружает список транзакций с сервера.
     */
    private void loadTransactions() {
        api.getTransactions().enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setItems(response.body());
                } else if (response.code() == 401 || response.code() == 403) {
                    // Если токен протух, разлогиниваем пользователя
                    Toast.makeText(MainActivity.this,
                            "Сессия истекла. Войдите снова.",
                            Toast.LENGTH_LONG).show();
                    prefs.edit().clear().apply();
                    startActivity(new Intent(MainActivity.this, WelcomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Ошибка загрузки: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Сетевая ошибка: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
