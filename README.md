# AgroKG

AgroKG is now implemented as a Spring Boot AgriTech application with the original visual UI in `public/` and a backend wired to the next-stage infrastructure from the learning plan.

## What Is Implemented

- PostgreSQL persistence for farmers, fields, and weather recommendations through Spring Data JPA.
- MongoDB persistence for market listings through Spring Data MongoDB.
- Redis summary cache through Spring Data Redis.
- Kafka event publishing for create actions.
- RabbitMQ alert/event publishing for create actions.
- REST API under `/api`.
- GraphQL API under `/graphql` with GraphiQL enabled at `/graphiql`.
- Prometheus metrics at `/actuator/prometheus`.
- Docker Compose stack for the app, PostgreSQL, MongoDB, Redis, Kafka, RabbitMQ, Prometheus, Grafana, Elasticsearch, Logstash, and Kibana.
- Kubernetes manifests under `deploy/k8s`.

## Source Of Requirements

The original local requirements source was `C:\Users\kutma\Downloads\java-learning-plan-bishkek.md`. In this repository the implemented scope is visible in `build.gradle`, `src/main/resources/application.yml`, `docker-compose.yml`, and `deploy/k8s/`.

## Run With Docker Compose

```powershell
.\scripts\stack-up.ps1
```

Detached mode:

```powershell
.\scripts\stack-up.ps1 -Detached
```

Stop the stack:

```powershell
.\scripts\stack-down.ps1
```

Stop and remove local volumes:

```powershell
.\scripts\stack-down.ps1 -Volumes
```

## Local Gradle Run

Use this only when PostgreSQL, MongoDB, Redis, Kafka, RabbitMQ, and Logstash are already reachable using the defaults in `src/main/resources/application.yml`.

```powershell
.\scripts\run.ps1
```

Build the jar:

```powershell
.\scripts\build.ps1
```

## URLs

- UI: `http://127.0.0.1:8090`
- REST health: `http://127.0.0.1:8090/api/health`
- Spring health: `http://127.0.0.1:8090/actuator/health`
- Prometheus metrics: `http://127.0.0.1:8090/actuator/prometheus`
- GraphiQL: `http://127.0.0.1:8090/graphiql`
- RabbitMQ management: `http://127.0.0.1:15673`
- Prometheus: `http://127.0.0.1:9091`
- Grafana: `http://127.0.0.1:3001`
- Kibana: `http://127.0.0.1:5601`

Default demo credentials are defined in `docker-compose.yml`: RabbitMQ uses `agrokg/agrokg`, Grafana uses `admin/admin`, and PostgreSQL uses `agrokg/agrokg`.

## API Checks

```powershell
curl.exe http://127.0.0.1:8090/api/health
curl.exe http://127.0.0.1:8090/api/summary
curl.exe http://127.0.0.1:8090/api/farmers
```

GraphQL example:

```graphql
query {
  summary {
    farmers
    fields
    hectares
    activeListings
    alerts
  }
}
```

## Structure

```text
public/                 visual UI and local assets
src/main/java/kg/agro/  Spring Boot backend
src/main/resources/     application config, GraphQL schema, logging config
deploy/                 Docker-adjacent observability and Kubernetes configs
scripts/                PowerShell build/run helpers
docs/                   architecture notes
```
