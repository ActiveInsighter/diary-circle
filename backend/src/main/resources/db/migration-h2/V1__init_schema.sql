-- H2 (MySQL compatibility mode) schema for zero-dependency local profile

CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL,
    `openid`      VARCHAR(64)  NOT NULL,
    `unionid`     VARCHAR(64)  NULL,
    `nickname`    VARCHAR(64)  NOT NULL DEFAULT '日记新朋友',
    `avatar_url`  VARCHAR(512) NULL,
    `bio`         VARCHAR(255) NULL,
    `status`      TINYINT      NOT NULL DEFAULT 1,
    `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_user_openid` UNIQUE (`openid`)
);

CREATE TABLE IF NOT EXISTS `diary` (
    `id`           BIGINT        NOT NULL,
    `user_id`      BIGINT        NOT NULL,
    `title`        VARCHAR(120)  NULL,
    `content`      CLOB          NOT NULL,
    `media_json`   CLOB          NULL,
    `mood`         VARCHAR(32)   NULL,
    `weather`      VARCHAR(32)   NULL,
    `tags_json`    CLOB          NULL,
    `location`     VARCHAR(128)  NULL,
    `diary_date`   DATE          NOT NULL,
    `visibility`   VARCHAR(16)   NOT NULL DEFAULT 'PRIVATE',
    `audit_status` VARCHAR(16)   NOT NULL DEFAULT 'PASS',
    `created_at`   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`      TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `group_info` (
    `id`           BIGINT       NOT NULL,
    `name`         VARCHAR(64)  NOT NULL,
    `avatar_url`   VARCHAR(512) NULL,
    `description`  VARCHAR(255) NULL,
    `owner_id`     BIGINT       NOT NULL,
    `max_members`  INT          NOT NULL DEFAULT 50,
    `status`       TINYINT      NOT NULL DEFAULT 1,
    `created_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `group_member` (
    `id`          BIGINT      NOT NULL,
    `group_id`    BIGINT      NOT NULL,
    `user_id`     BIGINT      NOT NULL,
    `role`        VARCHAR(16) NOT NULL DEFAULT 'MEMBER',
    `alias`       VARCHAR(64) NULL,
    `joined_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `created_at`  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_group_user` UNIQUE (`group_id`, `user_id`)
);

CREATE TABLE IF NOT EXISTS `diary_group_rel` (
    `id`          BIGINT    NOT NULL,
    `diary_id`    BIGINT    NOT NULL,
    `group_id`    BIGINT    NOT NULL,
    `created_at`  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_diary_group` UNIQUE (`diary_id`, `group_id`)
);

CREATE TABLE IF NOT EXISTS `group_invite` (
    `id`           BIGINT      NOT NULL,
    `group_id`     BIGINT      NOT NULL,
    `inviter_id`   BIGINT      NOT NULL,
    `invite_code`  VARCHAR(16) NOT NULL,
    `expire_at`    TIMESTAMP   NOT NULL,
    `max_uses`     INT         NOT NULL DEFAULT 20,
    `used_count`   INT         NOT NULL DEFAULT 0,
    `status`       TINYINT     NOT NULL DEFAULT 1,
    `created_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`      TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_invite_code` UNIQUE (`invite_code`)
);

CREATE TABLE IF NOT EXISTS `diary_comment` (
    `id`               BIGINT       NOT NULL,
    `diary_id`         BIGINT       NOT NULL,
    `group_id`         BIGINT       NOT NULL,
    `user_id`          BIGINT       NOT NULL,
    `reply_to_user_id` BIGINT       NULL,
    `content`          VARCHAR(500) NOT NULL,
    `audit_status`     VARCHAR(16)  NOT NULL DEFAULT 'PASS',
    `created_at`       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `diary_reaction` (
    `id`          BIGINT      NOT NULL,
    `diary_id`    BIGINT      NOT NULL,
    `group_id`    BIGINT      NOT NULL,
    `user_id`     BIGINT      NOT NULL,
    `emoji`       VARCHAR(32) NOT NULL DEFAULT 'like',
    `created_at`  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    CONSTRAINT `uk_reaction_unique` UNIQUE (`diary_id`, `group_id`, `user_id`, `emoji`)
);

CREATE TABLE IF NOT EXISTS `media_file` (
    `id`           BIGINT       NOT NULL,
    `user_id`      BIGINT       NOT NULL,
    `oss_key`      VARCHAR(512) NOT NULL,
    `media_type`   VARCHAR(16)  NOT NULL DEFAULT 'IMAGE',
    `size_bytes`   BIGINT       NULL,
    `audit_status` VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    `wx_trace_id`  VARCHAR(128) NULL,
    `created_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
);
