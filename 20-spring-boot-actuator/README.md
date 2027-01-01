# 20 · Spring Boot Actuator

Level: junior. Status: not started.

## Change

The application exposes its health, information and metrics.

## Why

In 19 nothing outside the application can tell whether it is alive or ready.

## Tools

Spring Boot Actuator on a separate management port, with the endpoint of Spring Modulith that shows the arrangement of the modules.

## Proof

- The acceptance tests pass.
- Health turns down when the database is unavailable.
