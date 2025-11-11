package com.mariana.controller;

import com.mariana.dto.TransactionDto;
import com.mariana.model.Account;
import com.mariana.model.Category;
import com.mariana.model.Transaction;
import com.mariana.model.User;
import com.mariana.repository.AccountRepository;
import com.mariana.repository.CategoryRepository;
import com.mariana.repository.TransactionRepository;
import com.mariana.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<List<Transaction>> list(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByPhone(userDetails.getUsername()).get(); // ✅ findByPhone
        return ResponseEntity.ok(transactionRepository.findByUser(user));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@AuthenticationPrincipal UserDetails userDetails, @RequestBody TransactionDto dto) {
        System.out.println("=== CREATE TRANSACTION REQUEST ===");
        System.out.println("User phone: " + userDetails.getUsername());
        System.out.println("Account ID: " + dto.getAccountId());
        System.out.println("Amount: " + dto.getAmount());
        System.out.println("Type: " + dto.getType());
        System.out.println("Description: " + dto.getDescription());

        if (dto.getAccountId() == null) {
            System.out.println("ERROR: Account ID is NULL!");
            return ResponseEntity.badRequest().body("Account ID is required");
        }

        User user = userRepository.findByPhone(userDetails.getUsername()).get(); // ✅ findByPhone
        Account account = accountRepository.findById(dto.getAccountId()).orElse(null);

        if (account == null) {
            System.out.println("ERROR: Account not found with ID: " + dto.getAccountId());
            return ResponseEntity.badRequest().body("Account not found");
        }

        System.out.println("Account found: " + account.getName());

        if (!account.getUser().getId().equals(user.getId())) {
            System.out.println("ERROR: Account belongs to different user");
            return ResponseEntity.status(403).body("Not your account");
        }

        Category category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }

        BigDecimal amount = dto.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("ERROR: Invalid amount");
            return ResponseEntity.badRequest().body("Amount must be positive");
        }

        if ("EXPENSE".equalsIgnoreCase(dto.getType())) {
            if (account.getBalance().compareTo(amount) < 0) {
                System.out.println("ERROR: Insufficient balance");
                return ResponseEntity.badRequest().body("Insufficient balance");
            }
            account.setBalance(account.getBalance().subtract(amount));
        } else if ("INCOME".equalsIgnoreCase(dto.getType())) {
            account.setBalance(account.getBalance().add(amount));
        } else {
            System.out.println("ERROR: Unknown transaction type: " + dto.getType());
            return ResponseEntity.badRequest().body("Unknown transaction type");
        }

        accountRepository.save(account);

        Transaction tx = new Transaction(account, user, category, amount, dto.getType().toUpperCase(), dto.getDescription());
        transactionRepository.save(tx);

        System.out.println("Transaction created successfully with ID: " + tx.getId());
        System.out.println("===================================");

        return ResponseEntity.ok(tx);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return transactionRepository.findById(id).map(tx -> {
            if (!tx.getUser().getPhone().equals(userDetails.getUsername())) { // ✅ getPhone
                return ResponseEntity.status(403).build();
            }
            Account account = tx.getAccount();
            if ("EXPENSE".equalsIgnoreCase(tx.getType())) {
                account.setBalance(account.getBalance().add(tx.getAmount()));
            } else if ("INCOME".equalsIgnoreCase(tx.getType())) {
                account.setBalance(account.getBalance().subtract(tx.getAmount()));
            }
            accountRepository.save(account);
            transactionRepository.delete(tx);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}