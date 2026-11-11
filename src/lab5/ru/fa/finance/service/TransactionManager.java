package lab5.ru.fa.finance.service;

import lab5.ru.fa.finance.model.Category;
import lab5.ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

public class TransactionManager {
    private final List<Transaction> transactions = new ArrayList<>();
    private final Set<Category> categories = new HashSet<>();
    private final Map<UUID, Transaction> byId = new java.util.HashMap<>();
    private final TreeMap<LocalDate, List<Transaction>> byDate = new TreeMap<>();

    public void add(Transaction transaction) {
        if (transaction == null) throw new IllegalArgumentException("Транзакция не может быть null");
        transactions.add(transaction);
        categories.add(transaction.getCategory());
        byId.put(transaction.getId(), transaction);
        byDate.computeIfAbsent(transaction.getDate(), date -> new ArrayList<>()).add(transaction);
    }

    public Transaction findById(UUID id) { return byId.get(id); }
    public Set<Category> getUniqueCategories() { return new HashSet<>(categories); }
    public List<Transaction> getAll() { return new ArrayList<>(transactions); }

    public Map<LocalDate, BigDecimal> sumByDate() {
        Map<LocalDate, BigDecimal> result = new TreeMap<>();
        for (Transaction transaction : transactions) {
            BigDecimal current = result.getOrDefault(transaction.getDate(), BigDecimal.ZERO);
            result.put(transaction.getDate(), current.add(transaction.getAmount()));
        }
        return result;
    }

    public boolean delete(UUID id) {
        Transaction removed = byId.remove(id);
        if (removed == null) return false;
        transactions.remove(removed);
        List<Transaction> onDate = byDate.get(removed.getDate());
        if (onDate != null) {
            onDate.remove(removed);
            if (onDate.isEmpty()) byDate.remove(removed.getDate());
        }
        rebuildCategories();
        return true;
    }

    public List<Transaction> sortedByDate() {
        List<Transaction> result = getAll();
        result.sort(Comparator.comparing(Transaction::getDate));
        return result;
    }

    public List<Transaction> sortedByAmount() {
        List<Transaction> result = getAll();
        result.sort(Comparator.comparing(Transaction::getAmount));
        return result;
    }

    public List<Transaction> sortedByCategoryThenDate() {
        List<Transaction> result = getAll();
        result.sort(Comparator.comparing((Transaction t) -> t.getCategory().getName())
                .thenComparing(Transaction::getDate));
        return result;
    }

    public TreeMap<LocalDate, List<Transaction>> getByDate() {
        TreeMap<LocalDate, List<Transaction>> copy = new TreeMap<>();
        for (Map.Entry<LocalDate, List<Transaction>> entry : byDate.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }

    private void rebuildCategories() {
        categories.clear();
        for (Transaction transaction : transactions) categories.add(transaction.getCategory());
    }

    public static <T> void copyAll(List<? extends T> source, List<? super T> destination) {
        destination.addAll(source);
    }
}
