# Arconia OpenTelemetry - Spring AI and LangSmith

Application that demonstrates the use of [Arconia OpenTelemetry](https://docs.arconia.io/arconia/latest/opentelemetry/) to export the telemetry of a Spring AI application to [LangSmith](https://www.langchain.com/langsmith), following the [LangSmith conventions](https://docs.arconia.io/arconia/latest/observability/semantic-conventions/langsmith/).

The application is the assistant of a bookshop. It uses a chat model with tools and memory, and an embedding model to search books by meaning.

## Pre-requisites

* Java 25
* Podman/Docker

## Ollama

The models run on [Ollama](https://ollama.com). If Ollama is already running on your machine, the application uses it. Otherwise, the [Ollama Dev Service](https://docs.arconia.io/arconia/latest/dev-services/ollama/) starts it in a container. Either way, the models the application needs are downloaded at startup when they are missing, so the first run takes longer.

## LangSmith

The traces are sent to the [LangSmith](https://eu.smith.langchain.com) cloud service. Create an API key there, and set it in the `LANGSMITH_API_KEY` environment variable before starting the application:

```shell
export LANGSMITH_API_KEY=<your_api_key>
```

The application sends the traces to the EU region. For another region, change the `arconia.otel.traces.exporter.otlp.endpoint` property in `src/main/resources/application.yml`.

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

Under the hood, the Arconia framework will automatically spin up [Ollama](https://docs.arconia.io/arconia/latest/dev-services/ollama/) if needed, using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Ask which books by an author the bookshop sells. The chat model calls a tool to find out:

```shell
http :8080/chat question=="Which books by Philip Pullman do you sell?" conversationId==isabella
```

Ask a follow-up question in the same conversation. The assistant remembers the previous answer:

```shell
http :8080/chat question=="How many copies are left of the first one?" conversationId==isabella
```

Search the books by meaning, which only calls the embedding model:

```shell
http :8080/books/search query=="adventures at sea"
```

## Exploring the telemetry

Open the `spring-ai-langsmith` project in LangSmith. It accepts traces only, so the export of logs and metrics is turned off.

What to look for:

* Each question is a run with the calls to the chat model nested in it, including the messages and the token usage.
* The tool calls are tool runs, with their arguments and results.
* The two questions are in the same thread, named after the conversation ID.

The inputs and outputs of the models are exported by default, as LangSmith expects. They can contain personal data, so check the [documentation](https://docs.arconia.io/arconia/latest/observability/semantic-conventions/langsmith/) to turn that off.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests use the embedding model, but don't call the chat model. The telemetry isn't exported in the tests.
