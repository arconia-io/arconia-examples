# MongoDB Atlas Dev Service with Vector Search

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [MongoDB Atlas](https://docs.arconia.io/arconia/latest/dev-services/mongodb-atlas/) with Spring Data MongoDB and Spring AI. The books are searched by meaning with [Vector Search](https://www.mongodb.com/docs/atlas/atlas-vector-search/vector-search-overview/), which MongoDB Atlas adds to MongoDB. An embedding model turns the description of each book into a vector.

When running the application in dev mode or in the tests, Arconia starts MongoDB Atlas using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-mongodb-atlas` dependency to your project.

## Pre-requisites

* Java 25
* Podman/Docker

## Ollama

The models run on [Ollama](https://ollama.com). If Ollama is already running on your machine, the application uses it. Otherwise, the [Ollama Dev Service](https://docs.arconia.io/arconia/latest/dev-services/ollama/) starts it in a container. Either way, the models the application needs are downloaded at startup when they are missing, so the first run takes longer.

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

Under the hood, the Arconia framework will automatically spin up a [MongoDB Atlas](https://docs.arconia.io/arconia/latest/dev-services/mongodb-atlas/) database, and [Ollama](https://docs.arconia.io/arconia/latest/dev-services/ollama/) if needed, using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add a book:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien" \
  description="A dragon guards a treasure inside a mountain"
```

List the books, or get one by its ID:

```shell
http :8080/books
http :8080/books/{id}
```

A book that doesn't exist results in a `404 Not Found`, and a book without a title in a `400 Bad Request`.

Add another one:

```shell
http POST :8080/books title="Moby-Dick" author="Herman Melville" \
  description="A captain sails the ocean to hunt a white whale"
```

Search the books by meaning. The best match comes first, even though its description has no word in common with the query:

```shell
http :8080/books/search query=="adventures at sea"
```

The search index is updated shortly after the data, so a new book can take a few seconds to show up.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests run against a MongoDB Atlas container of their own, started by the Dev Service. They use the embedding model too.
