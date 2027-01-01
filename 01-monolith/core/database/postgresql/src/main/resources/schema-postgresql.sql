create table if not exists "user" (
    "uuid" uuid primary key,
    "version" bigint not null,
    "created_at" timestamp(3) with time zone not null,
    "updated_at" timestamp(3) with time zone not null,
    "username" varchar(32) not null,
    "normalized_username" varchar(32) not null unique,
    "password_hash" varchar(500) not null
);

create table if not exists "note" (
    "uuid" uuid primary key,
    "version" bigint not null,
    "created_at" timestamp(3) with time zone not null,
    "updated_at" timestamp(3) with time zone not null,
    "content" text not null,
    "creator_uuid" uuid not null references "user" ("uuid")
);

create index if not exists "idx_note_creator_uuid" on "note" ("creator_uuid");
