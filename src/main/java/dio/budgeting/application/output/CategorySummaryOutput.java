package dio.budgeting.application.output;

import java.math.BigDecimal;

import dio.budgeting.domain.Category;

public record CategorySummaryOutput(
        String category,
        int transactionCount,
        BigDecimal totalAmount) {

    public static CategorySummaryOutput from(Category category, int transactionCount, long totalAmountInCents) {
        return new CategorySummaryOutput(category.name(), transactionCount,
                BigDecimal.valueOf(totalAmountInCents, 2));
    }
}
