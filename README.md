# Arconia Examples

A collection of examples and sample applications showcasing the features of
[Arconia](https://github.com/arconia-io/arconia), a framework designed to build modern enterprise applications using Java and Spring Boot, emphasizing developer experience and cloud native architectures.

## 🛠️&nbsp; Pre-Requisites

* Java 25
* Podman/Docker

Each example is a standalone project, with instructions in its own README.

## ⚡&nbsp; Quick Start

| Example | What it shows |
|---|---|
| [Quick Start](quick-start) | A bookshop with the main features: Dev Services, the Dev UI, OpenTelemetry, and the `dev` and `test` profiles |

## 🗄️&nbsp; Data

| Example | What it shows |
|---|---|
| [SQLite with Spring Data JDBC](arconia-data/jdbc-sqlite) | An embedded database with full-text search, and no server to run |

## 🚀&nbsp; Dev Services

| Example | What it shows |
|---|---|
| [Artemis with Spring JMS](arconia-dev-services/spring-jms-artemis) | Reminders the broker holds until they are due |
| [Elasticsearch with Spring Data Elasticsearch](arconia-dev-services/spring-data-elasticsearch) | Search that accepts typos, with results counted by genre |
| [Floci AWS with Spring Cloud AWS](arconia-dev-services/spring-cloud-aws-floci) | DynamoDB, SQS, and S3 on your machine, with the resources created by a script |
| [Kafka with Spring for Apache Kafka](arconia-dev-services/spring-kafka) | Events read by two consumer groups, one of which replays them |
| [LLDAP with Spring Security LDAP](arconia-dev-services/spring-security-ldap-lldap) | Login with the users of an LDAP directory, whose groups become roles |
| [MariaDB with Spring Data JPA](arconia-dev-services/spring-data-jpa-mariadb) | Price history with a system-versioned table |
| [MongoDB with Spring Data MongoDB](arconia-dev-services/spring-data-mongodb) | Embedded documents and an aggregation pipeline |
| [MongoDB Atlas with Spring AI](arconia-dev-services/spring-data-mongodb-atlas) | Search by meaning with Vector Search |
| [MySQL with Spring Data JPA](arconia-dev-services/spring-data-jpa-mysql) | Full-text search |
| [Neo4j with Spring Data Neo4j](arconia-dev-services/spring-data-neo4j) | Recommendations from what other readers read |
| [Oracle with Spring Data JPA](arconia-dev-services/spring-data-jpa-oracle) | Documents in a native JSON column |
| [PostgreSQL with Spring Data JDBC](arconia-dev-services/spring-data-jdbc-postgresql) | Documents in a JSONB column, and a test slice using the Dev Service |
| [PostgreSQL with a Volume](arconia-dev-services/spring-data-jdbc-postgresql-volume) | Data kept across application restarts, in dev mode only |
| [PostgreSQL with Spring Data JPA](arconia-dev-services/spring-data-jpa-postgresql) | Lists in an array column |
| [RabbitMQ with Spring AMQP](arconia-dev-services/spring-rabbitmq) | Orders processed through a queue, with a dead-letter queue |
| [Redis with Spring Data Redis](arconia-dev-services/spring-data-redis) | Reservations that expire on their own |
| [Keycloak with Spring Security OAuth2 Client](arconia-dev-services/spring-security-oauth2-client-keycloak) | Login with OpenID Connect, and no OAuth2 configuration |
| [Keycloak with Spring Security OAuth2 Resource Server](arconia-dev-services/spring-security-oauth2-resource-server-keycloak) | An API protected with access tokens, sharing Keycloak with the client |

## 🧭&nbsp; Dev UI

| Example | What it shows |
|---|---|
| [Exploring and extending the Dev UI](arconia-dev-ui/explore-and-extend) | The built-in features, plus a page and a module card added by the application |

## 🦆&nbsp; Docling

| Example | What it shows |
|---|---|
| [Document Processing](arconia-docling/document-processing) | Documents converted into Markdown |
| [Retrieval Augmented Generation](arconia-docling/retrieval-augmented-generation) | Questions about a PDF file answered with Spring AI |

## 🚩&nbsp; Feature Flags

| Example | What it shows |
|---|---|
| [OpenFeature with Multiple Providers](arconia-openfeature/multi-provider) | Unleash and configuration properties chained together |
| [OpenFeature with the Properties Provider](arconia-openfeature/properties-provider) | Flags defined in the configuration of the application |
| [OpenFeature with the Unleash Provider](arconia-openfeature/unleash-provider) | Flags managed in Unleash, and their telemetry |

## 🏢&nbsp; Multitenancy

| Example | What it shows |
|---|---|
| [Feature Flags](arconia-multitenancy/feature-flags) | Features that are only on for some tenants |
| [Tenant Details from a Database](arconia-multitenancy/tenant-details-jdbc) | Tenants added and disabled while the application runs |
| [Tenant Details from Properties](arconia-multitenancy/tenant-details-properties) | Tenants defined in the configuration of the application |
| [Tenant Resolution](arconia-multitenancy/tenant-resolution) | The tenant of a request from a subdomain, a header, or a cookie |

## 🔭&nbsp; Observability

| Example | What it shows |
|---|---|
| [OpenTelemetry Logs, Metrics, and Traces](arconia-opentelemetry/logs-metrics-traces) | The Micrometer and OpenTelemetry APIs combined in the same application |
| [Spring AI and Arize Phoenix](arconia-opentelemetry/spring-ai-phoenix) | The OpenInference conventions |
| [Spring AI and Langfuse](arconia-opentelemetry/spring-ai-langfuse) | The Langfuse conventions |
| [Spring AI and LangSmith](arconia-opentelemetry/spring-ai-langsmith) | The LangSmith conventions (cloud service) |
| [Spring AI and OpenLIT](arconia-opentelemetry/spring-ai-openlit) | The OpenLIT conventions |
| [Spring AI and Traceloop](arconia-opentelemetry/spring-ai-traceloop) | The OpenLLMetry conventions (cloud service) |

## 🛡️&nbsp; Security

The security process for reporting vulnerabilities is described in [SECURITY.md](SECURITY.md).

## 🖊️&nbsp; License

This project is licensed under the **Apache License 2.0**. See [LICENSE](LICENSE) for more information.
