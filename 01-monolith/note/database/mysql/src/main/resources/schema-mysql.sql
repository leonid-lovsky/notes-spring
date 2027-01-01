create table if not exists `note` (
    `uuid` binary(16) primary key,
    `version` bigint not null,
    `created_at` datetime(3) not null,
    `updated_at` datetime(3) not null,
    `content` longtext not null,
    `creator_uuid` binary(16) not null,
    index `idx_note_creator_uuid` (`creator_uuid`)
);
