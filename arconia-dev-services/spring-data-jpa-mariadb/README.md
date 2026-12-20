# MariaDB Dev Service with Spring Data JPA

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [MariaDB](https://docs.arconia.io/arconia/latest/dev-services/mariadb/) with Spring Data JPA. The books are stored in a [system-versioned table](https://mariadb.com/docs/server/reference/sql-structure/temporal-tables/system-versioned-tables), so MariaDB keeps the history of their prices with no code in the application.

When running the application in dev mode or in the tests, Arconia starts MariaDB using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-mariadb` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [MariaDB](https://docs.arconia.io/arconia/latest/dev-services/mariadb/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add a book:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien" price:=20.00
```

List the books, or get one by its ID:

```shell
http :8080/books
http :8080/books/1
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Change the price of the book, which is a regular JPA update:

```shell
http PUT :8080/books/1/price price:=15.00
```

Then get all the prices the book has had, and when each of them was valid:

```shell
http :8080/books/1/prices
```

```json
[
    {
        "price": 20.0,
        "validFrom": "2026-12-20T10:00:00.123456",
        "validUntil": "2026-12-20T10:05:00.654321"
    },
    {
        "price": 15.0,
        "validFrom": "2026-12-20T10:05:00.654321",
        "validUntil": null
    }
]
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

The tests run against a MariaDB container of their own, started by the Dev Service.
