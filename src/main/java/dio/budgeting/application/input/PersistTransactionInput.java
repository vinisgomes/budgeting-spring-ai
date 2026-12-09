package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import org.springframework.ai.tool.annotation.ToolParam;

public record PersistTransactionInput(@ToolParam(description = "Expense description") String description,
        @ToolParam(description = "Expense amount (in cents)") long amount,
        @ToolParam(description = "Transaction category") Category category) {
}
