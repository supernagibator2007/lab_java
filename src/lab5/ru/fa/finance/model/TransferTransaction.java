package lab5.ru.fa.finance.model;

import lab5.ru.fa.finance.model.Category;
import lab5.ru.fa.finance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class TransferTransaction extends Transaction {
    private final boolean outgoing;

    public TransferTransaction(UUID id, LocalDate date, BigDecimal amount,
                               Category category, boolean outgoing) {
        super(id, date, amount, category);
        this.outgoing = outgoing;
    }

    @Override
    public BigDecimal balanceImpact() {
        return outgoing ? getAmount().negate() : getAmount();
    }
}
