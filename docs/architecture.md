# AgroKG Architecture Notes

## Current Runtime Shape

```text
Browser UI
  -> Spring Boot REST and GraphQL API
      -> PostgreSQL for farmers, fields, weather recommendations
      -> MongoDB for market listings
      -> Redis for summary caching
      -> Kafka for domain events
      -> RabbitMQ for alert/event fanout
      -> Prometheus metrics endpoint
      -> Logstash JSON log stream
```

## Verified Repository Files

- `build.gradle` declares Spring Boot, JPA, MongoDB, Redis, Kafka, RabbitMQ, GraphQL, Actuator, Prometheus, PostgreSQL, and Logstash dependencies.
- `src/main/resources/application.yml` wires default local connection settings.
- `src/main/resources/graphql/schema.graphqls` defines the GraphQL query and mutation surface.
- `docker-compose.yml` defines the local full stack.
- `deploy/k8s/` contains Kubernetes manifests for the app, datastores, messaging, and observability services.
- `deploy/prometheus/prometheus.yml` scrapes `/actuator/prometheus`.
- `deploy/grafana/` provisions a Prometheus datasource and dashboard.
- `deploy/elk/logstash.conf` accepts JSON logs and forwards them to Elasticsearch.

## API Surface

REST:

- `GET /api/health`
- `GET /api/summary`
- `GET /api/farmers`
- `POST /api/farmers`
- `GET /api/fields`
- `POST /api/fields`
- `GET /api/listings`
- `POST /api/listings`
- `GET /api/weather/recommendations`

GraphQL:

- Queries: `summary`, `farmers`, `fields`, `listings`, `weatherRecommendations`.
- Mutations: `createFarmer`, `createField`, `createListing`.

## Deployment Notes

Docker Compose is the runnable local stack. Kubernetes manifests are provided as plain manifests and assume an image named `agrokg:local` is available to the target cluster.

The Kubernetes manifests are intentionally simple for learning use: they do not include production-grade persistent volumes, TLS, ingress, external secrets, or managed datastore operators.
