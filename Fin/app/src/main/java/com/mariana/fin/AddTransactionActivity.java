package com.mariana.fin;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.mariana.fin.model.Account;
import com.mariana.fin.model.CreateAccountRequest;
import com.mariana.fin.model.Transaction;
import com.mariana.fin.model.TransactionDto;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddTransactionActivity extends AppCompatActivity {

    private static final String TAG = "AddTransaction";

    EditText editTextAmount, editTextDescription;
    Button btnAddTransaction;
    Spinner spinnerAccount;
    RadioGroup radioGroupType; // ✅ Добавили
    RadioButton radioIncome, radioExpense; // ✅ Добавили
    ApiService api;

    private List<Account> accounts;
    private Long selectedAccountId;
    private String selectedType = "INCOME"; // ✅ По умолчанию доход

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        Log.d(TAG, "=== Activity Created ===");

        editTextAmount = findViewById(R.id.editTextAmount);
        editTextDescription = findViewById(R.id.editTextDescription);
        btnAddTransaction = findViewById(R.id.btnAddTransaction);
        spinnerAccount = findViewById(R.id.spinnerAccount);

        // ✅ Инициализируем RadioGroup
        radioGroupType = findViewById(R.id.radioGroupType);
        radioIncome = findViewById(R.id.radioIncome);
        radioExpense = findViewById(R.id.radioExpense);

        api = RetrofitClient.getApiService(this);

        loadAccounts();

        // ✅ Слушатель для выбора типа транзакции
        radioGroupType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioIncome) {
                selectedType = "INCOME";
                Log.d(TAG, "Selected type: INCOME");
            } else if (checkedId == R.id.radioExpense) {
                selectedType = "EXPENSE";
                Log.d(TAG, "Selected type: EXPENSE");
            }
        });

        btnAddTransaction.setOnClickListener(v -> addTransaction());
    }

    private void loadAccounts() {
        Log.d(TAG, "=== LOADING ACCOUNTS ===");

        api.getAccounts().enqueue(new Callback<List<Account>>() {
            @Override
            public void onResponse(Call<List<Account>> call, Response<List<Account>> response) {
                Log.d(TAG, "Response code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    accounts = response.body();

                    Log.d(TAG, "Accounts loaded: " + accounts.size());

                    for (int i = 0; i < accounts.size(); i++) {
                        Account acc = accounts.get(i);
                        Log.d(TAG, String.format("Account[%d]: id=%s, name=%s, balance=%s, currency=%s",
                                i, acc.getId(), acc.getName(), acc.getBalance(), acc.getCurrency()));
                    }

                    if (accounts.isEmpty()) {
                        Log.d(TAG, "No accounts found, showing create dialog");
                        showCreateAccountDialog();
                        return;
                    }

                    setupAccountSpinner();
                } else if (response.code() == 401 || response.code() == 403) {
                    Log.e(TAG, "Authorization error: " + response.code());
                    Toast.makeText(AddTransactionActivity.this,
                            "Ошибка авторизации. Войдите заново.",
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Log.e(TAG, "Error loading accounts: " + response.code());
                    Toast.makeText(AddTransactionActivity.this,
                            "Ошибка загрузки аккаунтов: " + response.code(),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Account>> call, Throwable t) {
                Log.e(TAG, "Network error loading accounts", t);
                Toast.makeText(AddTransactionActivity.this,
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupAccountSpinner() {
        Log.d(TAG, "=== SETTING UP SPINNER ===");
        Log.d(TAG, "Accounts count: " + accounts.size());

        List<String> accountNames = new ArrayList<>();
        for (Account acc : accounts) {
            String displayName = acc.getName();
            if (acc.getBalance() != null && acc.getCurrency() != null) {
                displayName += " (" + acc.getBalance() + " " + acc.getCurrency() + ")";
            }
            accountNames.add(displayName);
            Log.d(TAG, "Added to spinner: " + displayName);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                accountNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccount.setAdapter(adapter);

        spinnerAccount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAccountId = accounts.get(position).getId();
                Log.d(TAG, "Spinner item selected: position=" + position + ", accountId=" + selectedAccountId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedAccountId = null;
                Log.d(TAG, "Spinner: nothing selected");
            }
        });

        if (!accounts.isEmpty()) {
            selectedAccountId = accounts.get(0).getId();
            Log.d(TAG, "Default selected accountId: " + selectedAccountId);
        }
    }

    private void showCreateAccountDialog() {
        Log.d(TAG, "Showing create account dialog");
        new AlertDialog.Builder(this)
                .setTitle("Нет счетов")
                .setMessage("У вас нет ни одного счета. Создать первый счет \"Основной\"?")
                .setPositiveButton("Создать", (dialog, which) -> createDefaultAccount())
                .setNegativeButton("Отмена", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void createDefaultAccount() {
        Log.d(TAG, "=== CREATING DEFAULT ACCOUNT ===");

        CreateAccountRequest request = new CreateAccountRequest(
                "Основной счет",
                "RUB",
                BigDecimal.ZERO
        );

        api.createAccount(request).enqueue(new Callback<Account>() {
            @Override
            public void onResponse(Call<Account> call, Response<Account> response) {
                Log.d(TAG, "Create account response code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    Account createdAccount = response.body();
                    Log.d(TAG, "Account created: id=" + createdAccount.getId() +
                            ", name=" + createdAccount.getName() +
                            ", balance=" + createdAccount.getBalance() +
                            ", currency=" + createdAccount.getCurrency());

                    Toast.makeText(AddTransactionActivity.this,
                            "Счет создан с ID: " + createdAccount.getId(),
                            Toast.LENGTH_SHORT).show();

                    loadAccounts();
                } else if (response.code() == 401 || response.code() == 403) {
                    Log.e(TAG, "Authorization error creating account");
                    Toast.makeText(AddTransactionActivity.this,
                            "Ошибка авторизации",
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Log.e(TAG, "Error creating account: " + response.code());
                    Toast.makeText(AddTransactionActivity.this,
                            "Ошибка создания счета: " + response.code(),
                            Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Call<Account> call, Throwable t) {
                Log.e(TAG, "Network error creating account", t);
                Toast.makeText(AddTransactionActivity.this,
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void addTransaction() {
        Log.d(TAG, "=== CREATING TRANSACTION ===");
        Log.d(TAG, "Selected accountId: " + selectedAccountId);
        Log.d(TAG, "Selected type: " + selectedType); // ✅ Логируем выбранный тип

        if (selectedAccountId == null) {
            Log.e(TAG, "ERROR: selectedAccountId is NULL!");
            Toast.makeText(this, "Выберите счет", Toast.LENGTH_SHORT).show();
            return;
        }

        String amountStr = editTextAmount.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        Log.d(TAG, "Amount string: '" + amountStr + "'");
        Log.d(TAG, "Description: '" + description + "'");

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Введите сумму", Toast.LENGTH_SHORT).show();
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
            Log.d(TAG, "Parsed amount: " + amount);
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid amount format", e);
            Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            Log.e(TAG, "Amount is not positive: " + amount);
            Toast.makeText(this, "Сумма должна быть больше нуля", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Используем выбранный тип вместо хардкода
        TransactionDto dto = new TransactionDto(selectedAccountId, null, amount, selectedType, description);

        Log.d(TAG, "Sending DTO: accountId=" + dto.getAccountId() + ", amount=" + dto.getAmount() +
                ", type=" + dto.getType() + ", description=" + dto.getDescription());

        api.createTransaction(dto).enqueue(new Callback<Transaction>() {
            @Override
            public void onResponse(Call<Transaction> call, Response<Transaction> response) {
                Log.d(TAG, "Create transaction response code: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Transaction created successfully");
                    Toast.makeText(AddTransactionActivity.this,
                            "Транзакция успешно добавлена",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else if (response.code() == 400) {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                        Log.e(TAG, "Error 400: " + errorBody);
                        Toast.makeText(AddTransactionActivity.this,
                                "Ошибка 400: " + errorBody,
                                Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body", e);
                        Toast.makeText(AddTransactionActivity.this,
                                "Ошибка 400",
                                Toast.LENGTH_LONG).show();
                    }
                } else if (response.code() == 403) {
                    Log.e(TAG, "Error 403: Forbidden");
                    Toast.makeText(AddTransactionActivity.this,
                            "Ошибка: Нет доступа к этому счету",
                            Toast.LENGTH_LONG).show();
                } else {
                    Log.e(TAG, "Server error: " + response.code());
                    Toast.makeText(AddTransactionActivity.this,
                            "Ошибка сервера: " + response.code(),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Transaction> call, Throwable t) {
                Log.e(TAG, "Network error creating transaction", t);
                Toast.makeText(AddTransactionActivity.this,
                        "Ошибка сети: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}