# Running the application

Requires Java 25 and Maven. The root POM builds three modules:

- `ai-tooling`: existing financial loaders, tool wrapper, filing utilities, tests,
  and fixtures. Its runnable JAR and runtime dependencies are under `ai-tooling/target/`.
- `chat-client`: Spring Boot module for the guided Spring AI lessons. Maven setup
  is ready; add the Spring AI BOM/provider dependency and application code in Lesson 4.
- `langchain4j-chat-client` provides a Spring Boot 4 application for experimenting
  with LangChain4j.

Build all modules from the repository root:

```bash
mvn package
```

Build or test a single module and its reactor prerequisites:

```bash
mvn -pl ai-tooling -am package
mvn -pl chat-client -am compile
mvn -pl langchain4j-chat-client -am package
```

Start the LangChain4j application with `mvn -pl langchain4j-chat-client spring-boot:run`.
The application starts without credentials. To make chat calls, add a
[LangChain4j Spring Boot 4 provider starter](https://docs.langchain4j.dev/tutorials/spring-boot-integration/)
and configure its chat model.

After adding the chat application's entry point, launch it with
`mvn -pl chat-client spring-boot:run`. The Boot plugin is not yet bound to
`repackage`, so the scaffold can be packaged before the application exists.

Pass the password directly on the command line, quoting the complete argument
with single quotes to preserve literal `$`, backslash, and `>` characters:
mvn
```bash
./run.sh 'dividendwatch.password=YOUR_PASSWORD' mode=DIVIDEND_WATCH stock.ticker=AAPL
```

The launcher defaults to `/usr/bin/chromium-browser`, debug logging enabled,
a visible browser, a 60-second timeout, and a 10-second post-login wait.
Set your username with `dividendwatch.username=your.email@example.com` or
`DIVIDENDWATCH_USERNAME`. Exported `DIVIDENDWATCH_BROWSER_EXECUTABLE_PATH`
(or `DIVIDENDWATCH_BROWSER_EXECUTABLE`), `DIVIDENDWATCH_DEBUG`,
`DIVIDENDWATCH_HEADLESS`, `DIVIDENDWATCH_PASSWORD`,
`DIVIDENDWATCH_POST_LOGIN_SETTLE_SECONDS`, `DIVIDENDWATCH_TIMEOUT_SECONDS`,
`DIVIDENDWATCH_USERNAME`, `MODE`, and `STOCK_TICKER` override these defaults.
The password has no default and is required for Dividend Watch. A command-line
password overrides `DIVIDENDWATCH_PASSWORD`; exporting the variable is optional.

To enter it literally, including characters such as `$`, backslashes, or `>`:

```bash
IFS= read -r -s -p 'Dividend Watch password: ' DIVIDENDWATCH_PASSWORD
printf '\n'
export DIVIDENDWATCH_PASSWORD
```

Avoid hardcoding a password in double quotes in the script: Bash expands `$`
expressions there. The launcher passes the exported value unchanged.

Arguments in `property=value` format override the environment and defaults:

```bash
./run.sh mode=EDGAR stock.ticker=MSFT 'edgar.user.agent=MyApp me@example.com'
./run.sh stock.ticker=AAPL dividendwatch.headless=true
```

The launcher converts properties to JVM `-D` options and executes `java -jar`.
It uses `JAVA_HOME/bin/java` when `JAVA_HOME` is set, otherwise `java` on `PATH`.
Keep `ai-tooling/target/lib/` alongside `ai-tooling/target/ai-tooling-1.0-SNAPSHOT.jar`;
the JAR manifest references those dependencies.

## Missing values in EDGAR statement output

Balance-sheet, income-statement, and cash-flow values are formatted numeric strings
or JSON `null`:

- `"0"` represents a reported or calculated zero.
- `null` means the value is unavailable from the selected filing and cannot be
  calculated from the available inputs.

For example:

```json
{
  "metric": "Total equity",
  "values": {
    "2025": "0",
    "2024": null
  }
}
```

Here, total equity is zero for 2025 and unavailable for 2024.

Calculated metrics—including sums, differences, and residual “other”
categories—require all their inputs. If any required input is unavailable, the
calculated value is also `null`. An absent fact is never assumed to be zero.

Consumers should display `null` as **N/A** or **Unavailable** and preserve it
when processing data. Ratios or totals requiring a missing value should remain
unavailable rather than substituting zero.

## EDGAR cash-flow statements

`org.example.statements.cashflow.EdgarCashFlowStatementService` fetches annual
cash-flow data using the same ticker lookup, submissions, and
[company-facts API](https://www.sec.gov/search-filings/edgar-application-programming-interfaces)
as the other EDGAR services. It returns the shared `FinancialStatements` model:

```java
FinancialStatements statements = new EdgarCashFlowStatementService(
        "MyApp your.email@example.com")
        .annualCashFlowStatement(new FinancialStatementRequest("AAPL", 4));
```

The metric enum defines 14 rows: net income, depreciation/depletion/amortization,
share-based compensation, deferred income tax, operating cash flow, capital
expenditures, investing cash flow, dividends, common-stock repurchases,
long-term debt proceeds and repayments, financing cash flow, net change in cash
including restricted cash, and free cash flow. These are selected standard
US-GAAP concepts, not a reconstruction of every line in a company's filing.
Continuing-operations-only totals are not substituted for overall activity totals.

The service selects recent 10-K filings and matches each fact's accession,
report end date, annual filing period (`FY`), and USD unit. Its annual-duration
filter accepts 350–380 days, including 52- and 53-week fiscal years, and excludes
quarterly, year-to-date, and short transition periods. Missing values remain
`null`, while reported zeros remain `"0"`.

Values retain their reported signs: payment concepts such as capital expenditures
and dividends normally contain positive outflow amounts, while net cash-flow
totals may be positive or negative. Free cash flow is defined here as operating
cash flow minus payments to acquire property, plant, and equipment. Both inputs
must be available and have identical start and end dates; otherwise it is `null`.
Net change in cash includes restricted cash and exchange-rate effects and is read
directly from its reported concept, not derived by adding activity totals.
