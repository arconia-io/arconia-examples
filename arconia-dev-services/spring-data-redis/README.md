# Redis Dev Service with Spring Data Redis

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [Redis](https://docs.arconia.io/arconia/latest/dev-services/redis/) with Spring Data Redis. Customers reserve a book for a limited time, and Redis removes each reservation on its own when its time is up.

When running the application in dev mode or in the tests, Arconia starts Redis using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-redis` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [Redis](https://docs.arconia.io/arconia/latest/dev-services/redis/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Reserve a book:

```shell
http POST :8080/reservations book="The Hobbit" customer=isabella
```

Get the reservation by its ID, with the seconds left:

```shell
http :8080/reservations/{id}
```

```json
{
    "book": "The Hobbit",
    "customer": "isabella",
    "id": "cbca7e7f-56a4-43ef-b6ab-3a2a7a0d2b3c",
    "secondsLeft": 97
}
```

A reservation lasts two minutes, as set by the `bookshop.reservation-time` property in `src/main/resources/application.yml`. Try again after that, and you get a `404 Not Found`. You can also cancel it earlier:

```shell
http DELETE :8080/reservations/{id}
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

The tests run against a Redis container of their own, started by the Dev Service. There, a reservation only lasts a few seconds.
