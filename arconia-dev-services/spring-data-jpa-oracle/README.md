# Oracle Dev Service with Spring Data JPA

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [Oracle Database](https://docs.arconia.io/arconia/latest/dev-services/oracle/) with Spring Data JPA. The details of each book are stored in a column of the native [JSON type](https://docs.oracle.com/en/database/oracle/oracle-database/26/adjsn/json-data-type.html) of Oracle Database, which Hibernate maps to a Java record.

When running the application in dev mode or in the tests, Arconia starts Oracle Database using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-oracle` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up an [Oracle Database](https://docs.arconia.io/arconia/latest/dev-services/oracle/) server using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information). The image is larger than those of the other databases, so the first run takes longer.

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

Find the books of a genre. The query looks inside the JSON document with `JSON_EXISTS`:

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

The tests run against an Oracle Database container of their own, started by the Dev Service.
