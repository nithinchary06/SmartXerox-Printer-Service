# SmartXerox Printer Service

Printer capability, readiness, paper inventory, refill, and consumption microservice.

## Stack
Java 17 · Spring Boot 3.4.5 · Maven · MySQL · H2 tests

## Features
- Register printers with shop association and capabilities
- Track ONLINE, OFFLINE, ERROR, PAUSED status
- Track paper stock per printer and paper size
- Configure low-stock threshold
- Validate color, duplex, paper-size and readiness
- Calculate required paper sheets (simplex/duplex, copies)
- Record stock refills and consumption audit entries
- Idempotent refill and consumption keys
- Reject shortages; never allow negative stock

## Run
Create smartxerox_printer_db, configure .env.example, then:

    mvn spring-boot:run

## API
See docs/API.md.

## Tests

    mvn clean verify
