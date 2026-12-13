package dio.budgeting.infrastructure.http.response;

import java.math.BigDecimal;

import dio.budgeting.application.output.CategorySummaryOutput;

public record CategorySummaryResponse(
        String category,
        int transactionCount,
        BigDecimal totalAmount) {
    public static CategorySummaryResponse from(CategorySummaryOutput output) {
        return new CategorySummaryResponse(output.category(), output.transactionCount(), output.totalAmount());
    }
}
