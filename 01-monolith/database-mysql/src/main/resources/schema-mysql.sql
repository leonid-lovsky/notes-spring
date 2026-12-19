create table if not exists `user` (
    `uuid` binary(16) primary key,
    `version` bigint not null,
    `created_at` datetime(3) not null,
    `updated_at` datetime(3) not null,
    `username` varchar(32) not null,
    `normalized_username` varchar(32) not null unique,
    `password_hash` varchar(500) not null
);

create table if not exists `note` (
    `uuid` binary(16) primary key,
    `version` bigint not null,
    `created_at` datetime(3) not null,
    `updated_at` datetime(3) not null,
    `content` longtext not null,
    `creator_uuid` binary(16) not null references `user` (`uuid`)
);
