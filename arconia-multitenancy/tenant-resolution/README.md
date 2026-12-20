# Arconia Multitenancy - Tenant Resolution

Application that demonstrates the use of [Arconia Multitenancy](https://docs.arconia.io/arconia/latest/multitenancy/) to [find out which tenant](https://docs.arconia.io/arconia/latest/multitenancy/tenant-resolution/) an HTTP request belongs to, from its subdomain, a header, or a cookie. The rest of the application gets the current tenant from a controller argument or from the tenant context, whichever way it was resolved.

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

The places to look for the tenant are set in `src/main/resources/application.yml`, in the order they are tried:

```yaml
arconia:
  multitenancy:
    resolution:
      http:
        resolution-mode: subdomain, header, cookie
        subdomain:
          pattern: "{tenant}.localhost"
```

With a header:

```shell
http :8080/books X-TenantId:dukes
http :8080/books X-TenantId:beans
```

With a cookie:

```shell
http :8080/books Cookie:TENANT-ID=dukes
```

With a subdomain. Most browsers know that `dukes.localhost` is your own machine, so you can open http://dukes.localhost:8080/books. On the command line, set the host yourself:

```shell
http :8080/books Host:dukes.localhost
```

You can check which tenant a request is resolved to. The subdomain comes first, so this request belongs to _dukes_:

```shell
http :8080/tenant Host:dukes.localhost X-TenantId:beans
```

A request with no tenant gets a `400 Bad Request`:

```shell
http :8080/books
```

This application accepts any tenant with a valid identifier. To only accept the tenants you know, see the examples with [properties](../tenant-details-properties) and with a [database](../tenant-details-jdbc).

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```
