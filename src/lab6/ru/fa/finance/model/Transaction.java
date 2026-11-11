package lab6.ru.fa.finance.model;

import lab6.ru.fa.finance.model.Category;
import lab6.ru.fa.finance.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public abstract class Transaction {
    private final UUID id;
    private final LocalDate date;
    private final BigDecimal amount;
    private final Category category;
    private final String description;

    protected Transaction(UUID id, LocalDate date, BigDecimal amount, Category category, String description) {
        if (id == null || date == null || amount == null || amount.signum() <= 0 || category == null
                || description == null || description.isBlank() || description.contains(";")
                || description.contains("\n") || description.contains("\r")) {
            throw new IllegalArgumentException("Некорректные данные транзакции");
        }
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    public UUID getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
    public Category getCategory() { return category; }
    public String getDescription() { return description; }
    public abstract TransactionType getType();

    @Override public String toString() {
        return id + " | " + date + " | " + getType() + " | " + amount + " | " + category + " | " + description;
    }
}
