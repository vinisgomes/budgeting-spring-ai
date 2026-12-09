package dio.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "GROQ_API_KEY", matches = ".+")
public class ToolCallingIT {
    @Autowired
    OpenAiChatModel openAiChatModel;

    @Test
    void should_executeSum_when_prompted() {
        var chatClient = ChatClient.builder(openAiChatModel)
                .defaultSystem("You are a mathematician")
                .defaultTools(new MathTools())
                .build();

        var response = chatClient.prompt(
                "Add 10 plus 20. Then subtract 30 from the previous result. Display only the final result without explanations")
                .call().content();

        assertThat(response).contains("0");
        System.out.println(response);
    }

    static class MathTools {
        @Tool(description = "Add two integers, a and b")
        public int sum(int a, int b) {
            return a + b;
        }

        @Tool(description = "Subtract two integers, a and b")
        public int diff(int a, int b) {
            return a - b;
        }
    }
}
