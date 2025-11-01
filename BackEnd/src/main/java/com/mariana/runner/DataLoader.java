package com.mariana.runner;

import com.mariana.model.Account;
import com.mariana.model.Category;
import com.mariana.model.User;
import com.mariana.repository.AccountRepository;
import com.mariana.repository.CategoryRepository;
import com.mariana.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder, AccountRepository accountRepository, CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User("admin", "admin@example.com", passwordEncoder.encode("adminpass"), List.of("ROLE_ADMIN,ROLE_USER"));
            userRepository.save(admin);

            Account acc = new Account(admin, "Main account", "USD");
            acc.setBalance(new java.math.BigDecimal("1000.00"));
            accountRepository.save(acc);

            Category cat1 = new Category(admin, "Salary", "INCOME");
            Category cat2 = new Category(admin, "Food", "EXPENSE");
            categoryRepository.save(cat1);
            categoryRepository.save(cat2);
        }
    }
}
