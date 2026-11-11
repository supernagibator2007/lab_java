package lab6.ru.fa.finance.model;

import lab6.ru.fa.finance.model.Category;
import lab6.ru.fa.finance.model.Transaction;
import lab6.ru.fa.finance.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ExpenseTransaction extends Transaction {
    public ExpenseTransaction(UUID id, LocalDate date, BigDecimal amount, Category category, String description) {
        super(id, date, amount, category, description);
    }
    @Override public TransactionType getType() { return TransactionType.EXPENSE; }
}
