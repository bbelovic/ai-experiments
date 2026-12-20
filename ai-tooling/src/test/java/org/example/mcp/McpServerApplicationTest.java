package org.example.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class McpServerApplicationTest {

    private static final String SERVER_IDENTIFICATION = "financial-tool-learning";
    private static final String TOOL_NAME = "getFinancialStatements";

    @ParameterizedTest
    @ValueSource(strings = {"AAPL", " aapl   "})
    void callServerForExistingTicker(String ticker) {
        McpSchema.CallToolResult result = initServerAndCallToolForTicker(ticker);
        assertThat(result.isError()).isFalse();
        McpSchema.TextContent textContent = (McpSchema.TextContent) result.content().getFirst();
        JsonNode jsonNode = new JsonMapper().readTree(textContent.text());
        assertThat(jsonNode.path("ticker").asString()).isEqualTo("AAPL");
        assertThat(jsonNode.path("source").asString()).isEqualTo("MCP_DEMO");
        assertThat(jsonNode.path("sourceUrl").asArray().size()).isEqualTo(1);

        JsonNode cashFlowStatement = getStatementByName(jsonNode, "Cash Flow Statement");
        JsonNode freeCashFlow = getMetricByName(cashFlowStatement, "Free cash flow");
        JsonNode freeCashFlow2024 = freeCashFlow.path("values").path("2024");
        assertThat(freeCashFlow2024.isString()).as("2024 free cash flow is a JSON string").isTrue();
        assertThat(freeCashFlow2024.stringValue()).as("2024 free cash flow").isEqualTo("0");


        JsonNode incomeStatement = getStatementByName(jsonNode, "Income Statement");

        JsonNode revenue = getMetricByName(incomeStatement, "Revenue");
        assertThat(revenue.path("values").path("2023").isNull()).isTrue();


    }

    private static JsonNode getMetricByName(JsonNode incomeStatement, String metricName) {
        return incomeStatement.path("rows").valueStream()
                .filter(row -> metricName.equals(row.path("metric").asString()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing metric: " + metricName));
    }

    private static JsonNode getStatementByName(JsonNode jsonNode, String statementName) {
        return jsonNode.path("statements").valueStream()
                .filter(statement -> statementName.equals(statement.path("name").asString()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing statement: " + statementName));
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
            McpSchema.InitializeResult initialized = client.initialize();
            String name = initialized.serverInfo().name();
            assertThat(name)
                    .isEqualTo(SERVER_IDENTIFICATION);
            McpSchema.ListToolsResult tools = client.listTools();

            McpSchema.Tool financialStatementTool = tools.tools().stream()
                    .filter(tool -> TOOL_NAME.equals(tool.name()))
                    .findFirst().orElseThrow(() -> new AssertionError("Tool not found: " + TOOL_NAME));
            assertToolInputSchema(financialStatementTool);

            result = client.callTool(new McpSchema.CallToolRequest(financialStatementTool.name(),
                    Map.of("request", Map.of("ticker", ticker, "annualPeriods", 5))));
        }
        return result;
    }

    private static void assertToolInputSchema(McpSchema.Tool tool) {
        JsonNode inputSchema = new JsonMapper().valueToTree(tool.inputSchema());
        JsonNode request = inputSchema.path("properties").path("request");
        assertThat(request.path("type").stringValue()).as("request type").isEqualTo("object");

        JsonNode requestProperties = request.path("properties");
        assertThat(requestProperties.path("ticker").path("type").stringValue())
                .as("ticker type").isEqualTo("string");
        assertThat(requestProperties.path("annualPeriods").path("type").stringValue())
                .as("annualPeriods type").isEqualTo("integer");
    }
}
