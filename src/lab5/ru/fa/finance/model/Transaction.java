package lab5.ru.fa.finance.model;

import lab5.ru.fa.finance.model.Category;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public abstract class Transaction implements Identifiable<UUID> {
    private final UUID id;
    private final LocalDate date;
    private final BigDecimal amount;
    private final Category category;

    protected Transaction(UUID id, LocalDate date, BigDecimal amount, Category category) {
        if (id == null || date == null || amount == null || category == null) {
            throw new IllegalArgumentException("Поля транзакции не должны быть null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.category = category;
    }

    @Override
    public final UUID getId() { return id; }
    public final LocalDate getDate() { return date; }
    public final BigDecimal getAmount() { return amount; }
    public final Category getCategory() { return category; }
    public abstract BigDecimal balanceImpact();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Transaction other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", date=" + date
                + ", amount=" + amount + ", category=" + category + "}";
    }
}
