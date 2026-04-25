package io.quarkiverse.langchain4j.mcp.runtime;

import java.util.Map;

import org.jboss.logging.Logger;

import dev.langchain4j.mcp.client.McpCallContext;
import dev.langchain4j.mcp.client.McpClientListener;
import dev.langchain4j.mcp.client.McpGetPromptResult;
import dev.langchain4j.mcp.client.McpReadResourceResult;
import dev.langchain4j.mcp.protocol.McpCallToolParams;
import dev.langchain4j.mcp.protocol.McpCallToolRequest;
import dev.langchain4j.mcp.protocol.McpGetPromptParams;
import dev.langchain4j.mcp.protocol.McpGetPromptRequest;
import dev.langchain4j.mcp.protocol.McpReadResourceParams;
import dev.langchain4j.mcp.protocol.McpReadResourceRequest;
import dev.langchain4j.service.tool.ToolExecutionResult;

/**
 * An MCP client listener that logs request and response details.
 * This listener is registered when logRequests or logResponses is enabled
 * in the MCP client configuration.
 */
public class LoggingMcpClientListener implements McpClientListener {

    private final boolean logRequests;
    private final boolean logResponses;
    private final Logger log;

    public LoggingMcpClientListener(boolean logRequests, boolean logResponses) {
        this.logRequests = logRequests;
        this.logResponses = logResponses;
        this.log = Logger.getLogger(LoggingMcpClientListener.class);
    }

    @Override
    public void beforeExecuteTool(McpCallContext context) {
        if (logRequests && context != null) {
            McpCallToolRequest request = (McpCallToolRequest) context.message();
            McpCallToolParams params = (McpCallToolParams) request.getParams();
            log.infof("MCP Request [tools/call]: id=%s, tool=%s, params=%s",
                    request.getId(),
                    params.getName(),
                    params);
        }
    }

    @Override
    public void afterExecuteTool(McpCallContext context, ToolExecutionResult result, Map<String, Object> rawResult) {
        if (logResponses && context != null) {
            McpCallToolRequest request = (McpCallToolRequest) context.message();
            McpCallToolParams params = (McpCallToolParams) request.getParams();
            log.infof("MCP Response [tools/call]: id=%s, tool=%s, result=%s, rawResult=%s",
                    request.getId(),
                    params.getName(),
                    result,
                    rawResult);
        }
    }

    @Override
    public void onExecuteToolError(McpCallContext context, Throwable error) {
        if (logResponses && context != null) {
            McpCallToolRequest request = (McpCallToolRequest) context.message();
            McpCallToolParams params = (McpCallToolParams) request.getParams();
            log.errorf(error, "MCP Error [tools/call]: id=%s, tool=%s",
                    request.getId(),
                    params.getName());
        }
    }

    @Override
    public void beforeResourceGet(McpCallContext context) {
        if (logRequests && context != null) {
            McpReadResourceRequest request = (McpReadResourceRequest) context.message();
            McpReadResourceParams params = (McpReadResourceParams) request.getParams();
            log.infof("MCP Request [resources/read]: id=%s, uri=%s",
                    request.getId(),
                    params.getUri());
        }
    }

    @Override
    public void afterResourceGet(McpCallContext context, McpReadResourceResult result, Map<String, Object> rawResult) {
        if (logResponses && context != null) {
            McpReadResourceRequest request = (McpReadResourceRequest) context.message();
            McpReadResourceParams params = (McpReadResourceParams) request.getParams();
            log.infof("MCP Response [resources/read]: id=%s, uri=%s, result=%s, rawResult=%s",
                    request.getId(),
                    params.getUri(),
                    result,
                    rawResult);
        }
    }

    @Override
    public void onResourceGetError(McpCallContext context, Throwable error) {
        if (logResponses && context != null) {
            McpReadResourceRequest request = (McpReadResourceRequest) context.message();
            McpReadResourceParams params = (McpReadResourceParams) request.getParams();
            log.errorf(error, "MCP Error [resources/read]: id=%s, uri=%s",
                    request.getId(),
                    params.getUri());
        }
    }

    @Override
    public void beforePromptGet(McpCallContext context) {
        if (logRequests && context != null) {
            McpGetPromptRequest request = (McpGetPromptRequest) context.message();
            McpGetPromptParams params = (McpGetPromptParams) request.getParams();
            log.infof("MCP Request [prompts/get]: id=%s, name=%s, args=%s",
                    request.getId(),
                    params.getName(),
                    params.getArguments());
        }
    }

    @Override
    public void afterPromptGet(McpCallContext context, McpGetPromptResult result, Map<String, Object> rawResult) {
        if (logResponses && context != null) {
            McpGetPromptRequest request = (McpGetPromptRequest) context.message();
            McpGetPromptParams params = (McpGetPromptParams) request.getParams();
            log.infof("MCP Response [prompts/get]: id=%s, name=%s, result=%s, rawResult=%s",
                    request.getId(),
                    params.getName(),
                    result,
                    rawResult);
        }
    }

    @Override
    public void onPromptGetError(McpCallContext context, Throwable error) {
        if (logResponses && context != null) {
            McpGetPromptRequest request = (McpGetPromptRequest) context.message();
            McpGetPromptParams params = (McpGetPromptParams) request.getParams();
            log.errorf(error, "MCP Error [prompts/get]: id=%s, name=%s",
                    request.getId(),
                    params.getName());
        }
    }
}
