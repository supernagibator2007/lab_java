package lab5.ru.fa.finance.model;

import lab5.ru.fa.finance.model.Category;
import lab5.ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ExpenseTransaction extends Transaction {
    public ExpenseTransaction(UUID id, LocalDate date, BigDecimal amount, Category category) {
        super(id, date, amount, category);
    }

    @Override
    public BigDecimal balanceImpact() { return getAmount().negate(); }
}
