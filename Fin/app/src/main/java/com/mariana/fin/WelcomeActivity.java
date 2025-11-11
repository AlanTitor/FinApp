package com.mariana.fin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.mariana.fin.model.AdminLoginRequest;
import com.mariana.fin.model.AuthResponse;
import com.mariana.fin.model.RegisterRequest;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Стартовый экран.
 * Отвечает за вход и регистрацию пользователей, а также за первичную аутентификацию
 * и перенаправление на соответствующий экран (админ или основной).
 */
public class WelcomeActivity extends AppCompatActivity {

    private static final String TAG = "WelcomeActivity";

    // UI элементы
    private EditText editTextName, editTextPhone;
    private Button btnContinue;
    private TextInputLayout textInputLayoutPhone;

    // Утилиты
    private SharedPreferences prefs;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Инициализация SharedPreferences и API
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        api = RetrofitClient.getApiService(this);

        // При первом запуске создаем учетку админа, если ее нет.
        // Запрос безопасен для повторных вызовов.
        createAdminIfNeeded();

        // Проверяем, был ли пользователь уже авторизован
        String savedToken = prefs.getString("jwt_token", null);
        if (savedToken != null) {
            // Если токен есть, сразу переходим на нужный экран
            navigateToNextScreen();
            return;
        }

        // Если токена нет, показываем экран входа/регистрации
        setContentView(R.layout.activity_welcome);
        setupUI();
    }

    /**
     * Настраивает UI-компоненты и их слушатели.
     */
    private void setupUI() {
        editTextName = findViewById(R.id.editTextName);
        editTextPhone = findViewById(R.id.editTextPhone);
        textInputLayoutPhone = findViewById(R.id.textInputLayoutPhone);
        btnContinue = findViewById(R.id.btnContinue);

        // Меняем поле для телефона на поле для пароля, если пользователь вводит "admin"
        editTextName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean isAdmin = s.toString().trim().equalsIgnoreCase("admin");
                textInputLayoutPhone.setHint(isAdmin ? "Пароль" : "Номер телефона");
                editTextPhone.setInputType(isAdmin
                        ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                        : InputType.TYPE_CLASS_PHONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnContinue.setOnClickListener(v -> handleContinue());
    }


    /**
     * Обрабатывает нажатие на кнопку "Продолжить".
     * В зависимости от введенных данных, запускает процесс входа админа или обычного пользователя.
     */
    private void handleContinue() {
        String name = editTextName.getText().toString().trim();
        String phoneOrPassword = editTextPhone.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите ваше имя", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phoneOrPassword.isEmpty()) {
            String message = name.equalsIgnoreCase("admin") ? "Введите пароль" : "Введите номер телефона";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            return;
        }

        // Определяем, админ это или обычный пользователь
        if (name.equalsIgnoreCase("admin")) {
            loginAdmin(name, phoneOrPassword);
        } else {
            // Простая валидация номера телефона
            if (phoneOrPassword.length() < 10) {
                Toast.makeText(this, "Введите корректный номер телефона", Toast.LENGTH_SHORT).show();
                return;
            }
            registerOrLoginUser(name, phoneOrPassword);
        }
    }

    /**
     * Отправляет запрос на вход для администратора.
     */
    private void loginAdmin(String username, String password) {
        api.login(new AdminLoginRequest(username, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    handleAuthSuccess(response.body(), true);
                } else {
                    Toast.makeText(WelcomeActivity.this, "Ошибка входа: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(WelcomeActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Пытается войти или зарегистрировать обычного пользователя.
     * Сначала проубем войти, если не выходит - регистрируем.
     */
    private void registerOrLoginUser(String name, String phone) {
        RegisterRequest request = new RegisterRequest(name, phone);
        api.autoLogin(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getToken() != null) {
                    // Пользователь уже есть, успешно вошли
                    handleAuthSuccess(response.body(), false);
                } else {
                    // Такого пользователя нет, пробуем создать нового
                    registerUser(request);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                // Если что-то с сетью, тоже пробуем регистрацию на всякий случай
                registerUser(request);
            }
        });
    }

    /**
     * Отправляет запрос на создание администратора при первом запуске.
     * Если админ уже есть, сервер вернет ошибку, которую мы игнорируем.
     */
    private void createAdminIfNeeded() {
        api.createAdmin(new AdminLoginRequest("admin", "admin123")).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Учетная запись администратора успешно создана.");
                } else if (response.code() == 400) {
                    Log.d(TAG, "Учетная запись администратора уже существует.");
                } else {
                    Log.e(TAG, "Не удалось создать администратора: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Log.e(TAG, "Сетевая ошибка при создании администратора.", t);
            }
        });
    }

    /**
     * Регистрирует нового пользователя в системе.
     */
    private void registerUser(RegisterRequest request) {
        api.register(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    handleAuthSuccess(response.body(), false);
                } else {
                    Toast.makeText(WelcomeActivity.this, "Ошибка регистрации: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Toast.makeText(WelcomeActivity.this, "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Обрабатывает успешную аутентификацию.
     * Сохраняет данные пользователя и токен, затем переходит на следующий экран.
     *
     * @param response Ответ от сервера с данными пользователя.
     * @param isAdminLogin Флаг, указывающий, что вход был выполнен администратором.
     */
    private void handleAuthSuccess(AuthResponse response, boolean isAdminLogin) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("jwt_token", response.getToken());
        editor.putString("user_name", response.getName());
        editor.putString("user_phone", response.getPhone());

        // Принудительно ставим роль админа, если был соответствующий вход
        if (isAdminLogin) {
            editor.putString("user_roles", "ADMIN");
        } else if (response.getRoles() != null) {
            // Для обычных пользователей сохраняем роли, что пришли с сервера
            editor.putString("user_roles", String.join(",", response.getRoles()));
        }

        editor.apply();

        Toast.makeText(this, "Добро пожаловать, " + response.getName() + "!", Toast.LENGTH_SHORT).show();

        navigateToNextScreen();
    }

    /**
     * Выполняет навигацию на следующий экран в зависимости от роли пользователя.
     */
    private void navigateToNextScreen() {
        String userRoles = prefs.getString("user_roles", "");
        // Проверяем, есть ли у пользователя права администратора
        if (userRoles.contains("ADMIN")) {
            startActivity(new Intent(this, AdminActivity.class));
        } else {
            startActivity(new Intent(this, MainActivity.class));
        }
        finish(); // Закрываем текущий экран, чтобы пользователь не мог на него вернуться
    }
}
