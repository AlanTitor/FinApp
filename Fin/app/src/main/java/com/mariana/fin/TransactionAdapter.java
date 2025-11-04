package com.mariana.fin;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mariana.fin.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    private List<Transaction> items = new ArrayList<>();

    public void setItems(List<Transaction> list) {
        this.items = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Transaction tx = items.get(position);

        // Форматируем дату
        holder.tvDate.setText(formatDate(tx.getCreatedAt()));

        // Показываем тип на русском
        String typeText = formatTransactionType(tx.getType());
        holder.tvType.setText(typeText);
        holder.tvType.setTextColor(getTransactionColor(tx.getType()));

        // Сумма с валютой
        String amountText;
        if (tx.getAccount() != null && tx.getAccount().getCurrency() != null) {
            amountText = formatAmount(tx.getType(), tx.getAmount()) + " " + tx.getAccount().getCurrency();
        } else {
            amountText = formatAmount(tx.getType(), tx.getAmount());
        }
        holder.tvAmount.setText(amountText);
        holder.tvAmount.setTextColor(getTransactionColor(tx.getType()));

        // Описание
        if (tx.getDescription() != null && !tx.getDescription().isEmpty()) {
            holder.tvDescription.setText(tx.getDescription());
            holder.tvDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }

        // Категория
        if (tx.getCategory() != null && tx.getCategory().getName() != null) {
            holder.tvCategory.setText("📁 " + tx.getCategory().getName());
            holder.tvCategory.setVisibility(View.VISIBLE);
        } else {
            holder.tvCategory.setVisibility(View.GONE);
        }

        // Счет
        if (tx.getAccount() != null && tx.getAccount().getName() != null) {
            holder.tvAccount.setText("💳 " + tx.getAccount().getName());
            holder.tvAccount.setVisibility(View.VISIBLE);
        } else {
            holder.tvAccount.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Форматирование даты в читаемый вид
    private String formatDate(String dateString) {
        if (dateString == null) return "";

        try {
            // Парсим ISO 8601 формат (например: "2025-11-02T14:14:09")
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date date = inputFormat.parse(dateString);

            // Форматируем в читаемый вид
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("ru"));
            return outputFormat.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            // Если не удалось распарсить, пробуем другой формат
            try {
                SimpleDateFormat inputFormat2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault());
                Date date = inputFormat2.parse(dateString);
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("ru"));
                return outputFormat.format(date);
            } catch (Exception e2) {
                e2.printStackTrace();
                return dateString; // Возвращаем оригинал если ничего не помогло
            }
        }
    }

    // Перевод типа транзакции на русский
    private String formatTransactionType(String type) {
        if (type == null) return "";

        switch (type.toUpperCase()) {
            case "INCOME":
                return "💰 Доход";
            case "EXPENSE":
                return "💸 Расход";
            default:
                return type;
        }
    }

    // Форматирование суммы со знаком
    private String formatAmount(String type, Object amount) {
        if (amount == null) return "0";

        String amountStr = amount.toString();
        if ("INCOME".equalsIgnoreCase(type)) {
            return "+" + amountStr;
        } else if ("EXPENSE".equalsIgnoreCase(type)) {
            return "-" + amountStr;
        }
        return amountStr;
    }

    // Цвет в зависимости от типа транзакции
    private int getTransactionColor(String type) {
        if (type == null) return Color.BLACK;

        if ("INCOME".equalsIgnoreCase(type)) {
            return Color.parseColor("#4CAF50"); // Зеленый для дохода
        } else if ("EXPENSE".equalsIgnoreCase(type)) {
            return Color.parseColor("#F44336"); // Красный для расхода
        }
        return Color.BLACK;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDate, tvType, tvAmount, tvDescription, tvCategory, tvAccount;

        public VH(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAccount = itemView.findViewById(R.id.tvAccount);
        }
    }
}