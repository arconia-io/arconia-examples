# MySQL Dev Service with Spring Data JPA

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [MySQL](https://docs.arconia.io/arconia/latest/dev-services/mysql/) with Spring Data JPA. The books are searched with the [full-text search](https://dev.mysql.com/doc/refman/en/fulltext-search.html) of MySQL.

When running the application in dev mode or in the tests, Arconia starts MySQL using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-mysql` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [MySQL](https://docs.arconia.io/arconia/latest/dev-services/mysql/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add a book:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien" \
  description="Bilbo joins thirteen dwarves to win back a treasure from a dragon"
```

List the books, or get one by its ID:

```shell
http :8080/books
http :8080/books/1
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Search the books by title and description. MySQL sorts the results by relevance:

```shell
http :8080/books/search query=="dragon treasure"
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

The tests run against a MySQL container of their own, started by the Dev Service.
