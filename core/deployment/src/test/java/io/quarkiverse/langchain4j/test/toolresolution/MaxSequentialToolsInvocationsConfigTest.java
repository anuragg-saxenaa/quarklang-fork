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
 * Test that config property quarkus.langchain4j.ai-service.max-sequential-tools-invocations
 * properly overrides the default limit (10).
 */
public class MaxSequentialToolsInvocationsConfigTest {

    @RegisterExtension
    static final QuarkusUnitTest unitTest = new QuarkusUnitTest()
            .overrideConfigKey("quarkus.langchain4j.ai-service.max-sequential-tools-invocations", "3")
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

    // No explicit maxSequentialToolInvocations set - should use config value of 3
    @RegisterAiService(tools = Tools.class, chatLanguageModelSupplier = ModelSupplier.class)
    public interface AiServiceFromConfig {
        String chat(String message);
    }

    // Explicit annotation value should override config
    @RegisterAiService(maxSequentialToolsInvocations = 7, tools = Tools.class, chatLanguageModelSupplier = ModelSupplier.class)
    public interface AiServiceWithAnnotationOverride {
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
    AiServiceFromConfig aiServiceFromConfig;

    @Inject
    AiServiceWithAnnotationOverride aiServiceWithAnnotationOverride;

    @Test
    @ActivateRequestContext
    public void testConfigOverridesDefault() {
        // Config sets limit to 3, so without annotation it should use 3
        Tools.invocations = 0;
        try {
            aiServiceFromConfig.chat("blabla");
        } catch (RuntimeException ex) {
            // expected when limit is exceeded
        }
        Assertions.assertThat(Tools.invocations).isEqualTo(3);
    }

    @Test
    @ActivateRequestContext
    public void testAnnotationOverridesConfig() {
        // Annotation sets limit to 7, which should override config value of 3
        Tools.invocations = 0;
        try {
            aiServiceWithAnnotationOverride.chat("blabla");
        } catch (RuntimeException ex) {
            // expected when limit is exceeded
        }
        Assertions.assertThat(Tools.invocations).isEqualTo(7);
    }
}