package lab8.model;

import lab6.ru.fa.finance.model.Transaction;
import lab8.annotation.ReportColumn;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionReportRow {
    private final Transaction transaction;

    public TransactionReportRow(Transaction transaction) {
        this.transaction = transaction;
    }

    @ReportColumn(name = "Дата", order = 1)
    public LocalDate getDate() { return transaction.getDate(); }

    @ReportColumn(name = "Категория", order = 2)
    public String getCategory() { return transaction.getCategory().getName(); }

    @ReportColumn(name = "Сумма", order = 3)
    public BigDecimal getAmount() { return transaction.getAmount(); }

    @ReportColumn(name = "Тип", order = 4)
    public String getType() { return transaction.getType().name(); }

    public String getDescription() { return transaction.getDescription(); }
}
