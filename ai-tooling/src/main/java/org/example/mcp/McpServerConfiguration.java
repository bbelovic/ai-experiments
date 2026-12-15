package org.example.mcp;

import org.example.loader.FinancialDataLoader;
import org.example.loader.edgar.EdgarDataLoader;
import org.example.statements.FinancialStatements;
import org.example.statements.balancesheet.EdgarBalanceSheetService;
import org.example.statements.cashflow.EdgarCashFlowStatementService;
import org.example.statements.income.EdgarIncomeStatementService;
import org.example.tools.EdgarDataLoaderTool;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
@Profile("mcp-demo")
public class McpServerConfiguration {
//    private static final String USER_AGENT = "ai-experiments test@example.com";
//
//    @Bean
//    public ObjectMapper objectMapper() {
//        return new ObjectMapper();
//    }
//
//    @Bean
//    public HttpClient httpClient() {
//        return HttpClient.newHttpClient();
//    }
//
//    @Bean
//    public EdgarBalanceSheetService edgarBalanceSheetService(HttpClient httpClient, ObjectMapper mapper) {
//        return new EdgarBalanceSheetService(httpClient, mapper, USER_AGENT,
//                EnumSet.allOf(BalanceSheetMetricEnumType.class));
//
//    }
//
//    @Bean
//    public EdgarCashFlowStatementService edgarCashFlowStatementService(HttpClient httpClient, ObjectMapper mapper) {
//        return new EdgarCashFlowStatementService(httpClient, mapper, USER_AGENT);
//    }
//
//    @Bean
//    public EdgarIncomeStatementService edgarIncomeStatementService(HttpClient httpClient, ObjectMapper objectMapper) {
//        return new EdgarIncomeStatementService(httpClient, objectMapper, USER_AGENT);
//    }

    @Bean
    public ToolCallbackProvider tool() {
        FinancialDataLoader loader = (request) -> {
            System.err.println("Fixture loader invoked: " + request.ticker());
            return new FinancialStatements(
                request.ticker(),
                "MCP_DEMO",
                List.of("https://acme.com"),
                List.of(
                        new FinancialStatements.StatementTable("Income Statement", List.of("2024", "2023"),
                                List.of(new FinancialStatements.StatementRow("Revenue", revenues()))),
                        new FinancialStatements.StatementTable("Balance Sheet", List.of("2024"),
                                List.of(new FinancialStatements.StatementRow("Total assets", Map.of("2024", "359,241,000")))),
                        new FinancialStatements.StatementTable("Cash Flow Statement", List.of("2024"),
                                List.of(new FinancialStatements.StatementRow("Free cash flow", Map.of("2024", "0"))))
                )
        );};
        var tool = new EdgarDataLoaderTool(loader);

        return ToolCallbackProvider.from(ToolCallbacks.from(tool));
    }

    private static Map<String, String> revenues() {
        Map<String, String> revenues = new LinkedHashMap<>();
        revenues.put("2024", "466,823,000");
        revenues.put("2023", null);
        return revenues;
    }
}
