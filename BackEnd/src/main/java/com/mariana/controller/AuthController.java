package com.mariana.controller;

import com.mariana.dto.AuthRequest;
import com.mariana.dto.AuthResponse;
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

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        // Проверка что пользователь не существует
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(null, "Username already exists"));
        }

        // Создаем пользователя
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Collections.singletonList("ROLE_USER"));
        userRepository.save(user);

        // Автоматически создаем первый аккаунт
        Account defaultAccount = new Account();
        defaultAccount.setName("Основной счет");
        defaultAccount.setUser(user);
        defaultAccount.setBalance(BigDecimal.ZERO);
        defaultAccount.setCurrency("RUB");
        accountRepository.save(defaultAccount);

        // Генерируем токен
        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());
        return ResponseEntity.ok(new AuthResponse(token, null));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return userRepository.findByUsername(request.getUsername())
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getUsername(), user.getRoles());
                    return ResponseEntity.ok(new AuthResponse(token, null));
                })
                .orElse(ResponseEntity.status(401)
                        .body(new AuthResponse(null, "Invalid username or password")));
    }

    @PostMapping("/create-admin")
    public ResponseEntity<AuthResponse> createAdmin(@RequestBody AuthRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse(null, "Username already exists"));
        }

        User admin = new User();
        admin.setUsername(request.getUsername());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRoles(Collections.singletonList("ROLE_ADMIN"));
        userRepository.save(admin);

        String token = jwtUtil.generateToken(admin.getUsername(), admin.getRoles());
        return ResponseEntity.ok(new AuthResponse(token, null));
    }
}