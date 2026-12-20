# Arconia Data JDBC SQLite

Application that demonstrates the use of [Arconia Data JDBC SQLite](https://docs.arconia.io/arconia/latest/data/jdbc-sqlite/) to store data in [SQLite](https://www.sqlite.org) with Spring Data JDBC, and to search it with [FTS5](https://www.sqlite.org/fts5.html), the full-text search engine included in SQLite.

SQLite runs inside the application process and keeps the data in a single file, so there's no database server to install or start. All you need to do is to add the `arconia-data-jdbc-sqlite-spring-boot-starter` dependency to your project, which brings Spring Data JDBC, the SQLite JDBC driver, and the SQLite dialect.

## Pre-requisites

* Java 25

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

The data is stored in the `books.db` file in the project folder, and it's kept across application runs. Flyway creates the schema the first time the application starts.

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add a book:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien"
```

List the books, or get one by its ID:

```shell
http :8080/books
http :8080/books/1
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Search the books by title and author. The index is created by the second Flyway migration, and triggers keep it up to date:

```shell
http :8080/books/search query==tolkien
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

The `arconia-data-jdbc-sqlite-spring-boot-starter-test` dependency gives each test application context a temporary database of its own, so the tests need no database setup and never touch the `books.db` file of the application.
