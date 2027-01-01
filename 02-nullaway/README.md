# 02 · NullAway

Level: junior. Status: not started.

## Change

The compiler refuses a `null` where none is allowed. The application behaves as before.

## Why

In 01 every package is `@NullMarked`, but only the editor reads it, so a mistake gets into the build.

## Tools

NullAway, a check for Error Prone, which runs inside the Java compiler, with the annotations of JSpecify that 01 has already. Spring recommends it in [Null-safety](https://docs.spring.io/spring-framework/reference/core/null-safety.html).

## Proof

- The tests of 01 pass unchanged.
- A `null` passed to a parameter that does not allow it stops the build.
