package com.mariana.fin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mariana.fin.model.Transaction;
import com.mariana.fin.model.TransactionDto;
import com.mariana.fin.network.ApiService;
import com.mariana.fin.network.RetrofitClient;

import java.math.BigDecimal;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddTransactionActivity extends AppCompatActivity {

    EditText editTextAmount, editTextDescription;
    Button btnAddTransaction;
    ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        // ИД в XML должны совпадать
        editTextAmount = findViewById(R.id.editTextAmount);
        editTextDescription = findViewById(R.id.editTextDescription);
        btnAddTransaction = findViewById(R.id.btnAddTransaction);

        api = RetrofitClient.getApiService(this);

        btnAddTransaction.setOnClickListener(v -> addTransaction());
    }

    private void addTransaction() {
        String amountStr = editTextAmount.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Введите сумму", Toast.LENGTH_SHORT).show();
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
            return;
        }

        TransactionDto dto = new TransactionDto(1L, 1L, amount, "INCOME", description);

        api.createTransaction(dto).enqueue(new Callback<Transaction>() {
            @Override
            public void onResponse(Call<Transaction> call, Response<Transaction> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AddTransactionActivity.this, "Транзакция добавлена", Toast.LENGTH_SHORT).show();
                    finish(); // вернуться в MainActivity
                } else if (response.code() == 403) {
                    Toast.makeText(AddTransactionActivity.this, "Ошибка: Нет доступа (403)", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(AddTransactionActivity.this, "Ошибка: " + response.code() + " " + response.message(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Transaction> call, Throwable t) {
                Toast.makeText(AddTransactionActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
