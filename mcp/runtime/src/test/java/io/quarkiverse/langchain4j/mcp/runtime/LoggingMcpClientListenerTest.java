package io.quarkiverse.langchain4j.mcp.runtime;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link LoggingMcpClientListener}.
 */
class LoggingMcpClientListenerTest {

    @Test
    void shouldCreateListenerWithBothLogsEnabled() {
        LoggingMcpClientListener listener = new LoggingMcpClientListener(true, true);
        assertNotNull(listener);
    }

    @Test
    void shouldCreateListenerWithRequestsOnly() {
        LoggingMcpClientListener listener = new LoggingMcpClientListener(true, false);
        assertNotNull(listener);
    }

    @Test
    void shouldCreateListenerWithResponsesOnly() {
        LoggingMcpClientListener listener = new LoggingMcpClientListener(false, true);
        assertNotNull(listener);
    }

    @Test
    void shouldCreateListenerWithLoggingDisabled() {
        LoggingMcpClientListener listener = new LoggingMcpClientListener(false, false);
        assertNotNull(listener);
    }

    @Test
    void shouldHandleToolCallbacksGracefullyEvenWithoutContext() {
        // Verify that the listener methods don't throw when called with null
        LoggingMcpClientListener listener = new LoggingMcpClientListener(true, true);
        assertDoesNotThrow(() -> listener.beforeExecuteTool(null));
        assertDoesNotThrow(() -> listener.afterExecuteTool(null, null, null));
        assertDoesNotThrow(() -> listener.onExecuteToolError(null, new RuntimeException("test")));
        assertDoesNotThrow(() -> listener.beforeResourceGet(null));
        assertDoesNotThrow(() -> listener.afterResourceGet(null, null, null));
        assertDoesNotThrow(() -> listener.onResourceGetError(null, new RuntimeException("test")));
        assertDoesNotThrow(() -> listener.beforePromptGet(null));
        assertDoesNotThrow(() -> listener.afterPromptGet(null, null, null));
        assertDoesNotThrow(() -> listener.onPromptGetError(null, new RuntimeException("test")));
    }

    @Test
    void shouldHandleResourceCallbacksGracefullyEvenWithoutContext() {
        LoggingMcpClientListener listener = new LoggingMcpClientListener(true, true);
        assertDoesNotThrow(() -> listener.beforeResourceGet(null));
        assertDoesNotThrow(() -> listener.afterResourceGet(null, null, null));
        assertDoesNotThrow(() -> listener.onResourceGetError(null, new RuntimeException("test")));
    }

    @Test
    void shouldHandlePromptCallbacksGracefullyEvenWithoutContext() {
        LoggingMcpClientListener listener = new LoggingMcpClientListener(true, true);
        assertDoesNotThrow(() -> listener.beforePromptGet(null));
        assertDoesNotThrow(() -> listener.afterPromptGet(null, null, null));
        assertDoesNotThrow(() -> listener.onPromptGetError(null, new RuntimeException("test")));
    }
}
