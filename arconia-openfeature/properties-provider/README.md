# Arconia OpenFeature - Properties Provider

Application that demonstrates the use of [Arconia OpenFeature](https://docs.arconia.io/arconia/latest/openfeature/) with the [Configuration Properties provider](https://docs.arconia.io/arconia/latest/openfeature/properties-provider/). The feature flags are defined in the configuration of the application, so there's no service to install or start. Your code evaluates them through the standard OpenFeature API, or guards a feature with the `@FeatureGate` annotation. All you need to do is to add the `arconia-openfeature-spring-boot-starter` and `arconia-openfeature-provider-properties` dependencies to your project.

## Pre-requisites

* Java 25

## Running the application

Run the application as follows:

```shell
./gradlew bootRun
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia dev
```

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

The flags are defined in `src/main/resources/application.yml`, under `arconia.openfeature.flags`.

The banner text comes from the `banner-text` flag, which carries a value:

```shell
http :8080/banner
```

The number of books in the list comes from the `books-page-size` flag:

```shell
http :8080/books
```

The recommendations are guarded by the `recommendations` flag, which is on:

```shell
http :8080/books/recommendations
```

The audiobooks are guarded by the `audiobooks` flag, which is off. You get a `404 Not Found`, as if the feature didn't exist:

```shell
http :8080/books/audiobooks
```

The previews are guarded by the `previews` flag, which is only on for the `dk` and `it` regions. The region of the request is added to the evaluation context by the `@FeatureGate` annotation:

```shell
http :8080/books/9780547928227/preview region==dk
http :8080/books/9780547928227/preview region==se
```

The flags are regular configuration properties, so you can override them from any property source of Spring Boot. For example, turn the audiobooks on with an environment variable when you start the application, and call the endpoint again:

```shell
ARCONIA_OPENFEATURE_FLAGS_AUDIOBOOKS_ENABLED=true ./gradlew bootRun
```

The state of the provider is part of the health of the application:

```shell
http :8080/actuator/health/openfeature
```

While the application runs in dev mode, the [Arconia Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/) at http://localhost:8080/a/dev lists the flags defined in the configuration, with their values and conditions, in the OpenFeature module.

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

Then run it:

```shell
build/native/nativeCompile/openfeature-properties-provider
```

The application will be accessible at http://localhost:8080, and you can call it as described above.
