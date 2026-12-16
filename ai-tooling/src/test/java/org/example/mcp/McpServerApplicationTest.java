package org.example.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpTransport;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

class McpServerApplicationTest {

    @Test
    void testCommunicationWithServer() {
        Path classes = Path.of("target/classes").toAbsolutePath();
        Path libs = Path.of("target/libs").toAbsolutePath();
        var classpath = classes + File.pathSeparator + libs + File.pathSeparator + "*";
        var pathToJava = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        ServerParameters serverParameters = ServerParameters.builder(pathToJava)
                .args("-cp", classpath, "org.example.mcp.McpServerApplication", "--spring.profiles.active=mcp-demo")
                .build();
        StdioClientTransport transport = new StdioClientTransport(serverParameters, new JacksonMcpJsonMapper(new JsonMapper()));
        transport.setStdErrorHandler(System.err::println);

        try(var client = McpClient.sync(transport)
                .initializationTimeout(Duration.ofSeconds(60))
                .requestTimeout(Duration.ofSeconds(5))
                .build()) {
            McpSchema.InitializeResult initialized = client.initialize();
            McpSchema.ListToolsResult tools = client.listTools();

            var result = client.callTool(new McpSchema.CallToolRequest("getFinancialStatements",
                    Map.of("request", Map.of("ticker", "AAPL", "annualPeriods", 5))));
            McpSchema.TextContent textContent = (McpSchema.TextContent) result.content().getFirst();
            JsonNode jsonNode = new JsonMapper().readTree(textContent.text());
            Assertions.assertThat(result.isError()).isFalse();
            System.out.println(jsonNode);

        }

    }
}