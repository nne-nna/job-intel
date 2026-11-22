# job-intel

A remote job aggregator. It pulls listings from public job feeds, reads which
skills each job asks for, and (planned) matches jobs to a user's CV, shows
skill trends and suggests what to learn next.

## Status

- [x] Foundation: Docker infrastructure and Spring Boot project
- [x] Fetcher: reads a public job feed and publishes jobs to Kafka
- [ ] Processor, skill extraction, search, website, users and CV matching,
  trends, email alerts, monitoring, deployment

## Architecture

One Spring Boot application with a layered structure
(controller, service, repository, model) and an event-driven pipeline
using Kafka. It is a modular monolith, not microservices.

## Tech

Java 21, Spring Boot, PostgreSQL, Flyway, Kafka, Docker Compose.
Planned: Redis, RabbitMQ, Keycloak, React/Next.js, Prometheus, Grafana,
Kubernetes, AWS.

## Run locally

1. Copy `docker/.env.example` to `docker/.env` and fill in the values.
2. From the `docker` folder: `docker compose up -d`
3. Copy `backend/.env.example` to `backend/.env` and use the same database login.
4. From the `backend` folder: `./mvnw spring-boot:run`
5. Fetch jobs: `POST http://localhost:8081/api/sources/arbeitnow/fetch`

## Data sources

Jobs come from public job feeds. Each job links back to its original
posting, and the source is credited.