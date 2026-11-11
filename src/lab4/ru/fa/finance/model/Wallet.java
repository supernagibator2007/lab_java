package lab4.ru.fa.finance.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Wallet {
    private final UUID id;
    private final String name;
    private BigDecimal balance;

    public Wallet(String name, BigDecimal initialBalance) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название кошелька не может быть пустым");
        }
        if (initialBalance == null || initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным или null");
        }
        this.id = UUID.randomUUID();
        this.name = name;
        this.balance = initialBalance;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount);
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Недостаточно средств в кошельке «" + name + "»");
        }
        balance = balance.subtract(amount);
    }

    public static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Сумма должна быть больше нуля");
        }
    }

    void setBalance(BigDecimal balance) {
        this.balance = Objects.requireNonNull(balance);
    }

    @Override
    public String toString() {
        return name + ": " + balance;
    }
}
