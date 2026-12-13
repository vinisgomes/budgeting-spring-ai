package dio.budgeting.application;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import dio.budgeting.application.output.CategorySummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

@Service
public class SummarizeTransactionsByCategoryUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeTransactionsByCategoryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-transactions-by-category", description = "Calculate the total amount spent in dollars and the number of transactions in a category.")
    public CategorySummaryOutput execute(
            @ToolParam(description = "Transaction category to summarize") Category category) {
        var transactions = transactionRepository.findAllByCategory(category);
        long totalAmount = transactions
                .stream()
                .mapToLong(Transaction::getAmount)
                .sum();
        return CategorySummaryOutput.from(category, transactions.size(), totalAmount);
    }
}
