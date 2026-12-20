# Floci AWS Dev Service with Spring Cloud AWS

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [Floci](https://docs.arconia.io/arconia/latest/dev-services/floci-aws/) with Spring Cloud AWS. Floci emulates AWS on your machine, so you need no AWS account. The application uses DynamoDB to store books, SQS to send and receive events, and S3 to store objects.

When running the application in dev mode or in the tests, Arconia starts Floci using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-floci-aws` dependency to your project.

## Pre-requisites

* Java 25
* Podman/Docker

## AWS resources

Floci runs the `src/main/resources/floci/init.sh` script before the application starts, to create the DynamoDB table, the SQS queue, and the S3 bucket. The script is set in `src/main/resources/application.yml`:

```yaml
arconia:
  dev:
    services:
      floci-aws:
        init-script-paths:
          - floci/init.sh
```

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

Under the hood, the Arconia framework will automatically spin up a [Floci](https://docs.arconia.io/arconia/latest/dev-services/floci-aws/) instance using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

### DynamoDB

Create a book, and get it by the ID in the response:

```shell
http POST :8080/books title="The Golden Compass"
http :8080/books/{id}
```

List all the books:

```shell
http :8080/books
```

### SQS

Send a reading to the `dust-readings` queue:

```shell
http POST :8080/dust-readings event=dust.surge location=svalbard observer=lord_asriel
```

The `DustReadingListener` receives the message and logs it. You can also list the readings received so far:

```shell
http :8080/dust-readings
```

### S3

Store a scroll in the `magisterium-archives` bucket:

```shell
http POST :8080/scrolls name=panserbjorn-dust content="Panserbjørne armor gathers Dust."
```

Get the scroll by its name, or list the names of all the scrolls:

```shell
http :8080/scrolls/panserbjorn-dust
http :8080/scrolls
```

### Floci UI

The application logs show the URL of the Floci UI, where you can browse the AWS resources:

```log
... Dev Service 'floci-aws' links: Floci UI: http://localhost:<port>/_floci/ui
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

The tests run against a Floci container of their own, started by the Dev Service.
