# Arconia OpenFeature - Multiple Providers

Application that demonstrates the use of [Arconia OpenFeature](https://docs.arconia.io/arconia/latest/openfeature/) with two providers chained together: the [Unleash provider](https://docs.arconia.io/arconia/latest/openfeature/unleash-provider/) and the [Configuration Properties provider](https://docs.arconia.io/arconia/latest/openfeature/properties-provider/). A flag gets its value from the first provider that knows it, and Unleash comes first. That's handy to manage most flags in Unleash while keeping a few of them in the configuration of the application.

The order of the providers is set with the `arconia.openfeature.provider` property, in `src/main/resources/application.yml`:

```yaml
arconia:
  openfeature:
    provider: unleash, properties
```

When running the application in dev mode or in the tests, the [Arconia Dev Service for Unleash](https://docs.arconia.io/arconia/latest/dev-services/unleash/) starts Unleash using Testcontainers, creates the feature flags from `src/main/resources/unleash.json`, and connects the application to it.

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

Under the hood, the Arconia framework will automatically spin up [Unleash](https://docs.arconia.io/arconia/latest/dev-services/unleash/) using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

The `banner-text` flag is defined both in Unleash and in the properties. Unleash comes first, so the banner text comes from Unleash:

```shell
http :8080/banner
```

The `books-page-size` flag is only defined in the properties. Unleash doesn't know it, so its value comes from the properties:

```shell
http :8080/books
```

The recommendations are guarded by the `recommendations` flag, which is on in Unleash:

```shell
http :8080/books/recommendations
```

The `audiobooks` flag is on in the properties, but off in Unleash. Unleash comes first, so the feature is off, and you get a `404 Not Found`:

```shell
http :8080/books/audiobooks
```

The previews are guarded by the `previews` flag, which has a constraint in Unleash: it's only on for the `dk` and `it` regions. The region of the request is added to the evaluation context by the `@FeatureGate` annotation:

```shell
http :8080/books/9780547928227/preview region==dk
http :8080/books/9780547928227/preview region==se
```

The order of the providers decides which value wins. Start the application with the properties first, and they override Unleash: the audiobooks are on, and the banner text comes from the properties:

```shell
./gradlew bootRun --args='--arconia.openfeature.provider=properties,unleash'
```

The state of each provider is part of the health of the application. If Unleash can't be reached when the application starts, the properties still serve their flags:

```shell
http :8080/actuator/health/openfeature
```

While the application runs in dev mode, the [Arconia Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/) at http://localhost:8080/a/dev shows the state of each provider in the OpenFeature module, with a page for the flags received from Unleash and one for the flags defined in the properties.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

## Running as a native executable

The application can be compiled to a native executable with [GraalVM](https://www.graalvm.org). With GraalVM 25 as your Java installation, build the executable as follows:

```shell
./gradlew nativeCompile
```

Dev Services are only there in dev mode and in the tests, so start Unleash, with the same flags, using the Compose file in the project:

```shell
podman compose up -d
```

Then run the executable. It connects to Unleash at http://localhost:4242/api, the default URL of the provider:

```shell
build/native/nativeCompile/openfeature-multi-provider
```

The application will be accessible at http://localhost:8080, and you can call it as described above. When you're done, stop Unleash:

```shell
podman compose down
```
