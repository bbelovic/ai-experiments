# Java enterprise AI resources

Sources initially reviewed on 2026-11-04; session 4 setup sources checked on 2026-11-10. The reviewed Spring AI reference identifies itself as 2.0.2 and supports Boot 4.1.x. Lesson 4 pins Boot 4.1.2 and AI 2.0.2 with Java 25. Recheck before later upgrades; do not mix release-line configuration.

## Lesson 6: first MCP server (checked 2026-12-09)

Use the project's existing Spring AI 2.0.0 with Boot 4.1.2, not an automatic upgrade. Current unversioned Spring AI docs identify as 2.1.0; the /2.0/ reference currently labels itself RC2. The exact starter 2.0.0 and its MCP Java SDK 2.0.0 dependencies were downloaded and exercised in a temporary project: initialize, discover, invoke successfully, reject invalid record data, and close. No provider or SEC calls.

- [MCP 2025-11-25: STDIO transport](https://modelcontextprotocol.io/specification/2025-11-25/basic/transports#stdio)
  Primary reading for lesson 6: subprocess communication and separation of protocol STDOUT from diagnostic STDERR. STDIO uses separate processes, even though some Spring reference prose loosely describes it as in-process.
- [MCP 2025-11-25: lifecycle](https://modelcontextprotocol.io/specification/2025-11-25/basic/lifecycle)
  Initialization, capability/version agreement, operation, and shutdown. This was the version negotiated in the local probe; do not confuse the SDK release number with a protocol revision.
- [MCP 2025-11-25: tools](https://modelcontextprotocol.io/specification/2025-11-25/server/tools)
  tools/list, tools/call, content blocks, and tool-error results. Distinguish tool errors returned through MCP from connection failures.
- [Spring AI: STDIO starter and callback registration](https://docs.spring.io/spring-ai/reference/2.0/api/mcp/mcp-stdio-sse-server-boot-starter-docs.html)
  Concept reference for spring-ai-starter-mcp-server and ToolCallbackProvider registration. Exact version behavior was checked against the released artifacts rather than relying solely on this reference's current RC label.
- [Spring AI v2.0.0: server auto-configuration source](https://github.com/spring-projects/spring-ai/blob/v2.0.0/auto-configurations/mcp/spring-ai-autoconfigure-mcp-server-common/src/main/java/org/springframework/ai/mcp/server/common/autoconfigure/McpServerAutoConfiguration.java)
  Pinned release source for transport/server wiring.
- [MCP Java SDK v2.0.0](https://github.com/modelcontextprotocol/java-sdk/tree/v2.0.0)
  Release-specific Java client, transport, JSON mapper, and schema APIs. Lesson 6 uses StdioClientTransport(ServerParameters, McpJsonMapper), McpClient.sync(...), and try-with-resources.

## Knowledge

- [Spring AI: Tool Calling](https://docs.spring.io/spring-ai/reference/api/tools.html)
  Primary source for the model-request/application-execution boundary and Java tool integration. Use for lessons 0001 and later tool implementation.
  Rechecked for lesson 0005: use the declarative tool and parameter sections. The project currently uses Spring AI 2.0.0; local JAR inspection confirmed the ToolCallbacks.from, ToolCallback.call, ToolDefinition, Tool, and ToolParam APIs used in the exercise. Keep the tooling dependency on that same version until a deliberate upgrade.
- [MCP: Architecture overview](https://modelcontextprotocol.io/docs/learn/architecture)
  Protocol project's explanation of hosts, clients, servers, and capability exchange. Use for lesson 0002; protocol details may evolve independently of Spring AI releases.
- [Spring AI: MCP integration](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html)
  Java integration and supported client/server arrangements. Use when mapping protocol concepts to Spring components.
- [Spring AI: Retrieval Augmented Generation](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html)
  Primary source for retrieving documents into model context and advisor integration. Use for lesson 0003 and the retrieval implementation.
- [Spring AI: PGvector](https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html)
  Vector store configuration and metadata filtering. Use after a manually inspectable retrieval baseline exists.
- [Spring AI: MCP Server Boot Starter](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html)
  Server setup and security boundaries. Use for transport selection and the authentication milestone; network transport does not automatically supply authorization.

### First request: implementation sources

- [Spring AI: Getting Started](https://docs.spring.io/spring-ai/reference/getting-started.html)
  Compatibility matrix and BOM management. Use for the pinned session 4 practice POM.
- [Spring Boot: System Requirements](https://docs.spring.io/spring-boot/system-requirements.html)
  Java and Maven compatibility for Boot 4.1.2. Use to check the Java 25 setup.
- [Spring AI: ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
  Builder injection, message construction, and ChatResponse access. Recommended primary reading for session 4.
- [Spring AI: OpenAI Chat](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)
  Starter, model selection, API-key binding, retry configuration, and model-specific options. Use for session 4; do not assume parameter support transfers between models.
- [Spring AI: Response Metadata](https://docs.spring.io/spring-ai/reference/api/usage-handling.html)
  Reported usage and response metadata. Use to inspect one response rather than make another request to obtain counts.
- [OpenAI: Developer Quickstart](https://developers.openai.com/api/docs/quickstart)
  Official API setup and environment-based credentials. No account access or entitlement was verified while preparing the lesson.
- [OpenAI: Chat Completions](https://developers.openai.com/api/reference/resources/chat/subresources/completions/methods/create)
  Provider endpoint and model-dependent parameters behind the lesson's Spring AI integration; also notes OpenAI's Responses recommendation for new direct API projects.
- [OpenAI: Model Catalog](https://developers.openai.com/api/docs/models)
  Check a model's supported endpoint and parameters, then select an exact ID available to the learner's API project. Session 4 leaves the model explicit via OPENAI_MODEL rather than guessing account access.
- [Spring Boot: Running with Maven](https://docs.spring.io/spring-boot/maven-plugin/run.html)
  Launch the isolated practice project using spring-boot:run.

## Wisdom (Communities)

- [Spring AI GitHub Discussions](https://github.com/spring-projects/spring-ai/discussions)
  Project community for concrete design questions and minimal reproductions. Use after forming an explanation or reproducing a problem locally; check current discussion categories before posting.

## Gaps

- Current session 4 route: Gemini Developer API after an OpenAI billing obstacle. Exact model, free-tier eligibility, and API access remain to be checked locally; credentials must not be shared in chat.
- Add identity-provider and cloud documentation after choosing a deployment target.
- No model-provider account, API key, paid subscription, or cloud deployment is needed for lessons 0001-0003.

## Gemini route (checked 2026-11-11)

- [Spring AI: Google GenAI Chat](https://docs.spring.io/spring-ai/reference/api/chat/google-genai-chat.html)
  Starter and Gemini Developer API key/model properties; distinguish this route from Vertex AI authentication.
- [Gemini API billing](https://ai.google.dev/gemini-api/docs/billing)
  Free-tier eligibility, limited model access, quotas, and the separate upgrade to paid billing. Check the learner's actual project in AI Studio.
- [AI Studio API keys](https://aistudio.google.com/api-keys)
  Local credential setup; never share the key with the tutor or commit it to the repository.

## Assistant consumes MCP

- [Spring AI: MCP Client Boot Starter](https://docs.spring.io/spring-ai/reference/2.0/api/mcp/mcp-client-boot-starter-docs.html)
  STDIO client configuration and tool callback registration for Lesson 7.
- [Spring AI: Tool Calling](https://docs.spring.io/spring-ai/reference/2.0/api/tools.html)
  Tool definitions, model requests, and application execution.
- [Gemini API: Function calling](https://ai.google.dev/gemini-api/docs/function-calling)
  The provider-side request and response sequence used in Lesson 7.
