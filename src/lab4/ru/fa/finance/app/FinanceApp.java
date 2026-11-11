package lab4.ru.fa.finance.app;

import lab4.ru.fa.finance.model.InsufficientFundsException;
import lab4.ru.fa.finance.model.InvalidTransactionException;
import lab4.ru.fa.finance.model.Wallet;
import lab4.ru.fa.finance.service.WalletService;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FinanceApp {
    private static final Logger LOGGER = Logger.getLogger(FinanceApp.class.getName());

    public static void main(String[] args) {
        Wallet source = new Wallet("Основной", new BigDecimal("10000"));
        Wallet target = new Wallet("Накопления", new BigDecimal("5000"));
        WalletService walletService = new WalletService();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println("\n" + source);
                System.out.println(target);
                System.out.print("Введите сумму перевода или exit для выхода: ");
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("exit")) {
                    running = false;
                    continue;
                }

                try {
                    BigDecimal amount = new BigDecimal(input);
                    walletService.transfer(source, target, amount);
                    System.out.println("Перевод выполнен.");
                } catch (NumberFormatException e) {
                    System.out.println("Некорректный формат суммы. Попробуйте ещё раз.");
                    LOGGER.log(Level.WARNING, "Пользователь ввёл некорректную сумму", e);
                } catch (InsufficientFundsException e) {
                    System.out.println(e.getMessage());
                    LOGGER.log(Level.INFO, "Перевод не выполнен: недостаточно средств");
                } catch (InvalidTransactionException e) {
                    System.out.println(e.getMessage());
                    LOGGER.log(Level.WARNING, "Некорректная операция", e);
                } finally {
                    System.out.println("Обработка попытки перевода завершена.");
                }
            }
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Непредвиденная внутренняя ошибка приложения", e);
            System.out.println("Произошла внутренняя ошибка. Подробности записаны в журнал.");
        }

        System.out.println("Итоговый баланс: " + source + "; " + target);
    }
}
