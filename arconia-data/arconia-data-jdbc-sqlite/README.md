# Arconia Data JDBC SQLite

Application that demonstrates the use of [Arconia Data JDBC SQLite](https://docs.arconia.io/arconia/latest/data/jdbc-sqlite/) to store data in [SQLite](https://www.sqlite.org) with Spring Data JDBC. SQLite runs inside the application process and keeps the data in a single file, so there's no database server to install or start. All you need to do is to add the `arconia-data-jdbc-sqlite-spring-boot-starter` dependency to your project, which brings Spring Data JDBC, the SQLite JDBC driver, and the SQLite dialect.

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

Start by creating a book using the [httpie](https://httpie.io/) command line tool:

```shell
http POST :8080/books title="The Hitchhiker's Guide to the Galaxy"
```

You can then retrieve the list of books:

```shell
http GET :8080/books
```

You can also retrieve a specific book by its ID:

```shell
http GET :8080/books/1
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

The `arconia-data-jdbc-sqlite-spring-boot-starter-test` dependency gives each test class a temporary database of its own, so the tests need no database setup and never touch the `books.db` file of the application.
