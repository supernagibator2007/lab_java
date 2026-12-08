package lab8.model;

import lab8.annotation.ReportColumn;
import java.math.BigDecimal;

public class CategoryReportRow {
    private final String category;
    private final BigDecimal total;

    public CategoryReportRow(String category, BigDecimal total) {
        this.category = category;
        this.total = total;
    }

    @ReportColumn(name = "Категория", order = 1)
    public String getCategory() { return category; }

    @ReportColumn(name = "Всего расходов", order = 2)
    public BigDecimal getTotal() { return total; }
}
