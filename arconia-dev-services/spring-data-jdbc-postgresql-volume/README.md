# PostgreSQL Dev Service with a Volume

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) with Spring Data JDBC. The database keeps its data in a folder on your machine, so the data is still there when you restart the application.

When running the application in dev mode or in the tests, Arconia starts PostgreSQL using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-postgresql` dependency to your project.

## Pre-requisites

* Java 25
* Podman/Docker

## How it works

By default, a Dev Service starts with an empty database. This application mounts the `data` folder of the project as a volume, in `src/main/resources/application-dev.yml`:

```yaml
arconia:
  dev:
    services:
      postgresql:
        environment:
          PGDATA: "/var/lib/postgresql/data/pgdata"
        volumes:
          - host-path: ./data
            container-path: /var/lib/postgresql/data
```

Arconia activates the `dev` [profile](https://docs.arconia.io/arconia/latest/core-features/profiles/) in dev mode only, so the tests don't use the volume and always start from an empty database.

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
http POST :8080/books title="The Hobbit" author="J.R.R. Tolkien"
```

Stop the application and start it again. The logs show that the book is still there:

```log
... Books in the database at startup: 1
```

```shell
http :8080/books
```

To start from scratch, stop the application and delete the `data` folder.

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
