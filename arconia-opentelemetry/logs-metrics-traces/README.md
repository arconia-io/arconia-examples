# Arconia OpenTelemetry - Logs, Metrics, and Traces

Application that demonstrates how [Arconia OpenTelemetry](https://docs.arconia.io/arconia/latest/opentelemetry/) lets you use the Micrometer and OpenTelemetry APIs in the same Spring Boot application, and exports all the resulting logs, metrics, and traces via OpenTelemetry. All you need to do is to add the `arconia-opentelemetry-spring-boot-starter` dependency to your project.

The application processes book orders. Each step is [instrumented](https://docs.arconia.io/arconia/latest/opentelemetry/instrumentation/) in a different way:

| Class | API | Telemetry |
|---|---|---|
| `OrderService` | Micrometer `Observation` | The `place order` span and the `bookshop.order` timer |
| `OrderService` | Micrometer `MeterRegistry` | The `bookshop.books.sold` counter |
| `Warehouse` | OpenTelemetry `Tracer` | The `pack order` span |
| `Warehouse` | OpenTelemetry `Meter` | The `bookshop.books.missing` counter |
| `Courier` | Micrometer `@Observed` | The `collect order` span and the `bookshop.collection` timer |

`Warehouse` gets its `Tracer` and `Meter` from the `OpenTelemetry` bean that Arconia configures, passing its own class name as the [instrumentation scope](https://opentelemetry.io/docs/concepts/instrumentation-scope/).

The spans end up in the same trace, whichever API they come from: `pack order` and `collect order` are both children of `place order`. The logs are written with SLF4J as usual, and linked to the trace.

The `@Observed` annotation needs the `spring-boot-starter-aspectj` dependency, and the `management.observations.annotations.enabled` property set to `true`.

In dev mode, the [Grafana LGTM Dev Service](https://docs.arconia.io/arconia/latest/dev-services/lgtm/) starts a complete observability platform, and the telemetry is exported to it.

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

Under the hood, the Arconia framework will automatically spin up [Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/) using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Place an order:

```shell
http POST :8080/orders isbn=9780547928227 quantity:=2
```

Then place one for more copies than there are in stock, which fails with a `409 Conflict`:

```shell
http POST :8080/orders isbn=9780140275360 quantity:=50
```

## Exploring the telemetry

The application logs show the URL of Grafana. You can also open it from the [Arconia Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/) at http://localhost:8080/a/dev.

```log
... Dev Service 'lgtm' links: Grafana: http://localhost:<port>
```

In the Explore page of Grafana:

* **Traces**: select the Tempo data source and open the trace of the first order. The `place order` span (Micrometer) contains `pack order` (OpenTelemetry) and `collect order` (Micrometer). In the trace of the second order, `place order` and `pack order` are marked as failed, and there's no `collect order`.
* **Metrics**: select the Prometheus data source and search for the metrics starting with `bookshop`. You'll find the ones recorded with Micrometer next to `bookshop_books_missing_total`, recorded with OpenTelemetry.
* **Logs**: select the Loki data source, or go from a trace to its logs.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The telemetry isn't exported in the tests, thanks to the `arconia-opentelemetry-spring-boot-starter-test` dependency. The tests read the Micrometer metrics from the `MeterRegistry` instead.
