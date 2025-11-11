package com.mariana.fin;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mariana.fin.model.Transaction;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Адаптер для отображения списка транзакций в RecyclerView.
 * Отвечает за создание и заполнение View для каждого элемента списка.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> items = new ArrayList<>();

    /**
     * Обновляет данные в адаптере и перерисовывает список.
     * @param newItems Новый список транзакций.
     */
    public void setItems(List<Transaction> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Создаем View для элемента списка из XML-разметки.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        // Получаем транзакцию по ее позиции в списке.
        Transaction transaction = items.get(position);
        // Передаем транзакцию в ViewHolder, чтобы он заполнил View.
        holder.bind(transaction);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * ViewHolder для элемента транзакции.
     * Хранит ссылки на UI-компоненты и инкапсулирует логику их заполнения.
     */
    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        // Элементы разметки
        private final TextView tvDate, tvType, tvAmount, tvDescription, tvCategory, tvAccount;

        // Форматтер для даты, который мы будем переиспользовать
        private final SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("ru"));

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            // Находим все View один раз при создании ViewHolder'а
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAccount = itemView.findViewById(R.id.tvAccount);
        }

        /**
         * Заполняет View-компоненты данными из объекта транзакции.
         * @param tx Объект транзакции.
         */
        void bind(Transaction tx) {
            // ---- Дата ----
            tvDate.setText(formatDate(tx.getCreatedAt()));

            // ---- Тип и Сумма ----
            boolean isIncome = "INCOME".equalsIgnoreCase(tx.getType());
            int transactionColor = isIncome ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336");
            String typeText = isIncome ? "💰 Доход" : "💸 Расход";
            String amountPrefix = isIncome ? "+" : "-";

            tvType.setText(typeText);
            tvType.setTextColor(transactionColor);

            String currency = (tx.getAccount() != null && tx.getAccount().getCurrency() != null) ? tx.getAccount().getCurrency() : "";
            String amountText = amountPrefix + tx.getAmount().toString() + " " + currency;
            tvAmount.setText(amountText.trim());
            tvAmount.setTextColor(transactionColor);


            // ---- Необязательные поля ----
            // Описание
            bindOptionalText(tvDescription, tx.getDescription(), "");

            // Категория
            if (tx.getCategory() != null) {
                bindOptionalText(tvCategory, tx.getCategory().getName(), "📁 ");
            } else {
                tvCategory.setVisibility(View.GONE);
            }

            // Счет
            if (tx.getAccount() != null) {
                bindOptionalText(tvAccount, tx.getAccount().getName(), "💳 ");
            } else {
                tvAccount.setVisibility(View.GONE);
            }
        }

        /**
         * Устанавливает текст с префиксом, если он есть, или скрывает поле.
         * Удобно для полей, которые могут быть не заполнены.
         */
        private void bindOptionalText(TextView textView, String text, String prefix) {
            if (text != null && !text.isEmpty()) {
                textView.setText(prefix + text);
                textView.setVisibility(View.VISIBLE);
            } else {
                textView.setVisibility(View.GONE);
            }
        }


        /**
         * Парсит дату из строки формата ISO 8601 (например, "2025-11-02T14:14:09").
         * @param dateString Исходная строка с датой.
         * @return Отформатированная дата или исходная строка в случае ошибки.
         */
        private String formatDate(String dateString) {
            if (dateString == null || dateString.isEmpty()) {
                return "";
            }

            // Пробуем парсить сначала стандартный формат, потом с миллисекундами
            SimpleDateFormat[] inputFormats = {
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()),
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
            };

            for (SimpleDateFormat format : inputFormats) {
                try {
                    Date date = format.parse(dateString);
                    if (date != null) {
                        return outputFormat.format(date);
                    }
                } catch (ParseException e) {
                    // Игнорируем и пробуем следующий формат
                }
            }

            // Если ни один формат не подошел, возвращаем как есть
            return dateString;
        }
    }
}