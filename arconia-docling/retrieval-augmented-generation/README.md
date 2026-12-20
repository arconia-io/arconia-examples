# Arconia Docling - Retrieval Augmented Generation

Application that demonstrates the use of the [Docling Document Reader](https://docs.arconia.io/arconia/latest/docling/document-reader/) to answer questions about a PDF file with Retrieval Augmented Generation (RAG) and Spring AI. At startup, the reader converts the document with [Docling](https://docling-project.github.io/docling) and splits it into chunks, which are stored in a vector store. For each question, the most relevant chunks are passed to the chat model.

When running the application in dev mode, [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) start everything it needs: Docling, PostgreSQL as the vector store, Grafana LGTM for the telemetry, and Ollama for the models.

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

Under the hood, the Arconia framework will automatically spin up [Docling](https://docs.arconia.io/arconia/latest/dev-services/docling/), [Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/), [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/), and [Ollama](https://docs.arconia.io/arconia/latest/dev-services/ollama/) if needed, using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Ask a question about `src/main/resources/documents/story.pdf`, the document ingested at startup:

```shell
http :8080/chat question=="What's Iorek's dream?"
```

The answer comes from the document, and is similar to the following:

```text
Iorek dreams of one day going on an adventure around the North Pole and seeing the Northern Lights.
```

## Accessing Grafana

The application logs show the URL of Grafana. Open a trace of the `/chat` endpoint to see the retrieval of the documents and the call to the chat model.

```log
... Dev Service 'lgtm' links: Grafana: http://localhost:<port>
```

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests check that the document is ingested and can be retrieved. They don't call the chat model.
