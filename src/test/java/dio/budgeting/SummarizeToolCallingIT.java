package dio.budgeting;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.Charset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.SummarizeTransactionsByCategoryUseCase;
import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;

import org.springframework.core.io.Resource;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GROQ_API_KEY", matches = ".+")
public class SummarizeToolCallingIT {
    @Autowired
    OpenAiChatModel openAiChatModel;

    @Autowired
    PersistTransactionUseCase persistTransactionUseCase;

    @Autowired
    ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;

    @Autowired
    SummarizeTransactionsByCategoryUseCase summarizeTransactionsByCategoryUseCase;

    @Value("classpath:prompts/system-message.st")
    Resource systemPrompt;

    // Arrange -> Act -> Assert

    @Test
    void shouldSummarizeAutoTransactionsWhenPrompted() throws IOException {

        persistTransactionUseCase.execute(new PersistTransactionInput("Gas station", 5000, Category.AUTO));
        persistTransactionUseCase.execute(new PersistTransactionInput("Parking", 3000, Category.AUTO));
        var chatClient = ChatClient.builder(openAiChatModel)
                .defaultSystem(systemPrompt.getContentAsString(Charset.defaultCharset()))
                .defaultTools(persistTransactionUseCase, listTransactionsByCategoryUseCase,
                        summarizeTransactionsByCategoryUseCase)
                .build();

        var response = chatClient.prompt(
                "How much did I spend on auto and how many transactions are there?").call()
                .content();

        assertThat(response).contains("80", "2").hasSizeLessThanOrEqualTo(200);
        System.out.println(response);
    }
}
