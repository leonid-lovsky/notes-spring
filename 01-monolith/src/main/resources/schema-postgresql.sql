create table if not exists "user" (
    "uuid" uuid primary key,
    "version" bigint not null,
    "username" varchar(32) not null,
    "normalized_username" varchar(32) not null unique,
    "password_hash" varchar(500) not null
);

create table if not exists "note" (
    "uuid" uuid primary key,
    "version" bigint not null,
    "content" text not null,
    "creator_uuid" uuid not null references "user" ("uuid")
);
