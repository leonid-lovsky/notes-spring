# The mapping of Hibernate and the schema

An application whose schema is written by hand, in SQL files or migrations, describes its tables twice: in the schema and in the mapping of its entities. This note explains what Hibernate does with the attributes of the mapping, what it compares with the schema and what nothing compares, and how a difference can be found. Every statement was checked in the bytecode of Hibernate ORM 7.4.15.Final and Jakarta Persistence 3.2.0; the classes are named so that the statement can be checked again in a later version.

## What the attributes of `@Column` do

The attributes of `@Column` and `@JoinColumn` fall into two groups.

- Attributes that act at run time: `name`, from which Hibernate builds its SQL and which the validation of the schema compares, and `insertable` and `updatable`, which leave a column out of `INSERT` or `UPDATE`. Outside these annotations, `optional` and `fetch` of an association also change the SQL.
- Attributes that describe the column: `unique`, `nullable`, `length`, `precision`, `scale` and `columnDefinition`. Hibernate uses them when it generates the schema (`ddl-auto` `create` or `update`, or a script); `nullable` is also checked at run time while the check of nullability is on, as the section below describes.

Jakarta Persistence declares the attributes of `@Column` in the order `name`, `unique`, `nullable`, `insertable`, `updatable`, `columnDefinition`, `options`, `table`, `length`, `precision`, `scale`, `secondPrecision`, `check`, `comment`; `@JoinColumn` starts with `name`, `referencedColumnName`, `unique`, `nullable`, `insertable`, `updatable`.

## What the validation of the schema compares

With `spring.jpa.hibernate.ddl-auto=validate`, `AbstractSchemaValidator` compares the mapping with the schema at startup and stops the application at the first difference it finds:

- a missing table: `Schema validation: missing table`;
- a missing column: `Schema validation: missing column`;
- a column of another type: `Schema validation: wrong column type encountered`, decided by `ColumnDefinitions.hasMatchingType`, which compares the type codes of JDBC through `Dialect.equivalentTypes` and the names of the types;
- a missing sequence or a different increment of a sequence.

It does not compare the rest:

- Lengths. `ColumnDefinitions.hasMatchingLength` exists, but only `StandardTableMigrator`, the mode `update`, calls it, and that mode changes the schema rather than checking it.
- Nullability. No class of the validation reads it.
- Unique keys and indexes, unless they are switched on. `hibernate.tooling.schema.unique_key_validation` and `hibernate.tooling.schema.index_validation` take `NONE`, the default, `NAMED` or `ALL`. For each unique key of the mapping the validation looks up an index of the schema with the same name (`TableInformation.getIndex`), fails with `Missing unique constraint named` when there is none and with `Unique-key mismatch` when its columns differ. `NAMED` skips the keys whose names Hibernate generated, which start with `UK`; `ALL` checks them too. A constraint declared with `unique = true` gets a generated name that a hand-written schema does not have, so `NAMED` skips it and `ALL` fails on it; only a `@UniqueConstraint` with an explicit name that the schema repeats can be compared.

A difference in length or nullability between the mapping and the schema therefore stays unnoticed at startup.

## The check of nullability

Before an insert or an update Hibernate rejects `null` in a property mapped with `nullable = false` when `hibernate.check_nullability` is on, which `SessionFactoryOptionsBuilder` makes the default. `TypeSafeActivator.disableNullabilityChecking` switches it off when Bean Validation validates the entities and the setting is not given explicitly. With the validation starter the attribute therefore protects nothing at run time, and a `null` that passes the model reaches the DBMS, which rejects it by the `not null` of the schema; without the starter Hibernate rejects it itself.

## Bean Validation in the generated schema

When Hibernate generates the schema and Bean Validation is present, `TypeSafeActivator.applyConstraints` carries the constraints of the fields into the columns: `@NotNull` into `not null`, `@Size(max)` into the length, `@Digits` into the precision. It follows the composing constraints of a composed annotation, so a `@Size` inside an annotation such as `@ValidPassword` gives the column its length. This acts only on the generated schema; nothing compares these constraints with a written one.

## Lengths without a limit

`org.hibernate.Length` names the lengths that Hibernate treats specially: `DEFAULT` 255, the length of a `String` without `length`; `LONG` 32600; `LONG16` 32767; `LONG32` `Integer.MAX_VALUE`; `LOB_DEFAULT` 1048576. Which type Hibernate generates for a length above the longest `varchar` of a DBMS has not been checked yet; the validation at startup accepts `text` in PostgreSQL and `longtext` in MySQL for a `String` with `length = Integer.MAX_VALUE`, as the tests of 01 show. `@Lob` is not used for a long text, because in PostgreSQL Hibernate maps it to a large object rather than to `text`; this was not checked in the bytecode.

## Finding a difference between the mapping and the schema

- At startup, by Hibernate: names, types and, with the settings above and explicit names, unique keys and indexes.
- At startup, by the project: a check that compares the metamodel of Hibernate with the metadata of JDBC (`DatabaseMetaData.getColumns`), which covers nullability and lengths; it is code of the project rather than a setting.
- By tests on every DBMS: an insert that a constraint must reject, such as `null` in a required column, a repeated unique value or a value longer than its column, and a value of the maximum length that must be stored. They check what the DBMS does, not whether two descriptions agree.
