# LLDAP Dev Service with Spring Security LDAP

Application that demonstrates the use of [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for [LLDAP](https://docs.arconia.io/arconia/latest/dev-services/lldap/) with Spring Security LDAP. The staff of a bookshop log in with their LDAP user, and the groups they are in decide what they can do.

When running the application in dev mode or in the tests, Arconia starts LLDAP using Testcontainers and connects the application to it. All you need to do is to add the `arconia-dev-services-lldap` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up an [LLDAP](https://docs.arconia.io/arconia/latest/dev-services/lldap/) server using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

The Dev Service creates two users in LLDAP. Each group of a user becomes a role in Spring Security:

| Username | Password | Groups |
|---|---|---|
| `isabella` | `isabella` | `admin`, `user` |
| `bjorn` | `bjorn` | `user` |

Anyone can browse the books:

```shell
http :8080/books
```

Checking the stock requires a login, so this request results in a `401 Unauthorized`:

```shell
http :8080/books/9780547928227/stock
```

Log in as `bjorn`, who has the `USER` role:

```shell
http -a bjorn:bjorn :8080/books/9780547928227/stock
```

Only admins can change the price of a book. For `bjorn`, the result is a `403 Forbidden`:

```shell
http -a bjorn:bjorn PUT :8080/books/9780547928227/price price:=9.99
```

It works for `isabella`, who has the `ADMIN` role:

```shell
http -a isabella:isabella PUT :8080/books/9780547928227/price price:=9.99
```

The access rules and the LDAP authentication are configured in `SecurityConfiguration`.

### Managing the users

The application logs show the URL of the LLDAP console. Log in with username `arconia` and password `arconia`:

```log
... Dev Service 'lldap' links: LLDAP Console: http://localhost:<port>
```

For example, add `bjorn` to the `admin` group, and try to change the price again. It works right away, since the groups are read from LLDAP at each request.

To start with other users, [configure them](https://docs.arconia.io/arconia/latest/dev-services/lldap/#_customizing_users_and_groups) with the `arconia.dev.services.lldap.users` property.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests run against an LLDAP container of their own, started by the Dev Service, and log in with the same users.
