package lab5.ru.fa.finance.app;

import lab5.ru.fa.finance.model.Category;
import lab5.ru.fa.finance.model.ExpenseTransaction;
import lab5.ru.fa.finance.model.IncomeTransaction;
import lab5.ru.fa.finance.model.Transaction;
import lab5.ru.fa.finance.model.TransferTransaction;
import lab5.ru.fa.finance.repository.InMemoryRepository;
import lab5.ru.fa.finance.service.TransactionManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

public class FinanceApp {
    public static void main(String[] args) {
        Category food = new Category("Еда");
        Category salary = new Category("Зарплата");

        Transaction t1 = new IncomeTransaction(UUID.randomUUID(),
                LocalDate.of(2026, 10, 1), new BigDecimal("50000"), salary);
        Transaction t2 = new ExpenseTransaction(UUID.randomUUID(),
                LocalDate.of(2026, 10, 2), new BigDecimal("1200"), food);
        Transaction t3 = new TransferTransaction(UUID.randomUUID(),
                LocalDate.of(2026, 10, 2), new BigDecimal("500"), food, true);

        TransactionManager manager = new TransactionManager();
        manager.add(t1);
        manager.add(t2);
        manager.add(t3);

        System.out.println("Поиск по UUID: " + manager.findById(t1.getId()));
        System.out.println("Уникальные категории: " + manager.getUniqueCategories());
        System.out.println("Суммы по датам: " + manager.sumByDate());
        System.out.println("По дате: " + manager.sortedByDate());
        System.out.println("По сумме: " + manager.sortedByAmount());
        System.out.println("По категории и дате: " + manager.sortedByCategoryThenDate());
        System.out.println("Удаление t3: " + manager.delete(t3.getId()));
        System.out.println("Type erasure: " +
                (new ArrayList<String>().getClass() == new ArrayList<Integer>().getClass()));

        InMemoryRepository<Transaction, UUID> repository = new InMemoryRepository<>();
        repository.save(t1);
        System.out.println("Repository findById: " + repository.findById(t1.getId()));
        System.out.println("Repository missing ID: " +
                repository.findById(UUID.randomUUID()).equals(java.util.Optional.empty()));

        List<Integer> source = List.of(1, 2, 3);
        List<Number> destination = new ArrayList<>();
        TransactionManager.copyAll(source, destination);
        System.out.println("PECS copy: " + destination);

        benchmarkLists();
        benchmarkIdLookup(100_000, 10_000);
    }

    private static void benchmarkLists() {
        int size = 20_000;
        List<Integer> array = new ArrayList<>();
        List<Integer> linked = new LinkedList<>();
        for (int i = 0; i < size; i++) {
            array.add(i);
            linked.add(i);
        }

        measure("ArrayList sequential traversal", () -> {
            long sum = 0;
            for (Integer value : array) sum += value;
            return sum;
        });
        measure("LinkedList sequential traversal", () -> {
            long sum = 0;
            for (Integer value : linked) sum += value;
            return sum;
        });
        measure("ArrayList random get(i)", () -> {
            long sum = 0;
            for (int i = 0; i < size; i += 10) sum += array.get((i * 7919) % size);
            return sum;
        });
        measure("LinkedList random get(i)", () -> {
            long sum = 0;
            for (int i = 0; i < size; i += 10) sum += linked.get((i * 7919) % size);
            return sum;
        });
        measure("ArrayList append", () -> {
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < size; i++) list.add(i);
            return (long) list.size();
        });
        measure("LinkedList append", () -> {
            List<Integer> list = new LinkedList<>();
            for (int i = 0; i < size; i++) list.add(i);
            return (long) list.size();
        });
        measure("ArrayList ListIterator insertion", () -> insertWithIterator(new ArrayList<>(), size));
        measure("LinkedList ListIterator insertion", () -> insertWithIterator(new LinkedList<>(), size));
    }

    private static long insertWithIterator(List<Integer> list, int size) {
        var iterator = list.listIterator();
        for (int i = 0; i < size; i++) iterator.add(i);
        return list.size();
    }

    private static void measure(String label, java.util.function.Supplier<Long> task) {
        long start = System.nanoTime();
        long result = task.get();
        long elapsed = System.nanoTime() - start;
        System.out.println(label + ": " + elapsed / 1_000_000.0 + " ms (result=" + result + ")");
    }

    private static void benchmarkIdLookup(int count, int searches) {
        List<Transaction> list = new ArrayList<>(count);
        java.util.Map<UUID, Transaction> map = new java.util.HashMap<>();
        Category category = new Category("Тест");
        for (int i = 0; i < count; i++) {
            Transaction transaction = new IncomeTransaction(UUID.randomUUID(),
                    LocalDate.of(2026, 1, 1), BigDecimal.ONE, category);
            list.add(transaction);
            map.put(transaction.getId(), transaction);
        }
        UUID target = list.get(count - 1).getId();
        long startList = System.nanoTime();
        for (int i = 0; i < searches; i++) {
            for (Transaction transaction : list) {
                if (transaction.getId().equals(target)) break;
            }
        }
        long listTime = System.nanoTime() - startList;

        long startMap = System.nanoTime();
        for (int i = 0; i < searches; i++) map.get(target);
        long mapTime = System.nanoTime() - startMap;
        System.out.println("100000 транзакций, " + searches + " поисков: List=" +
                listTime / 1_000_000.0 + " ms; Map=" + mapTime / 1_000_000.0 + " ms");
    }
}
