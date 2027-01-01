# 26 · OpenAPI

Level: junior. Status: its step is built in [01](../01-monolith/README.md#order-of-work), as decided on 1 January 2027; what becomes of this directory is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Change

The API publishes an OpenAPI description with an interactive console.

## Why

In 25 tools cannot read the documentation, and requests cannot be tried in a browser.

## Tools

springdoc-openapi with Swagger UI.

## Proof

- The acceptance tests pass.
- The description validates, and every endpoint can be called from Swagger UI.
