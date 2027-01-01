# Jakarta Validation

An application checks the same value in several layers: the form of a page, the methods of a service, the entity before it is stored. Jakarta Validation lets each rule be declared once, as an annotation, and checked wherever the value appears. This note describes the purpose of the specification, the three kinds of annotations that take part in a check, the composition of constraints and the way Spring and Hibernate start a check, as the background of the decisions in the `README.md` of the stages. The facts are taken from the Jakarta Validation 3.1 specification, the reference documentation and the source of Spring Framework, and the classes of Spring Boot 4.2.0.

The project used it for the rules of its values until 25 December 2026, when they moved into plain Java in `core`, at first as lists and since 1 January 2027 in the constructors, as the [README of 01](../../01-monolith/README.md#tools) explains. The note stays as a reference; its examples show the code before that day.

## Validation in every layer

The specification states its goal in section 1.2: "Validating data is a common task that occurs throughout an application, from the presentation layer to the persistence layer. Often the same validation logic is implemented in each layer, proving to be time consuming and error-prone." Its answer is not to check in one layer only but to declare the rules once as metadata of the class: the validation API "is not intended for use in any one tier or programming model". The same annotation is therefore put on the field of a form, on the parameter of a service method and on the field of an entity; only the place of the annotation repeats, never the rule.

Each layer checks for a purpose of its own, and none replaces another:

| Layer | Purpose |
|---|---|
| Form | Helps the user: every error at its field, the typed values kept |
| Service method | Binds every interface, including those without a form, and rejects an invalid value before any query |
| Entity | Guards the stored state against any other way of writing it |
| Schema | `not null`, `unique` and the lengths guard the data against a row written past the application |

Jakarta Validation comes on top of the mapping of the entities rather than instead of it. The mapping states the constraints of the columns, `nullable`, `unique` and `length`, and without Bean Validation Hibernate itself rejects `null` in a column with `nullable = false`; the constraints of Jakarta Validation add what the mapping cannot state, such as the characters of a username, and do not repeat what it states, so the application keeps its guarantees if Jakarta Validation is removed. How Hibernate treats the mapping and compares it with the schema is described in [hibernate-mapping-and-schema.md](hibernate-mapping-and-schema.md).

## Constraint, `@Valid` and `@Validated`

The places where a check silently does not start are listed in [data-annotations.md](data-annotations.md).

Three kinds of annotations are easily confused. A question tells them apart: who starts the check.

- A constraint, such as `@NotBlank`, `@Size` or a composed annotation of the domain, says what a value must be. It checks nothing by itself until something calls a `Validator`.
- `@Valid`, from Jakarta Validation, marks a cascade; its Javadoc reads "Marks a property, method parameter or method return type for validation cascading". On a parameter of a Spring MVC controller it makes Spring MVC check the form object and put the errors into its `BindingResult`; on a field it makes the check enter the nested object. It cannot switch on the check of a method, and it has no validation groups.
- `@Validated`, from Spring, on a class makes Spring check the arguments of its methods: "To be eligible for Spring-driven method validation, target classes need to be annotated with Spring's @Validated annotation, which can optionally also declare the validation groups to use" (Spring Framework reference, Java Bean Validation). Spring wraps the bean in a proxy that validates the constraints on the parameters before each call and throws a `ConstraintViolationException` when one is broken. Spring Boot registers the `MethodValidationPostProcessor` that does this in `ValidationAutoConfiguration`, so no configuration of the application is needed. On a parameter of a controller it works as `@Valid` with groups.

A service method with a `String` parameter therefore takes `@Validated` on the interface of the service, or on its class if it has none, and the constraint on the parameter, such as `@NotBlank String name`; `@Valid` is needed on a parameter only when it is an object whose own fields carry constraints.

The constraints on the parameters of an interface method are inherited by the implementation and are written only there: an implementation that declares different ones fails at the call with `ConstraintDeclarationException` (HV000151 of Hibernate Validator, tried in 01). `@Validated` stands on the interface as well, so that the declaration of the rules and what switches them on are in one place and another implementation cannot forget it.

Two consequences follow from the proxy. A call from inside the same class goes through `this`, not through the proxy, so it is not validated, as with `@Transactional`. And the check is switched on per class or interface, unlike Jakarta EE, where section 11.3.3 of the specification requires every CDI bean to support method validation without a marker.

`@Validated` appeared in Spring 3.1, its Javadoc calling it a "Variant of JSR-303's `Valid`, supporting the specification of validation groups"; method validation came to the specification only with Bean Validation 1.1, released on 2013-04-10.

### A constraint does not check at the creation of an object

An annotation on a field or on a parameter of a constructor does not make the constructor check anything. Section 6.4 of the [specification 3.1](https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1.html) says that it "doesn't trigger the evaluation of method constraints", and the same of constructors, fields and properties; an interceptor has to do so, and Spring does not intercept `new`. Tried on 1 January 2027 with Hibernate Validator 9.1.6: `new Username("")` of `record Username(@NotBlank @Size(max = 3) String value)` creates the object, and only `validator.validate(...)` or `validateConstructorParameters(...)` finds the mistake.

| | Check in the constructor | Jakarta Validation |
|---|---|---|
| an invalid object | cannot exist | exists until somebody checks it |
| a forgotten check | impossible in this class | passes unnoticed |
| the outcome | an exception | the list of all violations |
| where it fits | the values of the model | a form, which keeps the typed text and shows every error at its field |

A constructor could call a `Validator` itself; the guarantee would be back, and `core` would depend on Jakarta Validation again. A method such as `validate()` in an interface has the same weakness: nobody calls it unless a constructor does.

## Composition

A constraint annotation may carry other constraints, which makes it a composed constraint. The section "Constraint composition" of the specification: "each constraint annotation hosted on a constraint annotation is applied to the target element and this is done recursively". Every composing constraint applies, so composition joins rules by "and": a composed constraint can only narrow the values that its parts accept, never widen them, and Java has no inheritance of annotations that could relax a rule.

Two consequences shape the design of the rules of related values:

- A narrower value may include the constraint of a wider one and add a rule, as a lowercase form includes the rules of the typed name and adds the absence of capital letters. A wider value cannot be built from a narrower one.
- When two values must be free to change their rules independently, neither includes the other; the rules they share go into a third constraint that both include, and each adds its own.

A constraint that another one includes needs `ElementType.ANNOTATION_TYPE` in its `@Target`, and a constraint on a parameter needs `ElementType.PARAMETER`; without them the compiler rejects the annotation at that place.
