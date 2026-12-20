# Arconia Multitenancy - Tenant Details from Properties

Application that demonstrates the use of [Arconia Multitenancy](https://docs.arconia.io/arconia/latest/multitenancy/) with the tenants [defined in the configuration](https://docs.arconia.io/arconia/latest/multitenancy/tenant-details/) of the application. Each tenant has attributes, which the application uses to return the shop of the tenant. Requests for an unknown or disabled tenant are rejected before they reach the application code.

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

The tenants are defined in `src/main/resources/application.yml`, under `arconia.multitenancy.details.tenants`.

Get the shop of the _dukes_ tenant, and then the one of the _beans_ tenant:

```shell
http :8080/shop X-TenantId:dukes
http :8080/shop X-TenantId:beans
```

```json
{
    "currency": "EUR",
    "name": "Dukes Books",
    "tenant": "dukes"
}
```

The _pixie_ tenant is registered, but disabled. The request is rejected with a `400 Bad Request`, with the same message as for a tenant that doesn't exist, so that callers can't find out which tenants there are:

```shell
http :8080/shop X-TenantId:pixie
http :8080/shop X-TenantId:unknown
```

A request is also rejected when its tenant identifier is missing or isn't valid. By default, identifiers can only contain letters, digits, dashes, and underscores:

```shell
http :8080/shop
http :8080/shop X-TenantId:ban@na
```

### Inspecting the tenants

The `tenants` actuator endpoint lists the tenants:

```shell
http :8080/actuator/tenants
```

It also shows the details of each tenant. Since attributes can hold sensitive information, you only get their names:

```shell
http :8080/actuator/tenants/pixie
```

```json
{
    "attributeNames": [
        "currency",
        "name"
    ],
    "enabled": false,
    "identifier": "pixie"
}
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
