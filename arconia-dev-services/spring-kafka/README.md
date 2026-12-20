# Kafka Dev Service with Spring for Apache Kafka

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [Kafka](https://docs.arconia.io/arconia/latest/dev-services/kafka/) with Spring for Apache Kafka. Each book sale is an event in a Kafka topic. Two consumer groups read the same events: one keeps the list of bestsellers, the other orders new copies from the publisher.

When running the application in dev mode or in the tests, Arconia starts Kafka using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-kafka` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [Kafka](https://docs.arconia.io/arconia/latest/dev-services/kafka/) broker using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Sell some books:

```shell
http POST :8080/sales isbn=9780547928227 quantity:=3
http POST :8080/sales isbn=9780140275360 quantity:=1
http POST :8080/sales isbn=9780547928227 quantity:=2
```

Get the bestsellers:

```shell
http :8080/bestsellers
```

```json
[
    {
        "copiesSold": 5,
        "isbn": "9780547928227"
    },
    {
        "copiesSold": 1,
        "isbn": "9780140275360"
    }
]
```

Get the sales for which new copies have been ordered. It's the same three events, each of them also in the application logs:

```shell
http :8080/restocked
```

### Restarting the application

Kafka keeps the events after they are read, so each consumer group decides where to read from:

* `Bestsellers` reads the topic from the start every time. The list is only in memory, and it's built again from the events.
* `Restocking` continues from where it left off, since it must not order the same copies twice.

To see the difference, change a Java class and compile it while the application runs. Spring Boot Developer Tools restarts the application, and the Kafka container keeps running:

```shell
./gradlew classes
```

Now `/bestsellers` returns the same list as before, and `/restocked` is empty.

If you stop the application instead, the Kafka container is removed with all its events.

To process each message once and then remove it, see the [example with RabbitMQ](../spring-rabbitmq).

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests run against a Kafka container of their own, started by the Dev Service.
