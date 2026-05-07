package com.mariana.controller;

import com.mariana.dto.AdminLoginRequest;
import com.mariana.dto.AuthResponse;
import com.mariana.dto.RegisterRequest;
import com.mariana.model.Account;
import com.mariana.model.User;
import com.mariana.repository.AccountRepository;
import com.mariana.repository.UserRepository;
import com.mariana.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Регистрация пользователя по имени и телефону
     * Автоматически генерируется пароль
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        // Проверка что телефон не занят
        if (userRepository.findByPhone(request.getPhone()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(null, "Phone number already registered"));
        }

        // Проверка, что имя уникально
        if (userRepository.findByName(request.getName()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(null, "Name already registered"));
        }

        // Генерируем случайный пароль (пользователь его не знает, используется только токен)
        String generatedPassword = UUID.randomUUID().toString();

        // Создаем пользователя
        User user = new User();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(generatedPassword));
        user.setRoles(Collections.singletonList("ROLE_USER"));
        userRepository.save(user);

        // Автоматически создаем первый счет
        Account defaultAccount = new Account();
        defaultAccount.setName("Основной счет");
        defaultAccount.setUser(user);
        defaultAccount.setBalance(BigDecimal.ZERO);
        defaultAccount.setCurrency("RUB");
        accountRepository.save(defaultAccount);

        // Генерируем токен (используем телефон как username)
        String token = jwtUtil.generateToken(user.getPhone(), user.getRoles());

        return ResponseEntity.ok(new AuthResponse(token, user.getName(), user.getPhone()));
    }

    /**
     * Автоматический вход по телефону (если пользователь уже зарегистрирован)
     */
    @PostMapping("/auto-login")
    public ResponseEntity<AuthResponse> autoLogin(@RequestBody RegisterRequest request) {
        return userRepository.findByPhone(request.getPhone())
                .map(user -> {
                    // Обновляем имя если изменилось
                    if (!user.getName().equals(request.getName())) {
                        if (userRepository.findByName(request.getName())
                                .filter(existing -> !existing.getId().equals(user.getId()))
                                .isPresent()) {
                            return ResponseEntity.badRequest().body(new AuthResponse(null, "Name already registered"));
                        }
                        user.setName(request.getName());
                        userRepository.save(user);
                    }

                    String token = jwtUtil.generateToken(user.getPhone(), user.getRoles());
                    return ResponseEntity.ok(new AuthResponse(token, user.getName(), user.getPhone()));
                })
                .orElse(ResponseEntity.status(404)
                        .body(new AuthResponse(null, "User not found")));
    }

    /**
     * Вход для администратора (по username и password)
     */
    @PostMapping("/admin-login")
    public ResponseEntity<AuthResponse> adminLogin(@RequestBody AdminLoginRequest request) {
        return userRepository.findByPhone(request.getUsername())
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
                .filter(user -> user.getRoles().contains("ROLE_ADMIN"))
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getPhone(), user.getRoles());
                    return ResponseEntity.ok(new AuthResponse(token, user.getName(), user.getPhone()));
                })
                .orElse(ResponseEntity.status(401)
                        .body(new AuthResponse(null, "Invalid credentials or not an admin")));
    }

    /**
     * Создание администратора (вызвать один раз для инициализации)
     */
    @PostMapping("/create-admin")
    public ResponseEntity<AuthResponse> createAdmin(@RequestBody AdminLoginRequest request) {
        if (userRepository.findByPhone(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(null, "Username already exists"));
        }

        User admin = new User();
        admin.setName("Administrator");
        admin.setPhone(request.getUsername());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRoles(Collections.singletonList("ROLE_ADMIN"));
        userRepository.save(admin);

        String token = jwtUtil.generateToken(admin.getPhone(), admin.getRoles());
        return ResponseEntity.ok(new AuthResponse(token, admin.getName(), admin.getPhone()));
    }
}