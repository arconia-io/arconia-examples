# PostgreSQL Dev Service with Spring Data JPA

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) with Spring Data JPA. The genres of each book are stored in an [array](https://www.postgresql.org/docs/current/arrays.html) column, which Hibernate maps to a list.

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
  genres:='["fantasy", "adventure"]'
```

List the books, or get one by its ID:

```shell
http :8080/books
http :8080/books/1
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Find the books of a genre. The query uses the `array_contains` function that Hibernate adds to JPQL:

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

The tests run against a PostgreSQL container of their own, started by the Dev Service.
