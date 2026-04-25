package io.quarkiverse.langchain4j.mcp.runtime.config;

import io.quarkus.runtime.annotations.ConfigGroup;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

@ConfigGroup
public interface McpClientBuildTimeConfig {

    /**
     * Whether this MCP client is enabled.
     */
    @WithDefault("true")
    boolean enabled();

    /**
     * Transport type
     */
    @WithDefault("stdio")
    McpTransportType transportType();

    /**
     * Whether metrics are published in case a metrics extension is present.
     */
    @WithName("metrics.enabled")
    @WithDefault("false")
    boolean metricsEnabled();

    /**
     * Whether to log MCP requests.
     */
    @WithName("log-requests")
    @WithDefault("false")
    boolean logRequests();

    /**
     * Whether to log MCP responses.
     */
    @WithName("log-responses")
    @WithDefault("false")
    boolean logResponses();

}
