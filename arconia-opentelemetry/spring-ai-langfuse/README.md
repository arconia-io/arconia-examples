# Arconia OpenTelemetry - Spring AI and Langfuse

Application that demonstrates the use of [Arconia OpenTelemetry](https://docs.arconia.io/arconia/latest/opentelemetry/) to export the telemetry of a Spring AI application to [Langfuse](https://langfuse.com), following the [Langfuse conventions](https://docs.arconia.io/arconia/latest/observability/semantic-conventions/langfuse/).

The application is the assistant of a bookshop. It uses a chat model with tools and memory, and an embedding model to search books by meaning. In dev mode, the [Langfuse Dev Service](https://docs.arconia.io/arconia/latest/dev-services/langfuse/) starts Langfuse using Testcontainers, and the telemetry is exported to it.

## Pre-requisites

* Java 25
* Podman/Docker

## Ollama

The models run on [Ollama](https://ollama.com). If Ollama is already running on your machine, the application uses it. Otherwise, the [Ollama Dev Service](https://docs.arconia.io/arconia/latest/dev-services/ollama/) starts it in a container. Either way, the models the application needs are downloaded at startup when they are missing, so the first run takes longer.

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

Under the hood, the Arconia framework will automatically spin up [Langfuse](https://docs.arconia.io/arconia/latest/dev-services/langfuse/), and [Ollama](https://docs.arconia.io/arconia/latest/dev-services/ollama/) if needed, using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

Langfuse takes a bit longer to start than most services, since it runs several containers and applies its database migrations on startup.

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

The application logs show the URL of the Langfuse UI:

```log
... Dev Service 'langfuse' links: Langfuse UI: http://localhost:<port>
```

Sign in with `arconia@example.com` (email) and `password` (password), and open the `Arconia` project.

What to look for:

* Each question is an agent observation, with a generation for each call to the chat model, including the messages, the token usage, and the parameters.
* The tool calls are tool observations between the generations, with their arguments and results.
* The two questions are in the same session, named after the conversation ID.

Langfuse accepts traces only, so logs and metrics are not exported.

The inputs and outputs of the models are exported by default, as Langfuse expects. They can contain personal data, so check the [documentation](https://docs.arconia.io/arconia/latest/observability/semantic-conventions/langfuse/) to turn that off.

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
