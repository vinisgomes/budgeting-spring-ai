package dio.budgeting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dio.budgeting.application.SummarizeTransactionsByCategoryUseCase;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

@ExtendWith(MockitoExtension.class)
public class SummarizeTransactionsByCategoryUseCaseTest {
    @Mock
    TransactionRepository transactionRepository;
    @InjectMocks
    SummarizeTransactionsByCategoryUseCase useCase;

    // Unity Test

    @Test
    void shouldSummarizeTransactionsByCategory() {
        Category category = Category.GROCERIES;
        Transaction transaction1 = new Transaction("Supermarket", 1550, category);
        Transaction transaction2 = new Transaction("Supermarket", 2450, category);
        when(transactionRepository.findAllByCategory(Category.GROCERIES))
                .thenReturn(List.of(transaction1, transaction2));

        var result = useCase.execute(Category.GROCERIES);

        assertThat(result.category()).isEqualTo("GROCERIES");
        assertThat(result.transactionCount()).isEqualTo(2);
        assertThat(result.totalAmount()).isEqualByComparingTo("40.00");
    }

    @Test
    void shouldReturnZeroWhenCategoryHasNoTransactions() {
        when(transactionRepository.findAllByCategory(Category.GROCERIES))
                .thenReturn(List.of());

        var result = useCase.execute(Category.GROCERIES);

        assertThat(result.transactionCount()).isEqualTo(0);
        assertThat(result.totalAmount()).isEqualTo(new BigDecimal("0.00"));
    }
}
