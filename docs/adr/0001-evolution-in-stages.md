# 0001. Evolution in stages

Status: accepted (2026-11-11)

## Context

The goal is to learn Spring technologies and to demonstrate them to employers on one application that grows from a classic monolith into a distributed, configurable, resilient system. The technologies that Java/Spring job postings almost always require must appear, each in the stage where it solves a real problem. The previous attempt built every variant at once — web stack × data access × DBMS as Gradle modules — and never reached a running application.

## Decision

The project is a sequence of independent applications in one repository, built strictly one after another. The first is an elementary monolith with server-rendered pages; each following stage starts as a copy of the previous one and adds one atomic step — a technology, a pattern or a function — motivated by a problem of the previous stage. Every requirement of the application is a visible stage of its own.

The REST API appears in 17, gets its error format in 18 and is fixed by the acceptance tests in 19. From then on it grows only by addition; only the authentication method changes once, in 42, and GraphQL in 69 adds a second API without changing the REST API. One black-box suite in `acceptance-tests/` runs against every stage from 19 over HTTP only and knows nothing about the implementation.

The password of a user is never passed through an API, neither a public nor an internal one, because a client can record it, a password opens the whole account, and an exception for own clients could be opened to others by mistake; RFC 9700 forbids the password grant for the same reason. It is typed only on the page of the one who keeps it, and an API accepts only tokens. HTTP Basic for own clients and tests until 42 was considered and rejected, because an API cannot tell an own client from another one. An own mobile application is no exception: as RFC 8252 requires, it opens the sign-in in the browser. An API that accepts the session of the pages until tokens appear was rejected as well, because a cookie suits only the own pages in a browser. The plan of 17, 19 and 42 was made before this decision and is to be revised. The reasoning is in [docs/notes/passwords-and-apis.md](../notes/passwords-and-apis.md).

The sequence follows these rules:

- each stage adds the smallest step that still gives a working result, and a stage that does two things is split;
- at every stage the application is a whole, finished product: every part it has works, is complete and structured, styled and convenient to use, and a minimum viable product differs from a later version by fewer functions, not by rougher ones — the practice of the Scrum Guide, by which every increment is "thoroughly verified" and "must be usable", of Continuous Delivery, which keeps the code "always in a deployable state", of "Half, Not Half-Assed" in "Getting Real" by 37signals, and of the usable and lovable products that Henrik Kniberg puts in place of a rough MVP in "Making sense of MVP";
- simple steps come before advanced ones, and a step comes after the step it builds on — Docker before Docker Compose;
- the Spring way comes before an external technology for the same task — Spring Boot SQL initialization before Flyway, Spring REST Docs before OpenAPI, Spring Authorization Server before Keycloak;
- alternatives stand next to each other — a cache in memory and in Redis, GitHub Actions and Jenkins, RabbitMQ and Apache Kafka, Spring Cloud OpenFeign and HTTP service clients;
- a concern that every form and page needs from the first one — validation of the input and texts in several languages — belongs to the monolith, because a later stage would rewrite every page; the monolith therefore validates its forms with Jakarta Validation and takes its texts from the messages of the application in English and Russian;
- a step comes as early as what it needs allows: the application becomes installable in 28, right after HTTPS in 27 and long before React, because a manifest and a service worker need no single-page application, while editing without a connection follows React and collaborative editing in 52, since it needs a client that builds its pages itself and a way to merge late changes;
- a step that needs several processes comes after the system is distributed, and delivery and monitoring come before distribution (Martin Fowler, "MicroservicePrerequisites");
- a stage is named after the full official name of its key technology, pattern or function, without abbreviations; only `monolith` names the baseline.

The sequence repeats the path along which the technologies of large systems such as Facebook develop: a technology appears when the previous solution is no longer enough. What is repeated is the path and its reasons, not the product or its tools. The application stays an application for notes, because a limit of a technology does not depend on the subject of the application, and the tools stay the standard ones of the Spring portfolio and of job postings, because tools that a company builds for itself answer a scale that this project does not have. The path is a chain of limits:

| Limit | Answer | Stages |
|---|---|---|
| nothing yet: one application and one database are enough | a monolith | 01 |
| the database does not keep up with the reads | indexes and better queries, a cache, read replicas | 32–33; indexes and replicas are not in the plan |
| one instance of the application is not enough | several instances with a shared session and shared messages | 34–35 |
| long work delays the answer to the user | background work and queues | 56–57 |
| the main database does not serve full-text search well | a separate store for search | 40–41 |
| the database does not keep up with the writes or the volume | partitioning, then sharding | not in the plan |
| the parts of the system hinder each other in one application | modules, then services | 39, 56, 60 |
| there are many services, and each of them can fail | tracing, resilience, orchestration | 58–59, 65–68, 71–73 |
| the clients differ and need different data | a REST API, then GraphQL | 17, 69 |

The chain explains the reasons and does not fix the order of the stages. The limits concern technologies; the reason of a stage that adds a function is a need of the user.

The levels follow the roadmap of a Spring developer and have different numbers of stages: junior 01–31 grows the monolith and its delivery, middle 32–47 adds caching, sessions across instances, observability, modules, search and OAuth2, senior 48–74 distributes the system, and architect 75–81 decides on trade-offs and measurements.

The project uses the current Spring portfolio and the features of Spring Boot, with auto-configuration preferred over custom configuration. An outdated or feature-complete technology appears only as an intermediate stage that the next stage replaces. A technology outside the portfolio is used only when job postings critically require it or a function of the application cannot work without it, and always through a standard abstraction or protocol where one exists — Spring Data, Spring Cache Abstraction, Spring Modulith event externalization, Micrometer, OpenTelemetry, OAuth 2.0 / OpenID Connect — so that replacing it is a change of dependencies and settings rather than of code.

The code stays ready for later integrations — other interfaces, clients, storages and brokers, including ones that are not named yet — through clear boundaries rather than through code written in advance. The rules of the application are kept in the services and the model, which know nothing about the interface that calls them; public identifiers do not depend on the storage; and a client can tell errors apart without reading their text. The code that serves one technology is written in the stage that needs it, because a guess made earlier would have to be rewritten.

The database is designed so that a move to another DBMS, to an identity provider such as Keycloak and to OAuth 2.0 / OpenID Connect stays easy. Names are in lowercase and always quoted — by Hibernate through `hibernate.globally_quoted_identifiers`, backed by `hibernate.auto_quote_keyword`, and in hand-written SQL with the quotes of each DBMS — so that a reserved word such as `user` is a valid name and the table names stay singular; the cost is the quotes in every hand-written statement. Other tables refer to a user only by the application's own key, so that sign-in data can move to an identity provider without changing any reference. A session identifies the signed-in user by the UUID for the same reason: a username can change and can then be taken by another person. An association points one way, from the data of the application to the user, such as the owner of a note: the user knows nothing about that data, and the data of a user is read by a query of its repository rather than through a collection of the user. Rules about the content of the data are domain rules, kept as constraints of Jakarta Validation on the model rather than left to a service or to a setting of a DBMS such as its collation: the rules of one value are composed into one annotation, which the entity and every form that accepts the value share, so a form is checked when a request arrives, the entity is checked by Hibernate before it is stored, and the constraints of the schema stay as the last guard. These constraints come on top of the mapping of the entities rather than instead of it: the mapping states the constraints of the columns as the schema does, so the model shows what its data must be, a generated schema matches the written one and Hibernate itself rejects `null` in a required column when Jakarta Validation is absent, while Jakarta Validation adds what the mapping cannot state and can be removed without losing what the mapping guarantees. Invariants checked in the constructors, a practice of Domain-Driven Design, were set aside: the form needs constraints of its own to show its errors, so every rule would be written twice, while the standard practice of Spring writes it once. A problem is first assigned to the model or to the user interface: the model rejects what may not be stored, and a decision about how to help the user, such as converting what was typed, belongs to the interface. The user schema of Spring Security for `JdbcUserDetailsManager` is the reference for users, and every deviation is recorded with its reason; a rule that no standard defines, such as the characters of a username, is the one that GitHub and Linux both accept.

Access to a note follows one model in every stage. A note has exactly one owner, at first its creator, kept as a required field of the note, so it can neither lose its owner nor get a second one. Only the owner deletes the note, hands it over and manages its link. The right to delete is never given, because deleting takes the note away from its owner and from everyone who has access to it; whether a deleted note can be restored is an open question of 01.

Access is given in two independent ways, and the wider one applies to a user who has both:

- a role of a registered user, for reading or for reading and editing (06); three separate permissions for reading, editing and deleting were rejected, because editing without reading has no meaning;
- a link, which needs no sign-in and gives everyone who has it reading (08) or, if the owner chooses so, reading and editing (11). It carries a random secret of its own rather than the UUID of the note, so that it can be revoked without changing the address of the note. A change made through it may have no known author, which is the choice of the owner; editing by a link therefore comes after the history, from which an erased text is restored.

The owner can also let a user give access to others and chooses how much: nothing, reading, or reading and editing, but never more than that user has (07). Only the owner gives this right, so it does not spread along a chain, and a user revokes only the access that they gave themselves. A third role above the editor, which gives and revokes access, was rejected, because the owner could not let a viewer invite other viewers, nor an editor invite viewers only; what a user may do and what a user may give are two values on one scale.

The owner can hand the note over to another registered user, who has to accept it, so that nobody is made the owner of a note against their will (13); the previous owner stays an editor until the new one revokes it.

The history of a note is a function of its own, right after optimistic locking (10), rather than a by-product of event sourcing in 79: users need it as soon as several people edit a note, while event sourcing is a way of storage. It is shown only to the owner and to the users with the role of an editor, not to the holder of a link, because an older version may hold text that the owner removed before sharing it. The history does not bring back a deleted note.

Several clients — windows, devices, users and applications that call an API — work with the same data at the same time, so any data may change between the moment when a client sees them and the moment when it changes them. This concerns all data of the application, not only the text of a note, and the protection follows from the kind of the change:

| Change | Example | Protection |
|---|---|---|
| an edit of a value that the client has seen | the text of a note | the client sends back the version it has seen, and an outdated one is refused |
| a command that does not depend on what was seen | revoking access, marking a notification as read | none from the client: a repeated command gives the same result |
| a rule over several records | a unique username, one role of a user on a note | a constraint of the schema, with a clear answer to its violation |
| an action allowed only in a certain state | accepting a handover that has been withdrawn, saving a note after the access was revoked | the state is checked in the transaction that makes the change and guarded against a parallel change |
| a request sent twice | a double click on the button that creates a note, a request repeated after a lost connection | the client sends the UUID of the new record, and the unique constraint of the schema lets no second record appear |

The checks live in the services, the model and the schema, so every interface obeys them. Only the text of a note is merged in real time, because merging a username or a role has no meaning. How each protection is built is decided when it is needed; the open questions below name what is recommended.

One user who works on several devices, or in several windows of a browser, is treated like several users: what takes part in editing is an open page or editor, not a user. A save is therefore checked against the version of the note from which the editing started, never against its author, because a user can overwrite their own newer change from another device as easily as someone else's. The application starts with a simple solution in which a change cannot be lost without notice, and comes to simultaneous editing in real time later. The stages give this step by step: a save over a newer change is refused (09), a saved change appears on every open page, the other devices of its author included, without erasing unsaved text in another editor (15), and text typed on several devices at once merges in real time (51). The last one works for a note that is not shared as well. How each step is built is decided when its stage starts.

Editing in several open editors grows in the following steps, each of which leaves a working application and removes an inconvenience of the previous one. The order is the plan; the stages in brackets are those of the present sequence, and the open questions below name where they may change:

1. a save from an outdated page is refused, and the typed text stays in the form (09);
2. the current text is shown next to the typed one, and the user moves their changes into it or deliberately saves their own text over it (09);
3. an earlier version is restored from the history, also after a deliberate save over it (10);
4. an open editor learns at once, and not only at the save, that the note has changed (15);
5. an open page without unsaved text takes the new text by itself (15);
6. a page shows where else the note is open and edited (15);
7. text typed by one user on two devices is seen on both at once and merges (51);
8. the same works for several users, within their access to the note (51);
9. the cursors of the other editors are shown, and undo takes back only the input of its own editor (51);
10. changes made without a network merge after the connection returns (52, 54).

Steps 1–3 protect the data and need neither JavaScript nor a lasting connection. Steps 4–6 tell what happens elsewhere but merge nothing, so the version of step 1 stays the guard. Steps 7–10 merge the input. A note is saved automatically only from step 7 on, because before that every automatic save would make the other open editors outdated.

Every change of any data is worth recording together with the user and the client that made it. Two purposes are kept apart:

- the history of a note, from which its owner and editors view and restore earlier texts (10);
- a record of changes of all other data, such as access, the owner, the link and the username, which tells who changed what, when and from which client.

Neither replaces the check of the version: a record explains a lost change but does not prevent it. It lets the answer to a refused save name an established cause, such as a change made by the same user on another device, instead of a guessed one. Whatever the implementation, the record follows these rules:

- the user is recorded by the application's own key, not by the username, which can change, and may be absent when a note is edited by a link (11);
- the client is recorded by a random identifier of its own, created at sign-in. The identifier of a session is a secret and is never recorded, `User-Agent` is only what the client says about itself, and the `client_id` of OAuth 2.0 names an application rather than a device;
- a secret is never recorded, neither the hash of a password nor the secret of a link, only the fact that it changed;
- the data about a client are personal: they are shown to the user whose client it is and not to the other editors of a note.

The application follows three sets of standards, each for its own concern: the principles of object-oriented programming, SOLID, KISS and DRY for the structure of the code; The Twelve-Factor App for building, configuring and running it; and OWASP ASVS for its security. They complement each other and are each checked against a published list rather than against taste, so that the application can be shown at any stage and step of its development. The principles of the code bind from 01 in full. OWASP ASVS 5.0.0 binds at level 1 from 01, for every function in the stage that adds it, so that no function exists for a while below the standard, and at level 2 for the identity provider from 42. The Twelve-Factor App is the state that 26 reaches: every earlier deviation, such as the connection to the database in the profile files of 01, is recorded as a known limitation of its stage, so that 26 keeps its meaning as the step from the defaults of the tools to the twelve factors, in line with the rule that every technology starts from its defaults.

OWASP ASVS is taken in its latest stable version, 5.0.0 of 30 May 2025: it is written for web applications, and its requirements are numbered and assigned to levels, so compliance is checked against a list. Other documents are rejected as the basis, because each is written for another scope: PCI DSS, the Payment Card Industry Data Security Standard, for systems that process payment cards; the CIS Benchmarks, "prescriptive configuration recommendations" for products such as operating systems and clouds, and the CIS Controls for the security of an organization; ISO/IEC 27001 and SOC 2 for the management of security and its audit rather than for the code of an application; and the practice of large systems differs between them and cannot be checked against a list. A deviation from ASVS is recorded with its reason in the stage that makes it, such as the limit of a password to the printable characters of ASCII in 01.

Open questions, answered when their stage starts:

- how the stages that concern a note are divided. It is decided that 01 gives a note and an account only to their owner, and that access to a note and its interaction with other entities are separated into stages of their own, in a sensible order, even if the number of stages changes. The order is not decided, and the numbers of the stages in this record stay as they are until it is. The proposal:
    1. the note itself: Markdown, pagination, the refusal of a save over a newer change, which one owner with two open pages already needs, and the history, so that a note is protected before anyone else changes it;
    2. access to a note: reading by a link, which needs neither a table of accesses nor a search for a user; reading by another user; reading and editing by another user, a stage of its own; editing by a link; the right to give access to others; handing the note over, which needs the consent of the receiver but not notifications, because the offer can wait on a page;
    3. interaction of users: notifications on the pages, the live feed, who has a note open, and notifications by email.

    Command Query Separation and Flyway come before the first stage that changes the schema, which is the refusal of a save over a newer change;
- whether the refusal of a save over a newer change moves from 09 into 01, to be decided before editing is built there. Recommended: the protection belongs to editing itself, and a finished product does not lose a text silently. The separate stage 09 would then leave the sequence, the numbers after it would shift, and the first stage that changes the schema would be a later one, such as the history;
- whether a stage that adds a technology for performance or scale starts with a measured limit of the previous stage. Recommended: a load test shows that the previous stage does not keep up and that the new one does, so the need for a cache or a second instance is proved rather than asserted. The tool for the load and the first stage that uses it are open;
- which stages close the gaps in the chain of limits above, and where they stand. The work on the database itself — indexes and queries, read replicas, partitioning and sharding — is the most noticeable gap, and indexes and queries naturally come before the cache of 32;
- whether background work and queues come before 56, where they appear together with the first separate service, since long work can delay the answers of a monolith as well;
- where the authorization server and the REST API stand in the sequence, since the API accepts only tokens, and how the acceptance tests get the token of a user; to be decided before the first of these stages, as described in [docs/notes/passwords-and-apis.md](../notes/passwords-and-apis.md);
- which further data a user gets, such as a name, an email, a phone number or a text about the user, which of them serve to sign in, who sees them and where they are kept; and how the application keeps the usernames of other users after 42, since sharing needs them and a token names only the user who has signed in; as described in [docs/notes/user-data.md](../notes/user-data.md);
- whether the emails of 16 and the `ProblemDetail` responses of 18 take their texts from the messages of the application in the language of the user, as the pages do;
- whether social sign-in comes through the identity provider of 42 and 46 or directly to the application, and in which stage, as described in [docs/notes/identity-providers.md](../notes/identity-providers.md). Recommended: through the identity provider, so that the application knows only one provider;
- how the management of the ways to sign in is divided into stages: the page of sign-in and security with the active sessions, the history of events and the security notifications; linking of external accounts; passkeys; TOTP with recovery codes; SMS. The system is wanted, and the recommended order, each step a stage between 43 and 46, is in [docs/notes/identity-providers.md](../notes/identity-providers.md); 45 would then be divided by the ways of the second factor;
- in which stage a user gets an email: 16 sends emails, but no earlier stage asks for an address, and until 43 the address is not confirmed, so an email may reach a stranger;
- whether a cloud identity provider such as Amazon Cognito, which suits the deployment on Amazon Web Services, takes a stage next to the self-hosted Spring Authorization Server and Keycloak;
- how Keycloak confirms a phone number by SMS (46);
- whether further ways of sign-in, such as passkeys and one-time links, which Spring Security 7 provides, become stages of `auth-server`, and whether Keycloak then moves to the end of the plan; in any case the application knows only the `issuer-uri` of the provider, keeps only the subject identifier, a copy of the username and the roles on notes, and reads only standard claims, and the password grant is not available, because Spring Security 7 removed it and Spring Authorization Server never supported it;
- whether jMolecules marks the concepts of domain-driven design and hexagonal architecture in the code in 75 and 76, and whether Axon Framework is tried for the command and event side of 78 and 79 next to the hand-written event store;
- whether the components of the React client of 50 are developed and tested in isolation with Storybook;
- whether Web Components, the browser standard for custom HTML elements, take a place in the browser interface next to React (50);
- whether the interface of the single-page application of 50 is designed in Figma before it is built;
- which library of components the React client of 50 uses, such as React Bootstrap, MUI or shadcn/ui, and whether the pages, the single-page application and the mobile client of 54 share one design system; the pages are styled with Bootstrap in 01, so React Bootstrap would keep the single-page application in the same look;
- whether the owner can publish a note, so that everyone reads it without sign-in and search engines may index it. The recommendation is a function and a stage of its own after 08 rather than a switch of the link, because an indexed link would put its secret into the results of a search, and a link that allows editing (11) would let anyone who finds it change the note:
    - a published note has an open and permanent address without a secret and is only read; the link and the publication are switched on and off independently, and only by the owner;
    - the page of the link of 08 is answered with `X-Robots-Tag: noindex`, because a link may be posted on another site and found there;
    - indexing is allowed and not promised, since a search engine first has to discover the page, for which links and a sitemap serve. Ending a publication does not remove the page from a search at once: a new visit of the crawler may take months, a request of the owner of the site is faster, and foreign copies stay. The user is told so before publishing;
    - the page is finished HTML, built with Thymeleaf even if the pages behind sign-in move to Vaadin;
    - public pages of users attract spam, so the links in a published note carry `rel="ugc"` or `nofollow`, and a way to withdraw a foreign publication is needed.

    The sources are the pages of Google Search Central on [noindex](https://developers.google.com/search/docs/crawling-indexing/block-indexing), [removal](https://developers.google.com/search/docs/crawling-indexing/remove-information), [sitemaps](https://developers.google.com/search/docs/crawling-indexing/sitemaps/overview), [JavaScript](https://developers.google.com/search/docs/crawling-indexing/javascript/javascript-seo-basics) and [spam of users](https://developers.google.com/search/docs/monitor-debug/prevent-abuse);
- whether a stage with Vaadin comes right after 01 for the pages behind sign-in, while the home page, sign-up, sign-in and a note opened by a link stay with Thymeleaf. It would give the wanted interface in code with a mature tool and replace the planned stage of Compose HTML, but 14, 15, 34 and 35 would have to be reconsidered and every finished stage with Vaadin updated about every three months. A trial on a copy comes before the decision, which is due when 01 is finished and before the next stage is copied; until then the rejection of Vaadin below stands. A smaller use would be a closed section for administration, if the application needs one. The proposal is described in [docs/notes/model-driven-ui.md](../notes/model-driven-ui.md);
- which stage replaces the templates of Thymeleaf with Compose HTML, an interface in code that the user wants, and when. It is decided that the pages are built with Thymeleaf until then: the integration with Spring MVC is an experiment announced in December 2026, its libraries come from a repository of development versions, and a finished stage has to build at any time. The stage starts when Compose HTML and its integration are released, which is not promised: Spring will consider the integration for Spring Framework once Compose HTML is stable. The trial, in which Spring MVC and Spring Security worked with it, is described in [docs/notes/model-driven-ui.md](../notes/model-driven-ui.md);
- whether React comes earlier than 50, soon after the contract of the API is fixed in 19, which would bring the interface in code with a popular tool sooner. While the pages and the API share one address, the session of Spring Security is enough for it, and no password passes through the API. The installable application of 28, which comes before React, would have to move forward together with HTTPS;
- where server-side rendering of single-page applications in React, Vue and similar frameworks takes its stages and which pages use it, since search engine optimisation and previews of links need public pages and every page of a note requires sign-in or the secret link of 08, unless notes can be published as asked above, so it may serve public pages of this application or a separate application;
- how the history of 10 is kept: with Spring Data Envers, the Spring way, which depends on Jakarta Persistence, or in a table of the application, and what keeps it on MongoDB in 77. Envers would also serve the record of changes of the other data, because the user and the client can be added to each of its revisions and a field such as the hash of a password can be excluded, while a table of the versions of a note serves only the note; a change made past Hibernate, such as by hand-written SQL, escapes it;
- in which stage the record of changes of the other data comes. Recommended is the order of growing complexity: the author and the time of the last change with the auditing of Spring Data JPA, which keeps no earlier values, then the history of a note in 10, then the record of the other data as a stage of its own; in 79 the events themselves become the history of a note;
- how long the records of changes are kept, who besides the user sees them, and what happens to them when the user is deleted;
- when a new version of a note appears in the history in 51, where text is typed together without separate saves;
- whether every entity that can change gets a version attribute with `@Version`. Recommended, because the version guards at two levels: in the entity against transactions that overlap, and in a form or a request against a page opened long ago, which only an edit of a seen value needs. The first level concerns a user as well: Hibernate by default writes every updatable column in an `UPDATE`, not only the changed ones, so a change of the username that overlaps a change of the password could write the old hash back. `@DynamicUpdate` writes only the changed columns but does not notice two changes of the same one;
- how the API of 17 recognises a repeated request to create a record. The pages do it from 01 by the UUID of the new record in a hidden field of the form, as the `README.md` of `01-monolith` describes, and the same UUID sent by the client of the API is the natural candidate;
- whether step 4 of editing in several open editors moves from 15 to 14, since a message from the server to the page needs only Server-Sent Events, so that WebSocket in 15 serves what needs both directions, the presence of users;
- whether 51 is split, since steps 7, 8 and 9 of editing in several open editors are three steps and a stage that does several things is split; recommended is a stage for each;
- what happens in 51 when a client saves the whole text of a note through the REST API while the note is open in editors: the save has to become a change of the shared document rather than replace it behind the editors;
- whether the mobile client of 54 edits notes without a network, as the browser does from 52, and how both remove the notes kept on a device when the user signs out;
- whether `web-push` moves from 53 to the stage after 28: it needs the service worker of 28 but no single-page application;
- how the server of 51 obtains the merged Markdown text of a note from the updates of Yjs;
- which library sends Web Push messages in 53, since Spring has no Web Push support;
- whether Spring Cloud AWS supports the mobile push of Amazon SNS (55) or the AWS SDK is used directly;
- how the second factor works with Spring WebFlux (81), since Spring Security does not support multi-factor authentication in reactive applications; the plan keeps the second factor in the identity provider.

Considered and not included, because they are outside the current Spring portfolio and not critical for job postings, or duplicate a tool already in the plan:

- MapStruct and Lombok — records with hand-written mapping cover the application
- j2html, JTE, kotlinx.html, HtmlFlow and Groovy Markup Templates — the choice is made among the most popular tools for the same task in the same environment, and these are little known; the latest release of j2html is also of June 2022. Groovy Markup Templates were tried and work, but Spring prepares Compose HTML for the same purpose. The comparison is in [docs/notes/model-driven-ui.md](../notes/model-driven-ui.md)
- Vaadin — it is popular among the tools for an interface written in Java and is ready for Spring Boot and Spring Security, so it is not rejected for its popularity. The decisive reasons against it in place of Thymeleaf are that it hides the controllers, the forms and the validation of Spring MVC that 01 is to show, that it keeps the state of every open screen in the session on the server, which complicates the several instances of 34, and that the free maintenance of a minor version ends one month after the next one, which comes every three months, while a finished stage is frozen. Work without a connection (52), editing in real time (51) and a public API (17), for which its own documentation recommends another tool, would need other means in any case, as they do with Thymeleaf, and Vaadin would stand next to React, which 50, 52 and 54 need. That it sends no finished HTML to a search engine weighs less, because the notes are behind sign-in. The rejection stands unless the open question above is decided otherwise; for an internal system without a public API or a mobile client Vaadin would be a good choice. The details are in [docs/notes/model-driven-ui.md](../notes/model-driven-ui.md)
- Spring Java Format — it was tried and imposes the fixed style of Spring Framework, which does not allow the code style of the project
- Liquibase — Flyway covers migrations
- SonarQube and JaCoCo — static analysis and coverage are not a Spring concern
- Gatling — load is generated in the stages that need a measurement
- Terraform, Argo CD and Helm — the deployment is postponed, and plain Kubernetes manifests cover one environment
- HashiCorp Vault and AWS Secrets Manager — Spring Cloud Config encryption covers secrets without tying the project to one vendor
- Toxiproxy — failure tests stop or slow down containers through Testcontainers
- Spring Cloud Stream — Spring Modulith event externalization already decouples the code from the broker
- the ELK stack — Grafana with Grafana Loki covers logs
- Maven and GitLab CI — Gradle and two pipelines cover the build
- a hand-written `Dockerfile` — `bootBuildImage` builds layered images without one
- an event sourcing framework — the event store of 79 is written for the stage on the existing storage
- managed services that cost money without load — Amazon RDS, Amazon MSK, Amazon EKS — are named as production alternatives but not used

## Consequences

Benefits:

- every stage is a finished application, ready to be run, operated and shown to an employer
- the difference between two neighbouring directories shows one step of the evolution, and the directories read as a path from junior to architect
- every critically required technology is backed by working code, so the job search can start after the junior stages
- every stage is small enough to be finished without a long break

Costs:

- code is duplicated between stages on purpose, so the repository is large, and frozen stages still need dependency updates
- some stages change only the build or the infrastructure
- the acceptance tests start only in 19; stages 01–18 are checked by page tests
- the prices of Amazon Web Services are checked when the deployment starts

The project starts from what Spring Initializr generates and keeps the default behaviour of its tools. Every technology is first used as Spring Boot or the technology itself provides it, and every adaptation comes as a step of its own, motivated by a problem of the default that has been seen in work, so that the stages show the whole way from the built-in features to the needs of the application. The known compromises, each with the point at which it is revisited:

- the group `com.example` and the package `com.example.notes` are the placeholders of Spring Initializr; they are replaced in all stages at once before the project is published
- the entities of Jakarta Persistence are the model of the domain: they keep the rules of their content as constraints of Jakarta Validation, which Hibernate checks before it stores them, and an object that breaks a rule can exist in memory until then; they also carry the names of the tables and columns, need a protected constructor without arguments and fields that are not `final`, and are filled by Hibernate on loading without the constructor, so a row read from the database is guarded only by the constraints of the schema; the model is separated from the storage in 76, where a storage port with its adapter takes the mapping out of the domain
- the tests run with the default warnings of Mockito and the JVM; a `-javaagent` for Mockito and `-Xshare:off` would remove them, but both are custom build configuration and the warnings do not affect the results
- until the first release the database holds only local test data, so no migrations are used: the schema script always describes the current schema, a change is made in the script and the entities, and the table is dropped by hand to be created again at the next start; migrations come with the first database whose data must be kept, and the script becomes the first migration
- in 01–24 the URLs and the credentials of the local databases are written in the profile file of each DBMS, and in 25 in the Compose file; they leave the repository in 26
- the application runs against a real DBMS server and the tests against the server that Testcontainers starts, so the image of a backing service is declared twice — in 01–24 in the `docker run` command of the stage `README.md` and in the Testcontainers configuration, from 25 in the Compose file and in the Testcontainers configuration — and kept equal by hand until a synchronisation that keeps automatic dependency updates is found; Dependabot does not see an image name in the Java code
- the build reads `spring.profiles.default` from `application.properties`, so that `./gradlew check` runs the tests once against every DBMS while the standard `test` task keeps its default behaviour; reading the application settings from the build is not a standard Gradle practice, and the usual way, one DBMS per run selected by a parameter in a CI matrix, is reconsidered in 29, when the pipeline appears
- in 01 the model of the user, its rules and the sign-up were built before Spring Security, so the store of users that Spring Security provides, a `JdbcUserDetailsManager` over the tables `users` and `authorities`, is never used, although the other defaults of Spring Security — the default user, the chain that closes every page and the default login page — are each seen in a step of their own first; a `JdbcUserDetailsManager` would create users past the model and its rules, as described in [docs/notes/spring-security-users.md](../notes/spring-security-users.md), so the application keeps its own `UserDetailsService`; revisited in 42, where `auth-server` starts from the defaults of Spring Authorization Server
- the repository ignores the whole `.claude/` directory; the rule is narrowed to `.claude/settings.local.json` when a file is to be shared with Claude Code
