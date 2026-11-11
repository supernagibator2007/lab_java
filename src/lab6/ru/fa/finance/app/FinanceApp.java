package lab6.ru.fa.finance.app;

import lab6.ru.fa.finance.model.ExpenseTransaction;
import lab6.ru.fa.finance.model.IncomeTransaction;
import lab6.ru.fa.finance.model.*;
import lab6.ru.fa.finance.repository.CsvTransactionFileRepository;
import lab6.ru.fa.finance.repository.TransactionFileRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FinanceApp {
    private static final Logger LOGGER = Logger.getLogger(FinanceApp.class.getName());

    public static void main(String[] args) {
        try {
            Path directory = Path.of("data");
            Files.createDirectories(directory);
            Path csv = directory.resolve("transactions.csv");
            Path copy = directory.resolve("transactions_copy.csv");

            List<Transaction> transactions = List.of(
                    new IncomeTransaction(UUID.randomUUID(), LocalDate.now(), new BigDecimal("50000.00"),
                            new Category("Зарплата"), "Зарплата"),
                    new ExpenseTransaction(UUID.randomUUID(), LocalDate.now(), new BigDecimal("350.50"),
                            new Category("Еда"), "Покупка кофе")
            );

            TransactionFileRepository repository = new CsvTransactionFileRepository();
            repository.save(csv, transactions);
            List<Transaction> loaded = repository.load(csv);
            System.out.println("Загружено транзакций: " + loaded.size());
            loaded.forEach(System.out::println);

            System.out.println("Файл существует: " + Files.exists(csv));
            System.out.println("Размер файла: " + Files.size(csv) + " байт");
            Files.copy(csv, copy, StandardCopyOption.REPLACE_EXISTING);

            Path encodingFile = directory.resolve("encoding.txt");
            Files.writeString(encodingFile, "Доход;Расход;Кофе;Счет", StandardCharsets.UTF_8);
            System.out.println("UTF-8: " + Files.readString(encodingFile, StandardCharsets.UTF_8));
            Charset wrongCharset = Charset.forName("windows-1251");
            System.out.println("Неверная кодировка: " + Files.readString(encodingFile, wrongCharset));

            Path textCopy = directory.resolve("encoding_copy.txt");
            try (BufferedReader reader = Files.newBufferedReader(encodingFile, StandardCharsets.UTF_8);
                 BufferedWriter writer = Files.newBufferedWriter(textCopy, StandardCharsets.UTF_8)) {
                char[] buffer = new char[1024];
                int count;
                while ((count = reader.read(buffer)) != -1) writer.write(buffer, 0, count);
            }

            Path binaryFile = directory.resolve("sample.bin");
            Path binaryCopy = directory.resolve("sample_copy.bin");
            Files.write(binaryFile, new byte[]{0, 1, 2, 3, 10, 13, -1});
            try (var input = Files.newInputStream(binaryFile); var output = Files.newOutputStream(binaryCopy)) {
                byte[] buffer = new byte[1024];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            }
            System.out.println("Копия CSV: " + Files.exists(copy));
            System.out.println("Копия бинарного файла: " + Files.exists(binaryCopy));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Ошибка при работе с файлами", e);
            System.err.println("Не удалось выполнить операцию с файлом: " + e.getMessage());
        }
    }
}
