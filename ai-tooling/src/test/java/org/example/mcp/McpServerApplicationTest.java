package org.example.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class McpServerApplicationTest {

    @Test
    void callServerForExistingTicker() {
        McpSchema.CallToolResult result = initServerAndCallToolForTicker("AAPL");
        assertThat(result.isError()).isFalse();
        McpSchema.TextContent textContent = (McpSchema.TextContent) result.content().getFirst();
        JsonNode jsonNode = new JsonMapper().readTree(textContent.text());
        assertThat(jsonNode.path("ticker").asString()).isEqualTo("AAPL");
        assertThat(jsonNode.path("source").asString()).isEqualTo("MCP_DEMO");
        assertThat(jsonNode.path("sourceUrl").asArray().size()).isEqualTo(1);
    }

    @Test
    void callServerForInvalidTicker() {
        McpSchema.CallToolResult result = initServerAndCallToolForTicker("");
        assertThat(result.isError()).isTrue();
    }

    private static McpSchema.CallToolResult initServerAndCallToolForTicker(String ticker) {
        Path classes = Path.of("target/classes").toAbsolutePath();
        Path libs = Path.of("target/lib").toAbsolutePath();
        var classpath = classes + File.pathSeparator + libs + File.separator + "*";
        var pathToJava = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        ServerParameters serverParameters = ServerParameters.builder(pathToJava)
                .args("-cp", classpath, "org.example.mcp.McpServerApplication", "--spring.profiles.active=mcp-demo")
                .build();
        StdioClientTransport transport = new StdioClientTransport(serverParameters, new JacksonMcpJsonMapper(new JsonMapper()));
        transport.setStdErrorHandler(System.err::println);

        McpSchema.CallToolResult result;
        try (var client = McpClient.sync(transport)
                .initializationTimeout(Duration.ofSeconds(60))
                .requestTimeout(Duration.ofSeconds(5))
                .build()) {

            result = client.callTool(new McpSchema.CallToolRequest("getFinancialStatements",
                    Map.of("request", Map.of("ticker", ticker, "annualPeriods", 5))));
        }
        return result;
    }
}