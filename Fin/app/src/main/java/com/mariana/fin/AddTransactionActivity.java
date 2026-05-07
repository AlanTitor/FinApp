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
    RadioGroup radioGroupType;
    RadioButton radioIncome, radioExpense;
    ApiService api;

    private Long selectedAccountId = null;
    private String selectedType = "INCOME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        Log.d(TAG, "=== Activity Created ===");

        editTextAmount = findViewById(R.id.editTextAmount);
        editTextDescription = findViewById(R.id.editTextDescription);
        btnAddTransaction = findViewById(R.id.btnAddTransaction);

        radioGroupType = findViewById(R.id.radioGroupType);
        radioIncome = findViewById(R.id.radioIncome);
        radioExpense = findViewById(R.id.radioExpense);

        api = RetrofitClient.getApiService(this);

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

    private void addTransaction() {
        Log.d(TAG, "=== CREATING TRANSACTION ===");
        Log.d(TAG, "Selected type: " + selectedType);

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

        TransactionDto dto = new TransactionDto(null, null, amount, selectedType, description);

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