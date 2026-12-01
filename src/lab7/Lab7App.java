package lab7;

import lab7.analytics.LoopTransactionAnalytics;
import lab7.analytics.StreamExperiments;
import lab7.analytics.StreamTransactionAnalytics;
import lab6.ru.fa.finance.model.Category;
import lab6.ru.fa.finance.model.Transaction;
import lab6.ru.fa.finance.repository.CsvTransactionFileRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class Lab7App {
    public static void main(String[] args) {

        try {
            Path csv = Path.of("data", "transactions.csv");
            LocalDate from = LocalDate.MIN;
            LocalDate to = LocalDate.MAX;
            BigDecimal minimum = new BigDecimal("1200.00");
            List<Transaction> transactions = new CsvTransactionFileRepository().load(csv);
            printReport(transactions, from, to, minimum);
            StreamExperiments.run(transactions);
        } catch (IOException e) {
            System.err.println("Не удалось прочитать файл: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printReport(List<Transaction> transactions, LocalDate from, LocalDate to,
                                    BigDecimal minimum) {
        LoopTransactionAnalytics loops = new LoopTransactionAnalytics(transactions);
        StreamTransactionAnalytics streams = new StreamTransactionAnalytics(transactions);
        List<Transaction> expenses = streams.findExpenses(from, to);
        Map<Category, BigDecimal> totals = streams.totals();
        Category exampleCategory = new Category("Еда");
        BigDecimal categoryTotal = streams.totalByCategory(exampleCategory);

        System.out.println("Загружено операций: " + transactions.size());
        String period = from.equals(LocalDate.MIN) && to.equals(LocalDate.MAX)
                ? "за весь период"
                : "с " + from + " по " + to + " включительно";
        printTransactions("1. Расходы " + period, expenses);
        printTransactions("2. Операции строго больше " + minimum, streams.operationsAbove(minimum));
        printTransactions("3. Операции по убыванию суммы", streams.sortedByAmountDescending());

        System.out.println("\n4. Описания операций");
        for (String description : streams.descriptions()) {
            System.out.println(description);
        }

        System.out.println("\n5. Сумма расходов за все даты: " + streams.totalExpenses());
        System.out.println("\n6. Суммы расходов по категориям за все даты");
        totals.forEach((category, amount) -> System.out.println(category + ": " + amount));
        System.out.println("Сумма по категории «" + exampleCategory + "»: " + categoryTotal);

        System.out.println("\n7. Категория с максимальными расходами");
        var maximum = streams.maxExpenseCategory();
        if (maximum.isPresent()) {
            var entry = maximum.get();
            System.out.println(entry.getKey() + ": " + entry.getValue());
        } else {
            System.out.println("Расходов нет.");
        }

        printTransactions("8. Пять крупнейших расходов", streams.topFiveExpenses());

        System.out.println("\nСравнение реализаций через циклы и Stream API");
        System.out.println("findExpenses: " + expenses.equals(loops.findExpenses(from, to)));
        System.out.println("totalByCategory: "
                + (categoryTotal.compareTo(loops.totalByCategory(exampleCategory)) == 0));
        System.out.println("totals: " + totals.equals(loops.totals()));
    }

    private static void printTransactions(String title, List<Transaction> transactions) {
        System.out.println("\n" + title);
        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
    }
}
