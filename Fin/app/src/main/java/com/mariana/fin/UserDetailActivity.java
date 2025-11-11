package com.mariana.fin;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.mariana.fin.model.User;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Экран для отображения детальной информации о пользователе.
 * Загружает данные пользователя по ID, полученному из Intent.
 */
public class UserDetailActivity extends AppCompatActivity {

    private TextView tvDetailUserName, tvDetailUserPhone;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        // Настройка Toolbar с кнопкой "назад"
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Детали пользователя");

        api = RetrofitClient.getApiService(this);

        tvDetailUserName = findViewById(R.id.tvDetailUserName);
        tvDetailUserPhone = findViewById(R.id.tvDetailUserPhone);

        // Получаем ID пользователя из Intent
        long userId = getIntent().getLongExtra("USER_ID", -1);
        if (userId != -1) {
            loadUserDetails(userId);
        } else {
            // Если ID не был передан, показываем ошибку и закрываем экран
            Toast.makeText(this, "Ошибка: ID пользователя не найден", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    // Обрабатываем нажатие на кнопку "назад" в Toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Просто закрываем текущий экран
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Загружает и отображает информацию о пользователе.
     * @param userId ID пользователя для загрузки.
     */
    private void loadUserDetails(long userId) {
        api.getUser(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    tvDetailUserName.setText(user.getName());
                    tvDetailUserPhone.setText(user.getPhone());
                } else {
                    Toast.makeText(UserDetailActivity.this, "Не удалось загрузить данные: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(UserDetailActivity.this, "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}