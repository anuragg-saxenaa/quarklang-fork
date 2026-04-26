package io.quarkiverse.langchain4j.test.toolresolution;

import java.util.function.Supplier;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;

import org.assertj.core.api.Assertions;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.output.TokenUsage;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkus.test.QuarkusUnitTest;

/**
 * Verify functionality of {@link RegisterAiService#maxSequentialToolInvocations()} and
 * {@link RegisterAiService#maxSequentialToolsInvocations()} with config property override.
 */
public class MaxSequentialToolExecutionsTest {

    @RegisterExtension
    static final QuarkusUnitTest unitTest = new QuarkusUnitTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class)
                    .addClasses());

    // chat model that simply always requests to execute the 'dummy' tool
    static ChatModel chatModel = new ChatModel() {
        @Override
        public ChatResponse chat(ChatRequest chatRequest) {
            ToolExecutionRequest toolExecutionRequest = ToolExecutionRequest.builder()
                    .name("dummy")
                    .id("dummy")
                    .arguments("{}")
                    .build();
            TokenUsage usage = new TokenUsage(42, 42);
            return ChatResponse.builder().aiMessage(AiMessage.from(toolExecutionRequest))
                    .tokenUsage(usage)
                    .finishReason(FinishReason.TOOL_EXECUTION)
                    .build();
        }
    };

    // Test deprecated attribute
    @RegisterAiService(maxSequentialToolInvocations = 5, tools = Tools.class, chatLanguageModelSupplier = ModelSupplier.class)
    public interface AiServiceWithDeprecatedAttr {
        String chat(String message);
    }

    // Test new attribute
    @RegisterAiService(maxSequentialToolsInvocations = 3, tools = Tools.class, chatLanguageModelSupplier = ModelSupplier.class)
    public interface AiServiceWithNewAttr {
        String chat(String message);
    }

    public static class ModelSupplier implements Supplier<ChatModel> {

        @Override
        public ChatModel get() {
            return chatModel;
        }
    }

    @ApplicationScoped
    public static class Tools {

        static volatile int invocations = 0;

        @Tool
        public String dummy(String message) {
            invocations++;
            return "ok";
        }
    }

    @Inject
    AiServiceWithDeprecatedAttr aiServiceWithDeprecatedAttr;

    @Inject
    AiServiceWithNewAttr aiServiceWithNewAttr;

    @Test
    @ActivateRequestContext
    public void testDeprecatedAttribute() {
        try {
            aiServiceWithDeprecatedAttr.chat("blabla");
            if (Tools.invocations > 5) {
                Assertions.fail("Should have exceeded max sequential tool executions already");
            }
        } catch (RuntimeException ex) {
            // expected
        }
        Assertions.assertThat(Tools.invocations).isEqualTo(5);
    }

    @Test
    @ActivateRequestContext
    public void testNewAttribute() {
        Tools.invocations = 0;
        try {
            aiServiceWithNewAttr.chat("blabla");
            if (Tools.invocations > 3) {
                Assertions.fail("Should have exceeded max sequential tool executions already");
            }
        } catch (RuntimeException ex) {
            // expected
        }
        Assertions.assertThat(Tools.invocations).isEqualTo(3);
    }
}
