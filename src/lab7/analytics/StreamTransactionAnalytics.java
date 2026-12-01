package lab7.analytics;

import lab6.ru.fa.finance.model.Category;
import lab6.ru.fa.finance.model.Transaction;
import lab6.ru.fa.finance.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class StreamTransactionAnalytics {
    private static final Predicate<Transaction> IS_EXPENSE =
            transaction -> transaction.getType() == TransactionType.EXPENSE;
    private static final Function<Transaction, BigDecimal> AMOUNT = Transaction::getAmount;
    private static final Supplier<List<Transaction>> NEW_LIST = ArrayList::new;
    private static final Comparator<Transaction> BY_AMOUNT_DESCENDING =
            Comparator.comparing(AMOUNT).reversed();

    private final List<Transaction> transactions;

    public StreamTransactionAnalytics(List<Transaction> transactions) {
        this.transactions = List.copyOf(transactions);
    }

    public List<Transaction> findExpenses(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Начало периода должно быть раньше окончания или совпадать с ним");
        }

        Predicate<Transaction> withinPeriod =
                transaction -> !transaction.getDate().isBefore(from)
                        && !transaction.getDate().isAfter(to);

        return transactions.stream()               // Источник
                .filter(IS_EXPENSE.and(withinPeriod)) // Промежуточная операция
                .toList();                          // Терминальная операция
    }

    public List<Transaction> operationsAbove(BigDecimal minimum) {
        return transactions.stream()                        // Источник
                .filter(t -> t.getAmount().compareTo(minimum) > 0) // Промежуточная операция
                .toList();                                   // Терминальная операция
    }

    public List<Transaction> sortedByAmountDescending() {
        return transactions.stream()                         // Источник
                .sorted(BY_AMOUNT_DESCENDING)                 // Промежуточная операция
                .collect(Collectors.toCollection(NEW_LIST));  // Терминальная операция
    }

    public List<String> descriptions() {
        return transactions.stream()                  // Источник
                .map(Transaction::getDescription)     // Промежуточная операция
                .toList();                            // Терминальная операция
    }

    public BigDecimal totalExpenses() {
        return transactions.stream()                   // Источник
                .filter(IS_EXPENSE)                     // Промежуточная операция
                .map(AMOUNT)                            // Промежуточная операция
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Терминальная операция
    }

    public BigDecimal totalByCategory(Category category) {
        return transactions.stream()                       // Источник
                .filter(IS_EXPENSE)                         // Промежуточная операция
                .filter(t -> t.getCategory().equals(category)) // Промежуточная операция
                .map(AMOUNT)                                // Промежуточная операция
                .reduce(BigDecimal.ZERO, BigDecimal::add);   // Терминальная операция
    }

    public Map<Category, BigDecimal> totals() {
        return transactions.stream()                  // Источник
                .filter(IS_EXPENSE)                     // Промежуточная операция
                .collect(Collectors.groupingBy(         // Терминальная операция
                        Transaction::getCategory,
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, AMOUNT, BigDecimal::add)));
    }

    public Optional<Map.Entry<Category, BigDecimal>> maxExpenseCategory() {
        Comparator<Map.Entry<Category, BigDecimal>> byTotalThenName =
                Map.Entry.<Category, BigDecimal>comparingByValue()
                        .thenComparing(entry -> entry.getKey().getName(), Comparator.reverseOrder());

        // Промежуточных операций нет.
        return totals().entrySet().stream()          // Источник — суммы по категориям
                .max(byTotalThenName);               // Терминальная операция
    }

    public List<Transaction> topFiveExpenses() {
        return transactions.stream()            // Источник
                .filter(IS_EXPENSE)              // Промежуточная операция
                .sorted(BY_AMOUNT_DESCENDING)    // Промежуточная операция
                .limit(5)                        // Промежуточная операция
                .toList();                       // Терминальная операция
    }
}
