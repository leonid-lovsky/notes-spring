# The key of a record

Every user and every note needs a key that identifies it. This note records the decision about that key, the options that were considered, a measurement of their cost, and when the decision is worth reconsidering.

## Decision

A record has one key, its UUID, in PostgreSQL, MySQL and MongoDB alike, and a note refers to its user by the UUID as well. The number `id` that the DBMS generates is removed. The UUID stays as it is now, of version 4, created in the application with `UUID.randomUUID()`.

The decision was made on 16 December 2026 and carried out in the code and the schemas of 01 on 17 December 2026.

**It may be reconsidered.** While the databases hold only test data and the API has no foreign clients, a change of the key costs a change of the code and the schemas. With real data it means rewriting every table and every reference, and with foreign clients the keys that they have stored can no longer change. The decision is therefore checked again before the first real deployment.

## Options

| | The number `id` with a UUID | UUID, version 4 | UUID, version 7 | A 64-bit number with the time |
|---|---|---|---|---|
| Created by | the DBMS and the application | the application | the application | the application |
| Size of the key | 8 and 16 bytes | 16 bytes | 16 bytes | 8 bytes |
| Order of new values | `id` ascending, the UUID random | random | by time | by time |
| Several servers of the application | works | works | works | each server needs a number of its own |
| Several DBMS servers that accept writes | the numbers of different servers collide | works | works | works |
| The same key in every store | no, MongoDB generates no such number | yes | yes | yes |
| Reveals | nothing, while `id` stays inside the store | nothing | the time of creation | the time of creation and the number of the server |
| Support in Java 25 | yes | yes | no generator | no generator |

- **The number `id` beside the UUID** is what 01 had until 17 December 2026. It is a common and correct arrangement as long as `id` never leaves the store, and it does not make the behaviour of the stores differ. It was given up for the sake of growth: numbers given out by several DBMS servers collide when data are moved or joined, and removing a key is far harder once other tables refer to it than adding one.
- **A UUID of version 4** is ready in Java and needs nothing else. Its values are random, so on large tables the inserts touch the whole index; RFC 9562 says that such values "have poor database-index locality".
- **A UUID of version 7** begins with the time in milliseconds, so new values lie close together. It is the first candidate when inserts become slow. Only the place that creates the UUID changes then: the tables and the old records stay. It was put off, because the slow inserts are not a problem for the present amount of data. The ways to create it are:
    - `UUID.ofEpochMillis` of the JDK, which exists since Java 26. The project uses only versions with long-term support, so it becomes available with the next of them, Java 29, planned for September 2027; Java 26 has not been supported since September 2026, and the support of Java 27 ends in March 2027;
    - a method of the application with the same name and parameter, which puts the time and the number of the version into the first half of a random UUID. A million values created in this way on Java 25 were all different, with the right version and time (tried), and the method of the JDK can replace it later;
    - a library, such as `java-uuid-generator`, which is one more dependency for a single method;
    - the generator of Hibernate, rejected, because it would tie the shared code to JPA.
- **A 64-bit number with the time** is the format that Twitter called Snowflake and Discord uses: the time, the number of the server and a counter. It is the fastest, but two servers with the same number by mistake create equal keys. JavaScript holds integers exactly only up to 2^53, so an API has to send such a key as a string, as Discord does.
- **A separate service that gives out numbers**, as Flickr had, is one more service to keep running and was not considered further.

## Large systems

| System | Key |
|---|---|
| Notion, notes on PostgreSQL | UUIDs; the data are divided between the servers by the UUID of the workspace, so that what is used together lies together |
| Discord | a 64-bit number with the time |
| Flickr | numbers from separate MySQL servers; UUIDs were rejected because they "are big, and they index badly in MySQL" |
| Vitess, sharding for MySQL | sequences that give out numbers in blocks |
| CockroachDB | recommends a UUID in most cases instead of an increasing number |

What they share is that the key seen by the application is unique in the whole system rather than on one server.

## Several servers and NoSQL

What happens to a key depends on how many servers of the DBMS accept writes, rather than on SQL or NoSQL:

| Arrangement | The number `id` | The UUID |
|---|---|---|
| several servers of the application, one DBMS server | works, the DBMS gives out the numbers | works |
| one DBMS server writes, its replicas serve reads | works, the replicas receive finished numbers | works |
| several DBMS servers write the same data | the servers have to give out numbers with a step, as MySQL does with `auto_increment_increment` and `auto_increment_offset` | works |
| the data are divided between servers (sharding) | every server counts on its own, so equal numbers meet when data are moved or joined | works |

The key only does not hinder growth; it does not spread the load. Replicas bring a difficulty of another kind: a replica lags behind, so a note that was just saved may be missing from a list read there.

An automatic number is a feature of relational DBMS. MongoDB creates an `ObjectId` in the driver when `_id` is absent, Cassandra has functions that return UUIDs, and Redis and DynamoDB offer atomic counters that the application keeps itself. In MongoDB the UUID of a record is stored as its `_id`, so no second key is needed.

## Measurement

Two million notes of 200 characters were inserted into an empty table in batches of 10,000, with an index on the user of a note, on PostgreSQL 18 and MySQL 9.7 in containers with 128 MB of memory for the data, so that the table did not fit into it. Each case ran twice; the two runs differed by one second at most.

| Key | PostgreSQL: time | table | indexes | MySQL: time | table | indexes |
|---|---|---|---|---|---|---|
| `id` with a UUID of version 4 | 13–14 s | 521 MB | 137 MB | 23 s | 523 MB | 166–168 MB |
| UUID of version 4 | 14–15 s | 521 MB | 93–94 MB | 147 s | 842–843 MB | 131–134 MB |
| UUID of version 7 | 10–11 s | 521 MB | 78 MB | 17 s | 771–773 MB | 131–132 MB |
| 64-bit number | 6 s | 488 MB | 61 MB | 9–10 s | 490 MB | 77 MB |

- In MySQL a table is stored in the order of its primary key, so a random key is about six times slower than the present pair of keys. This is the known weakness of the decision. It does not matter for the amount of data that the application has now.
- The UUID of version 7 is faster than the present pair of keys on both DBMS, but the table in MySQL is larger.
- The 64-bit number only grew by one step with every row, which is cheaper than a real generator, so its time is a lower bound.

The measurement says nothing about reading, about hundreds of millions of rows or about several servers that write.

## What follows for the code

- The UUID is created in one place of the shared code, and nothing relies on its version or its order, so that the version can change later. A list is ordered by the date of creation.
- Creating and changing a record are separate operations, and creating never overwrites. A key given by the application is always present, so `save` of Spring Data cannot tell a new record from an old one by the key: in MongoDB it overwrites the document silently. An empty version of the type `Long` marks a new record, as [versions-and-timestamps.md](versions-and-timestamps.md) describes.
- The operation is not chosen by the presence of the key, a record without a key being created and one with a key created or replaced, as `POST` and `PUT` are often used. A request sent twice without a key would create two records, and a replacement by a key that comes from the client would overwrite the record of another user or a newer text unless it checks the creator and the version; with these checks it is the pair of a creation that never overwrites and a change with the expected version again. A replacement is also done differently in each store: `save` of MongoDB, `merge` of JPA, the test of a new record in Spring Data JDBC, `on conflict` in PostgreSQL and `on duplicate key update` in MySQL.
- The UUID of a new record is created on the server. The client never invents it: the form of a new note receives it from the server and only sends it back, and the server trusts it no more than any other input.
- The UUID is not generated by Hibernate with `@GeneratedValue(strategy = GenerationType.UUID)`. It is needed before the record is saved, such as in the form of a new note, which sends it back so that a repeated request does not create a second note; it is created alike for every store, while JDBC and MongoDB have no generator of Hibernate; and a key that is `null` until the insert would make `getId()` nullable in every layer. An empty version, which only the storage sees, is the smaller price.
- In MySQL the key is a `binary(16)`, which the console shows readably with `bin_to_uuid`.

## The key and security

A key names a record and is not a secret, whether or not it is the primary key. RFC 9562 says that UUIDs "MUST NOT be used as security capabilities (identifiers whose mere possession grants access)".

- The session keeps the UUID of the signed-in user on the server, and the browser holds only the random identifier of the session. A UUID sent by a client is never taken as a proof of who the client is.
- Every operation on a note checks the rights of the user. The link of 08 carries a random secret of its own rather than the UUID of the note.
- After a move to an identity provider the provider assigns `sub`, which may differ from the UUID of the application. The user then gets a field of its own for it, and the key and the references to it stay.
- The UUID may stand in a JWT as `sub`: the signature protects it from a change, and what has to be kept secret is the whole token. A usual JWT is signed and not encrypted, so it holds no password and no private data.
- A 64-bit number with the time is as safe while the rights are checked, but it is much easier to guess when a check is forgotten, because it has no random part.

## When to reconsider

- before the first real deployment, while the change is still cheap;
- when the inserts become slow or the indexes large: first version 7, then the other options;
- when several DBMS servers are to accept writes;
- before foreign clients use the API;
- with the move to Java 29, which creates version 7 without code of the application.

## Another generator or a store without UUIDs

Asked by the author on 25 December 2026. Three changes have to be kept apart:

| Change | What it touches now |
|---|---|
| another generator of UUIDs, such as version 7 | one line of `IdentifierConfiguration` in `spring-service/configuration`; no table and no old record changes (a generator of version 7 was tried on a copy) |
| a store without a type for a UUID | the adapter of this store alone, which writes the 16 bytes or the 36 characters. It is so already: MySQL has no such type, Hibernate converts to `binary(16)` by itself, and Spring Data JDBC through `MySQLJDBCConfiguration` |
| an identifier that is no UUID, such as a number of the store | the type inside `NoteId`, `UserId` and `NoteCreatorId`, the forms, the mapped classes, the schemas and every stored record |

The first one was a defect by the measure of the core until the same day, because a technology would have changed `core`: `NoteId.random` and `UserId.random` made the value there, and `NoteController` once more. Now the services and the pages take it from `IdGenerator` of Spring, and `core` creates none; the reasons are in [architectural-approaches.md](architectural-approaches.md#the-structure-checked-by-lists).

The third one is not prepared for. An identifier as an opaque text was recommended earlier for the case that another system gives the identifiers, and this is withdrawn: the identity provider of 42 and 46 gives an identifier of its own, which is stored beside the key of the user and does not replace it. A text would accept any value, so the check of the type would be lost, and the stores would convert it to a UUID again. A number of the store does not suit either, because the form of a new note needs the identifier before anything is stored.

## Sources

- [RFC 9562](https://www.rfc-editor.org/rfc/rfc9562), Universally Unique Identifiers, sections 2.1, 5.7 and 8
- [Sharding Postgres at Notion](https://www.notion.com/blog/sharding-postgres-at-notion), Notion
- [Snowflakes](https://docs.discord.com/developers/reference), Discord
- [Ticket Servers: Distributed Unique Primary Keys on the Cheap](https://code.flickr.net/2010/02/08/ticket-servers-distributed-unique-primary-keys-on-the-cheap/), Flickr
- [Sequences](https://vitess.io/docs/reference/features/vitess-sequences/), Vitess
- [SERIAL](https://www.cockroachlabs.com/docs/stable/serial), CockroachDB
- [Documents](https://www.mongodb.com/docs/manual/core/document/), with the `_id` field, MongoDB
- [Functions](https://cassandra.apache.org/doc/latest/cassandra/developing/cql/functions.html), Apache Cassandra, [INCR](https://redis.io/docs/latest/commands/incr/), Redis, and [Working with items](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/WorkingWithItems.html), Amazon DynamoDB
- [Replication Source Options and Variables](https://dev.mysql.com/doc/refman/9.7/en/replication-options-source.html), MySQL
- `java.util.UUID` of Java 25.0.3, whose only generator of a new unique value is `randomUUID`, and [of Java 26](https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/util/UUID.html), with `ofEpochMillis`
- [Java SE Support Roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html), Oracle, and [Support](https://adoptium.net/support/), Eclipse Adoptium
