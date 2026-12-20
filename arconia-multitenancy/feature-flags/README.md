# Arconia Multitenancy - Feature Flags

Application that demonstrates the use of [Arconia Multitenancy](https://docs.arconia.io/arconia/latest/multitenancy/) together with [Arconia OpenFeature](https://docs.arconia.io/arconia/latest/openfeature/) to turn features on for some tenants only. The tenant of each HTTP request is resolved from the `X-TenantId` header, and Arconia adds it to the evaluation context of every feature flag as the `tenantId` attribute, with no code needed. The flags are defined in the configuration of the application with the [Configuration Properties provider](https://docs.arconia.io/arconia/latest/openfeature/properties-provider/), and their `tenant-id` condition lists the tenants they're on for.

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

## Calling the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

The flags are defined in `src/main/resources/application.yml`, under `arconia.openfeature.flags`.

The `banner-text` flag is on for the _acme_ and _zeppelin_ tenants, which get the text of the flag. The other tenants get the default text from the code:

```shell
http :8080/banner X-TenantId:zeppelin
http :8080/banner X-TenantId:pixie
```

The recommendations are guarded by the `recommendations` flag, which is only on for the _acme_ tenant. The other tenants get a `404 Not Found`, as if the feature didn't exist:

```shell
http :8080/books/recommendations X-TenantId:acme
http :8080/books/recommendations X-TenantId:zeppelin
```

You can check which tenant a request is resolved to:

```shell
http :8080/tenant X-TenantId:acme
```

The same works with any OpenFeature provider. With the [Unleash provider](https://docs.arconia.io/arconia/latest/openfeature/unleash-provider/), for example, the tenant becomes the `tenantId` property of the Unleash context, which you can use in the constraints of your flags.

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
build/native/nativeCompile/multitenancy-feature-flags
```

The application will be accessible at http://localhost:8080, and you can call it as described above.
