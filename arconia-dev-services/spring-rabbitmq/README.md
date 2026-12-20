# RabbitMQ Dev Service with Spring AMQP

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [RabbitMQ](https://docs.arconia.io/arconia/latest/dev-services/rabbitmq/) with Spring AMQP. Book orders are accepted right away and processed later through a queue. The orders that can't be fulfilled go to a [dead-letter queue](https://www.rabbitmq.com/docs/dlx).

When running the application in dev mode or in the tests, Arconia starts RabbitMQ using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-rabbitmq` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [RabbitMQ](https://docs.arconia.io/arconia/latest/dev-services/rabbitmq/) broker using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Place an order. The response comes back right away with the `ACCEPTED` status:

```shell
http POST :8080/orders isbn=9780547928227 quantity:=3
```

Get the order by its ID. A listener has received the message from the `orders.dispatch` queue, so the status is now `DISPATCHED`:

```shell
http :8080/orders/{id}
```

Place an order for more copies than there are in stock:

```shell
http POST :8080/orders isbn=9780140275360 quantity:=50
```

This time, the listener rejects the message and RabbitMQ moves it to the `orders.rejected` queue. Another listener receives it from there, and the status becomes `REJECTED`.

The application logs show the URL of the RabbitMQ Management Console, where you can inspect the queues. Log in with username `arconia` and password `arconia`.

```log
... Dev Service 'rabbitmq' links: RabbitMQ Management Console: http://localhost:<port>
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

The tests run against a RabbitMQ container of their own, started by the Dev Service.
