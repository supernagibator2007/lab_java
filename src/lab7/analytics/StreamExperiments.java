package lab7.analytics;

import lab6.ru.fa.finance.model.Transaction;
import lab6.ru.fa.finance.model.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public final class StreamExperiments {
    private StreamExperiments() {
    }

    public static void run(List<Transaction> transactions) {
        demonstrateLaziness(transactions);
        compareSummationMethods(transactions);
        compareExecutionModes(transactions);
    }

    private static void demonstrateLaziness(List<Transaction> transactions) {
        System.out.println("\nЛенивость Stream");
        Stream<Transaction> expenses = transactions.stream()  // Источник
                .filter(transaction -> {                       // Промежуточная операция
                    System.out.println("filter: " + transaction.getId());
                    return transaction.getType() == TransactionType.EXPENSE;
                });
        System.out.println("Поток создан. До вызова count() сообщений filter нет.");
        long count = expenses.count();                        // Терминальная операция
        System.out.println("После count(): найдено расходов " + count);
    }

    private static void compareSummationMethods(List<Transaction> transactions) {
        System.out.println("\nИзменяемое состояние в Stream");

        BigDecimal[] total = {BigDecimal.ZERO};
        // Промежуточных операций нет.
        transactions.stream()                                 // Источник
                .forEach(t -> total[0] = total[0].add(t.getAmount())); // Терминальная операция

        BigDecimal reduced = sumAmounts(transactions.stream()); // Источник для map и reduce
        System.out.println("Сумма всех операций через массив и forEach: " + total[0]);
        System.out.println("Сумма всех операций через reduce: " + reduced);
    }

    private static void compareExecutionModes(List<Transaction> transactions) {
        System.out.println("\nПоследовательная и параллельная обработка");
        Consumer<Transaction> printOperation = transaction -> System.out.printf(
                "%s | %s | %s%n", transaction.getId(), transaction.getDescription(),
                Thread.currentThread().getName());

        System.out.println("Порядок вызовов stream().forEach():");
        // Промежуточных операций нет.
        transactions.stream()                                 // Источник
                .forEach(printOperation);                     // Терминальная операция

        System.out.println("Порядок вызовов parallelStream().forEach():");
        // Промежуточных операций нет.
        transactions.parallelStream()                         // Источник
                .forEach(printOperation);                     // Терминальная операция

        BigDecimal sequential = sumAmounts(transactions.stream());       // Источник для map и reduce
        BigDecimal parallel = sumAmounts(transactions.parallelStream()); // Источник для map и reduce
        System.out.println("Сумма stream(): " + sequential);
        System.out.println("Сумма parallelStream(): " + parallel);
        System.out.println("Суммы совпадают: " + (sequential.compareTo(parallel) == 0));
    }

    private static BigDecimal sumAmounts(Stream<Transaction> source) {
        return source                                           // Источник передан вызывающим методом
                .map(Transaction::getAmount)                    // Промежуточная операция
                .reduce(BigDecimal.ZERO, BigDecimal::add);      // Терминальная операция
    }
}
