package com.mariana.fin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mariana.fin.model.User;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Экран администратора.
 * Отображает список всех пользователей в системе.
 */
public class AdminActivity extends AppCompatActivity implements UserAdapter.OnUserClickListener {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        api = RetrofitClient.getApiService(this);

        setupRecyclerView();
        setupLogoutButton();

        // Загружаем пользователей при создании экрана
        loadUsers();
    }

    /**
     * Настраивает RecyclerView для отображения списка пользователей.
     */
    private void setupRecyclerView() {
        rvUsers = findViewById(R.id.rvUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        // 'this' передается в адаптер, так как Activity реализует интерфейс OnUserClickListener
        adapter = new UserAdapter(this);
        rvUsers.setAdapter(adapter);
    }

    /**
     * Настраивает кнопку выхода из системы.
     */
    private void setupLogoutButton() {
        Button btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);
        btnLogoutAdmin.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            prefs.edit().clear().apply(); // Стираем все данные

            Intent i = new Intent(this, WelcomeActivity.class);
            startActivity(i);
            finish(); // Закрываем админ-панель
        });
    }

    /**
     * Загружает список пользователей с сервера.
     */
    private void loadUsers() {
        api.getUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setItems(response.body());
                } else {
                    Toast.makeText(AdminActivity.this, "Ошибка загрузки: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Toast.makeText(AdminActivity.this, "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Обрабатывает клик по пользователю в списке.
     * Этот метод вызывается из UserAdapter'а.
     * @param user Пользователь, по которому кликнули.
     */
    @Override
    public void onUserClick(User user) {
        // Создаем интент для перехода на экран деталей
        Intent intent = new Intent(this, UserDetailActivity.class);
        // Передаем ID пользователя, чтобы следующий экран знал, кого загружать
        intent.putExtra("USER_ID", user.getId());
        startActivity(intent);
    }
}
