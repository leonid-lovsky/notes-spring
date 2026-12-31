# 59 · Micrometer Tracing

Level: senior. Status: not started.

## Change

A trace context crosses processes and the broker, and every log event carries its trace identifier.

## Why

Since 57 the logs of one request are scattered over several processes.

## Tools

Micrometer Tracing with the OpenTelemetry bridge, and the observability of Spring Modulith, which records the calls between the modules of one service.

## Proof

- The acceptance tests pass.
- The logs of one request are found together by its trace identifier.
