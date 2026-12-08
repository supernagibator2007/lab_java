package lab8.lab8;

import lab6.ru.fa.finance.model.Category;
import lab6.ru.fa.finance.model.ExpenseTransaction;
import lab6.ru.fa.finance.model.IncomeTransaction;
import lab6.ru.fa.finance.model.Transaction;
import lab6.ru.fa.finance.repository.CsvTransactionFileRepository;
import lab7.analytics.StreamTransactionAnalytics;
import lab8.export.AnnotationReportExporter;
import lab8.model.CategoryReportRow;
import lab8.model.TransactionReportRow;
import lab8.reflection.ReflectionExperiment;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class Lab8App {
    public static void main(String[] args) throws IOException {
        List<Transaction> transactions = args.length > 0
                ? new CsvTransactionFileRepository().load(Path.of(args[0]))
                : exampleTransactions();
        List<TransactionReportRow> transactionRows = transactions.stream()
                .map(TransactionReportRow::new).toList();
        List<CategoryReportRow> categoryRows = new StreamTransactionAnalytics(transactions)
                .totals().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey(java.util.Comparator.comparing(Category::getName)))
                .map(e -> new CategoryReportRow(e.getKey().getName(), e.getValue())).toList();

        if (!transactionRows.isEmpty()) ReflectionExperiment.run(transactionRows.get(0));
        if (!categoryRows.isEmpty()) ReflectionExperiment.run(categoryRows.get(0));

        AnnotationReportExporter exporter = new AnnotationReportExporter();
        System.out.println("\nОтчет по транзакциям:");
        System.out.println(exporter.export(transactionRows));
        System.out.println("\nОтчет по категориям расходов:");
        System.out.println(exporter.export(categoryRows));
    }

    private static List<Transaction> exampleTransactions() {
        return List.of(
                new ExpenseTransaction(UUID.randomUUID(), LocalDate.of(2026, 12, 1),
                        new BigDecimal("850.00"), new Category("Еда"), "Продукты"),
                new ExpenseTransaction(UUID.randomUUID(), LocalDate.of(2026, 12, 2),
                        new BigDecimal("350.00"), new Category("Еда"), "Обед"),
                new ExpenseTransaction(UUID.randomUUID(), LocalDate.of(2026, 12, 3),
                        new BigDecimal("500.00"), new Category("Транспорт"), "Проезд"),
                new IncomeTransaction(UUID.randomUUID(), LocalDate.of(2026, 12, 4),
                        new BigDecimal("25000.00"), new Category("Зарплата"), "Зарплата"));
    }
}
