package lab7.analytics;

import lab6.ru.fa.finance.model.Category;
import lab6.ru.fa.finance.model.Transaction;
import lab6.ru.fa.finance.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Первоначальные реализации трёх методов через циклы. */
public class LoopTransactionAnalytics {
    private final List<Transaction> transactions;

    public LoopTransactionAnalytics(List<Transaction> transactions) {
        this.transactions = List.copyOf(transactions);
    }

    public List<Transaction> findExpenses(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Начало периода должно быть раньше окончания или совпадать с ним");
        }

        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : transactions) {
            LocalDate date = transaction.getDate();
            if (transaction.getType() == TransactionType.EXPENSE
                    && !date.isBefore(from) && !date.isAfter(to)) {
                result.add(transaction);
            }
        }
        return result;
    }

    public BigDecimal totalByCategory(Category category) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE
                    && transaction.getCategory().equals(category)) {
                total = total.add(transaction.getAmount());
            }
        }
        return total;
    }

    public Map<Category, BigDecimal> totals() {
        Map<Category, BigDecimal> result = new LinkedHashMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                Category category = transaction.getCategory();
                BigDecimal total = result.getOrDefault(category, BigDecimal.ZERO);
                result.put(category, total.add(transaction.getAmount()));
            }
        }
        return result;
    }
}
