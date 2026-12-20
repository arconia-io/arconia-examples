# MongoDB Dev Service with Spring Data MongoDB

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [MongoDB](https://docs.arconia.io/arconia/latest/dev-services/mongodb/) with Spring Data MongoDB. The reviews of a book are stored inside its document, and an [aggregation pipeline](https://www.mongodb.com/docs/manual/core/aggregation-pipeline/) computes the top-rated books.

When running the application in dev mode or in the tests, Arconia starts MongoDB using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-mongodb` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [MongoDB](https://docs.arconia.io/arconia/latest/dev-services/mongodb/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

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
http :8080/books/{id}
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Review the book, with a rating from 1 to 5:

```shell
http POST :8080/books/{id}/reviews reader=isabella rating:=5 comment="Couldn't put it down"
http POST :8080/books/{id}/reviews reader=bjorn rating:=4
```

Get the top-rated books:

```shell
http :8080/books/top-rated
```

```json
[
    {
        "averageRating": 4.5,
        "reviews": 2,
        "title": "The Hobbit"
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

The tests run against a MongoDB container of their own, started by the Dev Service.
