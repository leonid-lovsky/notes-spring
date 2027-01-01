# 03 · Acceptance Tests

Level: junior. Status: not started.

## Change

A black-box acceptance test suite runs against the system over HTTP and fixes the contract of the API.

## Why

In 01 `ContractTests` check the contract of the API with REST Assured, but they are copied with every stage and can be changed with it, so nothing proves that a later stage keeps the behaviour.

## Tools

REST Assured, known from 01, and Awaitility in the separate project `acceptance-tests/`, which no stage can change for itself.

## Proof

- The suite passes against the application started with `bootRun`.
