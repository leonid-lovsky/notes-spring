create table if not exists "note" (
    "uuid" uuid primary key,
    "version" bigint not null,
    "created_at" timestamp(3) with time zone not null,
    "updated_at" timestamp(3) with time zone not null,
    "content" text not null,
    "creator_uuid" uuid not null
);

create index if not exists "idx_note_creator_uuid" on "note" ("creator_uuid");
