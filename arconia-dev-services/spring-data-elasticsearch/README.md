# Elasticsearch Dev Service with Spring Data Elasticsearch

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [Elasticsearch](https://docs.arconia.io/arconia/latest/dev-services/elasticsearch/) with Spring Data Elasticsearch. The books are found even when the search has typos, and the results are counted by genre.

When running the application in dev mode or in the tests, Arconia starts Elasticsearch using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-elasticsearch` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up an [Elasticsearch](https://docs.arconia.io/arconia/latest/dev-services/elasticsearch/) server using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add some books:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien" genre=fantasy
http POST :8080/books title="The Lord of the Rings" author="J.R.R. Tolkien" genre=fantasy
http POST :8080/books title="Letters from Father Christmas" author="J.R.R. Tolkien" genre=letters
```

Search the books by title and author. This one is found despite the typo:

```shell
http :8080/books/search query==hobit
```

The results come with the number of books found for each genre, as in the filters of an online shop:

```shell
http :8080/books/search query==tolkien
```

Choose a genre to only get its books. The count still includes the other genres:

```shell
http :8080/books/search query==tolkien genre==letters
```

```json
{
    "books": [
        {
            "author": "J.R.R. Tolkien",
            "genre": "letters",
            "id": "...",
            "title": "Letters from Father Christmas"
        }
    ],
    "genres": {
        "fantasy": 2,
        "letters": 1
    }
}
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

The tests run against an Elasticsearch container of their own, started by the Dev Service.
