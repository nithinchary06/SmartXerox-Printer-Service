# SmartXerox Printer Service

Printer capability, readiness, paper inventory, refill, and consumption microservice.

## Stack
Java 17 · Spring Boot 3.4.5 · Maven · MySQL · H2 tests

## Run
Create smartxerox_printer_db, set environment variables from .env.example, then run:

    mvn spring-boot:run

## API
See docs/API.md.

## Tests

    mvn clean verify
