# Arconia Multitenancy - Tenant Details from a Database

Application that demonstrates the use of [Arconia Multitenancy](https://docs.arconia.io/arconia/latest/multitenancy/) with the tenants [stored in a relational database](https://docs.arconia.io/arconia/latest/multitenancy/tenant-details/), so that they can change while the application runs. All you need to do is to add the `arconia-multitenancy-details-jdbc-spring-boot-starter` dependency to your project.

To define the tenants in the configuration instead, see the [example with properties](../tenant-details-properties).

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

Under the hood, the Arconia framework will automatically spin up a [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) database using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

The application registers three tenants at startup.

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

### Managing the tenants

Enable the _pixie_ tenant, and call its shop again. No restart is needed:

```shell
http PUT :8080/admin/tenants/pixie enabled:=true attributes:='{"name": "Pixie Tales", "currency": "GBP"}'
http :8080/shop X-TenantId:pixie
```

The same endpoint adds new tenants. It's excluded from the tenant resolution with the `additional-ignore-paths` property, since it manages all the tenants.

> [!WARNING]
> To keep the example simple, the endpoint isn't protected. In a real application, only let administrators use it.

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

The tests run against a PostgreSQL container of their own, started by the Dev Service.
