# Quick Start

A bookshop application that takes you through the main features of [Arconia](https://docs.arconia.io/arconia/latest/), starting from a project generated on [start.spring.io](https://start.spring.io) with Spring Web, Spring Data JDBC, Flyway, PostgreSQL, and Spring Boot DevTools. On top of that, it uses:

* [Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) and [Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/), started when you run the application or its tests;
* the [Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/), with a welcome page, the configuration of the application, its logs, and its Dev Services;
* [OpenTelemetry](https://docs.arconia.io/arconia/latest/opentelemetry/) for logs, metrics, and traces, following the [OpenTelemetry Semantic Conventions](https://docs.arconia.io/arconia/latest/observability/semantic-conventions/opentelemetry/), including the database queries;
* the `dev` and `test` [profiles](https://docs.arconia.io/arconia/latest/core-features/profiles/), activated for you: in dev mode, the application exposes all the [Spring Boot Actuator](https://docs.spring.io/spring-boot/reference/actuator/index.html) endpoints and loads a few sample books, and in the tests, it logs the web requests and the SQL statements.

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

Under the hood, Arconia starts a [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) database and a [Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/) observability platform using Testcontainers, and connects the application to them.

The application will be accessible at http://localhost:8080, and the Dev UI at http://localhost:8080/a/dev. You can find the link to Grafana in the application logs, or on the Dev Services page of the Dev UI.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

List the books, including the sample ones loaded in dev mode:

```shell
http :8080/books
```

Add a book:

```shell
http :8080/books title="The Decameron" author="Giovanni Boccaccio"
```

Get a book by its ID:

```shell
http :8080/books/1
```

A book that doesn't exist results in a `404 Not Found`.

In dev mode, all the Actuator endpoints are exposed, while in production only `health` is:

```shell
http :8080/actuator
```

Then, open Grafana and look at the HTTP Server dashboard, or follow a request in Tempo, from the HTTP call to the SQL query.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests run against a PostgreSQL container started by the Dev Service: both `BookshopApplicationTests`, a full integration test, and `BookRepositoryTests`, a `@DataJdbcTest` slice. The Grafana LGTM Dev Service doesn't start in the tests, since the Arconia OpenTelemetry starter for testing turns off the export of telemetry.
