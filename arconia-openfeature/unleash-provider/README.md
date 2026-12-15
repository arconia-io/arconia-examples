# Arconia OpenFeature - Unleash Provider

Application that demonstrates the use of [Arconia OpenFeature](https://docs.arconia.io/arconia/latest/openfeature/) with the [Unleash provider](https://docs.arconia.io/arconia/latest/openfeature/unleash-provider/). The feature flags are managed in [Unleash](https://www.getunleash.io), and the provider evaluates them inside the application, so evaluating a flag never waits on the network. Your code evaluates them through the standard OpenFeature API, or guards a feature with the `@FeatureGate` annotation. All you need to do is to add the `arconia-openfeature-spring-boot-starter` and `arconia-openfeature-provider-unleash` dependencies to your project.

When running the application in dev mode or in the tests, the [Arconia Dev Service for Unleash](https://docs.arconia.io/arconia/latest/dev-services/unleash/) starts Unleash using Testcontainers, creates the feature flags from `src/main/resources/unleash.json`, and connects the application to it. In dev mode, the [Arconia Dev Service for Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/) also starts Grafana, where you can see the flags evaluated by each request.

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

Under the hood, the Arconia framework will automatically spin up [Unleash](https://docs.arconia.io/arconia/latest/dev-services/unleash/) and [Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/) using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

The banner text comes from the payload of the variant of the `banner-text` flag:

```shell
http :8080/banner
```

The number of books in the list comes from the payload of the variant of the `books-page-size` flag:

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

The previews are guarded by the `previews` flag, which has a constraint in Unleash: it's only on for the `dk` and `it` regions. The region of the request is added to the evaluation context by the `@FeatureGate` annotation, and becomes the `region` property of the Unleash context:

```shell
http :8080/books/9780547928227/preview region==dk
http :8080/books/9780547928227/preview region==se
```

Each flag evaluation is observed, following the [OpenTelemetry Semantic Conventions for feature flags](https://opentelemetry.io/docs/specs/semconv/feature-flags/feature-flags-events/), and [Arconia OpenTelemetry](https://docs.arconia.io/arconia/latest/opentelemetry/) exports the telemetry to Grafana. Open Grafana from the Dev Services page of the [Arconia Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/), go to the Explore page, select the Tempo data source, and search for the requests that evaluated the `audiobooks` flag:

```text
{ span.feature_flag.key = "audiobooks" }
```

The state of the provider is part of the health of the application:

```shell
http :8080/actuator/health/openfeature
```

While the application runs in dev mode, the [Arconia Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/) at http://localhost:8080/a/dev lists the flags received from Unleash in the OpenFeature module, and links to the Unleash UI from the Dev Services page.

To see a flag change while the application runs, open the Unleash UI from the Dev Services page, go to the `audiobooks` flag in the `Default` project, and turn it on in the `development` environment. The application picks up the change within 15 seconds, and the audiobooks are available:

```shell
http :8080/books/audiobooks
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

## Running as a native executable

The application can be compiled to a native executable with [GraalVM](https://www.graalvm.org). With GraalVM 25 as your Java installation, build the executable as follows:

```shell
./gradlew nativeCompile
```

Dev Services are only there in dev mode and in the tests, so start Unleash, with the same flags, and Grafana LGTM using the Compose file in the project:

```shell
podman compose up -d
```

Then run the executable. It connects to Unleash at http://localhost:4242/api, the default URL of the provider, and sends its telemetry to Grafana LGTM, which you can open at http://localhost:3000:

```shell
build/native/nativeCompile/openfeature-unleash-provider
```

The application will be accessible at http://localhost:8080, and you can call it as described above. When you're done, stop the services:

```shell
podman compose down
```
