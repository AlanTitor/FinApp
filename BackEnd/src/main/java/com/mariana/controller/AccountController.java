package com.mariana.controller;

import com.mariana.dto.AccountDto;
import com.mariana.model.Account;
import com.mariana.model.User;
import com.mariana.repository.AccountRepository;
import com.mariana.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Account>> getAccounts(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        return ResponseEntity.ok(accountRepository.findByUser(user));
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@AuthenticationPrincipal UserDetails userDetails, @RequestBody AccountDto dto) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();

        Account account = new Account();
        account.setUser(user);
        account.setName(dto.getName());
        account.setCurrency(dto.getCurrency());
        account.setBalance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO);

        Account saved = accountRepository.save(account);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAccount(@PathVariable Long id, @RequestBody AccountDto dto, @AuthenticationPrincipal UserDetails userDetails) {
        return accountRepository.findById(id).map(acc -> {
            if (!acc.getUser().getUsername().equals(userDetails.getUsername())) {
                return ResponseEntity.status(403).build();
            }
            acc.setName(dto.getName());
            acc.setCurrency(dto.getCurrency());
            acc.setBalance(dto.getBalance());
            accountRepository.save(acc);
            return ResponseEntity.ok(acc);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return accountRepository.findById(id).map(acc -> {
            if (!acc.getUser().getUsername().equals(userDetails.getUsername())) {
                return ResponseEntity.status(403).build();
            }
            accountRepository.delete(acc);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}