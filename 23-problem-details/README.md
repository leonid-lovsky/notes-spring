# 23 · Problem Details

Level: junior. Status: its step is built in [01](../01-monolith/README.md#order-of-work), as decided on 1 January 2027; what becomes of this directory is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Change

Errors of the API follow RFC 9457, Problem Details for HTTP APIs.

## Why

In 22 errors have no standard format and no field errors.

## Tools

`ProblemDetail` support of Spring MVC, enabled by a Spring Boot property.

## Proof

- The page tests pass.
- Validation, authorization and not-found errors are `ProblemDetail` responses.
