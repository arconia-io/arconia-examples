# Artemis Dev Service with Spring JMS

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [ActiveMQ Artemis](https://docs.arconia.io/arconia/latest/dev-services/artemis/) with Spring JMS. A library lends books, and reminds its readers to return them. Each reminder is sent when the book is borrowed, and the broker only delivers it when the loan is due.

When running the application in dev mode or in the tests, Arconia starts ActiveMQ Artemis using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-artemis` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up an [ActiveMQ Artemis](https://docs.arconia.io/arconia/latest/dev-services/artemis/) broker using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Borrow a book:

```shell
http POST :8080/loans book="The Hobbit" reader=isabella
```

The response shows when the loan is due, which is after 30 seconds. Until then, there are no reminders:

```shell
http :8080/reminders
```

Try again after that. The reminder is there, and in the application logs too:

```log
... Reminding isabella to return 'The Hobbit'
```

The application schedules nothing itself, so a reminder isn't lost if the application restarts in the meantime. To change the duration of the loans, set the `library.loan-time` property in `src/main/resources/application.yml`.

### Accessing the management console

The application logs show the URL of the Artemis Management Console. Log in with username `arconia` and password `arconia`:

```log
... Dev Service 'artemis' links: Artemis Management Console: http://localhost:<port>/console
```

For other ways to use a message broker, see the examples with [RabbitMQ](../spring-rabbitmq) and [Kafka](../spring-kafka).

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests run against an ActiveMQ Artemis container of their own, started by the Dev Service. There, a loan only lasts a few seconds.
