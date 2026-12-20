# Exploring and Extending the Arconia Dev UI

Application that demonstrates the [Arconia Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/), a web interface to look inside your application while you develop it. The example is a bookshop that uses several technologies, so there's a lot to explore, and it adds a page and a module card of its own.

The Dev UI is available when running the application in dev mode. All you need to do is to add the `arconia-dev` dependency to your project.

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

Under the hood, the Arconia framework will automatically spin up a [PostgreSQL](https://docs.arconia.io/arconia/latest/dev-services/postgresql/) database, a [Redis](https://docs.arconia.io/arconia/latest/dev-services/redis/) server, and a [Grafana LGTM](https://docs.arconia.io/arconia/latest/dev-services/lgtm/) observability platform using Testcontainers (see [Arconia Dev Services](https://docs.arconia.io/arconia/latest/dev-services/) for more information).

The application will be accessible at http://localhost:8080.

## Using the application

> [!NOTE]
> These examples use the [httpie](https://httpie.io) CLI to send HTTP requests.

Open the Dev UI at http://localhost:8080/a/dev. The address is also in the application logs.

### Exploring the modules

The _Modules_ page has a card for each technology the application uses, such as Spring Boot, Flyway, the cache, and Spring Data JDBC.

![The Modules page of the Dev UI, with the Bookshop card first](images/modules.png)

Here are a few things to try:

* **Cache**: get a book, and then find the `books` cache on the _Caches_ page. The card has a button to clear it.

  ```shell
  http :8080/books/9780547928227
  ```

* **Flyway**: select _Clean_ to drop the whole database schema. The Bookshop card now shows an error, since its tables are gone. Select _Migrate_ to create them again. _Clean_ is only available because `application-dev.yml` allows it in development.
* **Spring Data JDBC**: on the _Repositories_ page, open the row of `BookRepository` to see its queries.
* **Spring Boot**: the _Auto-configurations_ page explains why each one was applied or not.

### Exploring the Dev Services

The _Dev Services_ page shows the containers Arconia started, with their ports, their logs, and a link to Grafana.

![The Dev Services page, with Grafana LGTM, PostgreSQL, and Redis](images/dev-services.png)

### Changing the log level

On the _Loggers_ page, find `io.arconia.demo.Bookshop` and set its level to `DEBUG`. Open the _Logs_ console at the bottom, and get a book that isn't in the cache yet:

```shell
http :8080/books/9780142437247
```

The console shows that the book was read from the database. Get it again, and there's no new line: this time it came from the cache.

![The Loggers page, with the log console open](images/loggers.png)

### Finding the cause of an error

Open http://localhost:8080/books/9780547928227/preview in your browser. This endpoint always fails, and the error page starts from the root cause:

![The error page, with the root cause and its stack trace](images/error-page.png)

There's also a welcome page at http://localhost:8080, with the endpoints of the application.

### Exploring the rest

The _Properties_ and _Environment_ pages show the configuration and where each value comes from, and the _Dependencies_ page shows the libraries with their licenses. See the [Dev UI documentation](https://docs.arconia.io/arconia/latest/dev-ui/) for all the features.

## Extending the Dev UI

The application adds its own content to the Dev UI from `DevUiConfiguration`, with Java only and no frontend code. The API comes from this dependency, which is only needed to compile the project:

```groovy
compileOnly 'io.arconia:arconia-dev-ui-api'
```

The configuration class has a `@ConditionalOnClass(DevUiModule.class)` condition, so it's skipped in the packaged application, which doesn't include the Dev UI.

### Adding a module card

The `DevUiModule` bean adds the Bookshop card to the _Modules_ page. It has a status, a few facts about the sales, a page with the purchases, and two actions.

<img src="images/bookshop-card.png" alt="The Bookshop card" width="380">

Select _Simulate a busy day_ to have customers buy books until few copies are left. You can also buy some yourself:

```shell
http POST :8080/books/9780547928227/purchases quantity:=2
```

The _Restock all_ button is only there when some books are running low.

### Adding a page

The `TablePage` bean adds the _Books_ page to the navigation. The table can be filtered and sorted, and the books that are running low have a button to restock them.

![The Books page, with a button to restock each book that is running low](images/books.png)

See [Extending the Dev UI](https://docs.arconia.io/arconia/latest/dev-ui/extending/) for everything you can add.

## Running the tests

You can run the tests using the following command:

```shell
./gradlew test
```

Alternatively, you can use the [Arconia CLI](https://docs.arconia.io/arconia-cli/latest/index.html):

```shell
arconia test
```

The tests run against PostgreSQL and Redis containers of their own, started by the Dev Services. The Dev UI itself isn't active in the tests, but the page and the module are beans, so their content and actions can be tested like any other.
