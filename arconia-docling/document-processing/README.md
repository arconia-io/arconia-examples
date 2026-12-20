# Arconia Docling - Document Processing

Application that demonstrates the use of [Arconia Docling](https://docs.arconia.io/arconia/latest/docling/) to convert documents into Markdown with [Docling](https://docling-project.github.io/docling), a document processing service for generative AI. All you need to do is to add the `arconia-docling-spring-boot-starter` dependency to your project, and call Docling with the auto-configured `DoclingServeApi`.

When running the application in dev mode or in the tests, the [Docling Dev Service](https://docs.arconia.io/arconia/latest/dev-services/docling/) starts Docling using Testcontainers and connects the application to it.

## Pre-requisites

* Java 25
* Podman/Docker

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

Under the hood, the Arconia framework will automatically spin up a [Docling](https://docs.arconia.io/arconia/latest/dev-services/docling/) server using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Convert the sample PDF file located at `src/main/resources/documents/story.pdf`:

```shell
http :8080/convert/file
```

You can also convert a document from the web, such as a page of the Arconia documentation:

```shell
http :8080/convert/http url=="https://docs.arconia.io/arconia-cli/latest/index.html"
```

The state of Docling is part of the health of the application:

```shell
http :8080/actuator/health
```

## Accessing Docling

The application logs show the URL of the Docling UI, where you can try out other conversion options:

```log
... Dev Service 'docling' links: Docling UI: http://localhost:<port>/ui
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

The tests convert the sample PDF file with a Docling container of their own, started by the Dev Service.
