# Neo4j Dev Service with Spring Data Neo4j

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [Neo4j](https://docs.arconia.io/arconia/latest/dev-services/neo4j/) with Spring Data Neo4j. The books and their readers are stored as a graph, which makes it easy to recommend a book based on what other readers read.

When running the application in dev mode or in the tests, Arconia starts Neo4j using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-neo4j` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [Neo4j](https://docs.arconia.io/arconia/latest/dev-services/neo4j/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Add some books:

```shell
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien"
http POST :8080/books title="Northern Lights" author="Philip Pullman"
http POST :8080/books title="The Subtle Knife" author="Philip Pullman"
```

Then record which ones each reader has read:

```shell
http POST :8080/readers/isabella/books title="The Hobbit"
http POST :8080/readers/bjorn/books title="The Hobbit"
http POST :8080/readers/bjorn/books title="Northern Lights"
http POST :8080/readers/bjorn/books title="The Subtle Knife"
http POST :8080/readers/daniel/books title="The Hobbit"
http POST :8080/readers/daniel/books title="The Subtle Knife"
```

Get the recommendations for `isabella`. They are the books read by those who also read The Hobbit, starting from the most popular:

```shell
http :8080/readers/isabella/recommendations
```

```json
[
    {
        "author": "Philip Pullman",
        "title": "The Subtle Knife"
    },
    {
        "author": "Philip Pullman",
        "title": "Northern Lights"
    }
]
```

The query in `BookRepository` follows the relationships of the graph, from one reader to the others.

### Exploring the graph

The application logs show the URL of Neo4j Browser. Leave the password empty and select _Connect_:

```log
... Dev Service 'neo4j' links: Neo4j Browser: http://localhost:<port>/browser/
```

Run this query to see all the books and readers:

```cypher
MATCH (reader:Reader)-[read:READ]->(book:Book) RETURN reader, read, book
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

The tests run against a Neo4j container of their own, started by the Dev Service.
