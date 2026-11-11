package lab6.ru.fa.finance.repository;

import lab6.ru.fa.finance.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CsvTransactionFileRepository implements TransactionFileRepository {
    private static final String HEADER = "id;date;type;amount;category;description";

    @Override
    public List<Transaction> load(Path path) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line == null || !line.equals(HEADER)) {
                throw new IOException("Неверный заголовок CSV-файла");
            }
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                String[] fields = line.split(";", -1);
                if (fields.length != 6) throw new IOException("Неверный формат строки " + lineNumber);
                try {
                    UUID id = UUID.fromString(fields[0]);
                    LocalDate date = LocalDate.parse(fields[1]);
                    TransactionType type = TransactionType.valueOf(fields[2]);
                    BigDecimal amount = new BigDecimal(fields[3]);
                    Category category = new Category(fields[4]);
                    String description = fields[5];
                    transactions.add(switch (type) {
                        case INCOME -> new IncomeTransaction(id, date, amount, category, description);
                        case EXPENSE -> new ExpenseTransaction(id, date, amount, category, description);
                        case TRANSFER -> new TransferTransaction(id, date, amount, category, description);
                    });
                } catch (RuntimeException e) {
                    throw new IOException("Ошибка данных в строке " + lineNumber, e);
                }
            }
        }
        return transactions;
    }

    @Override
    public void save(Path path, List<Transaction> transactions) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (Transaction transaction : transactions) {
                String category = transaction.getCategory().getName();
                String description = transaction.getDescription();
                if (category.contains(";") || description.contains(";") || description.contains("\n") || description.contains("\r")) {
                    throw new IOException("Поля CSV не должны содержать ';' или перевод строки");
                }
                writer.write(String.join(";", transaction.getId().toString(), transaction.getDate().toString(),
                        transaction.getType().name(), transaction.getAmount().toPlainString(), category, description));
                writer.newLine();
            }
        }
    }
}
