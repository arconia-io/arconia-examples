# PostgreSQL Dev Service with Spring Data JDBC

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) with Spring Data JDBC. The details of each book are stored as JSON in a [JSONB](https://www.postgresql.org/docs/current/datatype-json.html) column, mapped to a Java record by two converters.

When running the application in dev mode or in the tests, Arconia starts PostgreSQL using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-postgresql` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add a book:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien" \
  details:='{"genres": ["fantasy", "adventure"], "pages": 310}'
```

List the books, or get one by its ID:

```shell
http :8080/books
http :8080/books/1
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Find the books of a genre. The query looks inside the JSON document, using a GIN index:

```shell
http :8080/books/genres/fantasy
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

The tests run against a PostgreSQL container started by the Dev Service. That includes `BookRepositoryTests`, a `@DataJdbcTest` slice that needs no additional configuration.
