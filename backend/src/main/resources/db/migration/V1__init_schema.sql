-- Diary Circle Initial Schema (MySQL 8.0+)
-- Naming convention: snake_case, BIGINT Snowflake IDs, soft delete (deleted = 0/1)

CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL COMMENT 'User ID (Snowflake)',
    `openid`      VARCHAR(64)  NOT NULL COMMENT 'WeChat Mini Program OpenID',
    `unionid`     VARCHAR(64)  NULL     COMMENT 'WeChat UnionID',
    `nickname`    VARCHAR(64)  NOT NULL DEFAULT '日记新朋友' COMMENT 'Nickname',
    `avatar_url`  VARCHAR(512) NULL     COMMENT 'Avatar URL or OSS key',
    `bio`         VARCHAR(255) NULL     COMMENT 'Personal signature',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '1:Active 0:Disabled',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Users';

CREATE TABLE IF NOT EXISTS `diary` (
    `id`           BIGINT        NOT NULL COMMENT 'Diary ID',
    `user_id`      BIGINT        NOT NULL COMMENT 'Author User ID',
    `title`        VARCHAR(120)  NULL     COMMENT 'Optional title',
    `content`      TEXT          NOT NULL COMMENT 'Plain/structured diary content',
    `media_json`   JSON          NULL     COMMENT 'Array of media items [{key,type,width,height}]',
    `mood`         VARCHAR(32)   NULL     COMMENT 'Mood tag e.g. happy/calm/tired',
    `weather`      VARCHAR(32)   NULL     COMMENT 'Weather tag e.g. sunny/rainy',
    `tags_json`    JSON          NULL     COMMENT 'Array of string tags',
    `location`     VARCHAR(128)  NULL     COMMENT 'Optional location display text',
    `diary_date`   DATE          NOT NULL COMMENT 'Business date of diary entry',
    `visibility`   VARCHAR(16)   NOT NULL DEFAULT 'PRIVATE' COMMENT 'PRIVATE / GROUP',
    `audit_status` VARCHAR(16)   NOT NULL DEFAULT 'PASS' COMMENT 'PENDING / PASS / REJECT',
    `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_diary_user_date` (`user_id`, `diary_date` DESC, `id` DESC),
    KEY `idx_diary_audit` (`audit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Personal & Shared Diaries';

CREATE TABLE IF NOT EXISTS `group_info` (
    `id`           BIGINT       NOT NULL COMMENT 'Group ID',
    `name`         VARCHAR(64)  NOT NULL COMMENT 'Group name',
    `avatar_url`   VARCHAR(512) NULL     COMMENT 'Group cover/avatar',
    `description`  VARCHAR(255) NULL     COMMENT 'Group introduction',
    `owner_id`     BIGINT       NOT NULL COMMENT 'Creator User ID',
    `max_members`  INT          NOT NULL DEFAULT 50 COMMENT 'Max members allowed',
    `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '1:Active 0:Dissolved',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_group_owner` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Invite-Based Groups';

CREATE TABLE IF NOT EXISTS `group_member` (
    `id`          BIGINT      NOT NULL COMMENT 'Member Record ID',
    `group_id`    BIGINT      NOT NULL COMMENT 'Group ID',
    `user_id`     BIGINT      NOT NULL COMMENT 'User ID',
    `role`        VARCHAR(16) NOT NULL DEFAULT 'MEMBER' COMMENT 'OWNER / ADMIN / MEMBER',
    `alias`       VARCHAR(64) NULL     COMMENT 'Display alias inside group',
    `joined_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_group_user` (`group_id`, `user_id`),
    KEY `idx_member_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Group Memberships';

CREATE TABLE IF NOT EXISTS `diary_group_rel` (
    `id`          BIGINT   NOT NULL COMMENT 'Relation ID',
    `diary_id`    BIGINT   NOT NULL COMMENT 'Diary ID',
    `group_id`    BIGINT   NOT NULL COMMENT 'Group ID',
    `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_diary_group` (`diary_id`, `group_id`),
    KEY `idx_rel_group_created` (`group_id`, `created_at` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Diary to Group Visibility Mapping';

CREATE TABLE IF NOT EXISTS `group_invite` (
    `id`           BIGINT      NOT NULL COMMENT 'Invite ID',
    `group_id`     BIGINT      NOT NULL COMMENT 'Group ID',
    `inviter_id`   BIGINT      NOT NULL COMMENT 'Inviter User ID',
    `invite_code`  VARCHAR(16) NOT NULL COMMENT 'Short invite code (fits wxacode 32-byte scene)',
    `expire_at`    DATETIME    NOT NULL COMMENT 'Expiration time',
    `max_uses`     INT         NOT NULL DEFAULT 20 COMMENT 'Max join count (0 = unlimited)',
    `used_count`   INT         NOT NULL DEFAULT 0 COMMENT 'Current used count',
    `status`       TINYINT     NOT NULL DEFAULT 1 COMMENT '1:Valid 0:Revoked',
    `created_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_invite_code` (`invite_code`),
    KEY `idx_invite_group` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Group Invitations';

CREATE TABLE IF NOT EXISTS `diary_comment` (
    `id`               BIGINT       NOT NULL COMMENT 'Comment ID',
    `diary_id`         BIGINT       NOT NULL COMMENT 'Diary ID',
    `group_id`         BIGINT       NOT NULL COMMENT 'Group scope of comment',
    `user_id`          BIGINT       NOT NULL COMMENT 'Commenter User ID',
    `reply_to_user_id` BIGINT       NULL     COMMENT 'Target User ID if replying',
    `content`          VARCHAR(500) NOT NULL COMMENT 'Comment content',
    `audit_status`     VARCHAR(16)  NOT NULL DEFAULT 'PASS' COMMENT 'PENDING / PASS / REJECT',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_comment_diary_group` (`diary_id`, `group_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Diary Comments';

CREATE TABLE IF NOT EXISTS `diary_reaction` (
    `id`          BIGINT      NOT NULL COMMENT 'Reaction ID',
    `diary_id`    BIGINT      NOT NULL COMMENT 'Diary ID',
    `group_id`    BIGINT      NOT NULL COMMENT 'Group scope',
    `user_id`     BIGINT      NOT NULL COMMENT 'User ID',
    `emoji`       VARCHAR(32) NOT NULL DEFAULT 'like' COMMENT 'Reaction key e.g. like/hug/cheer',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_reaction_unique` (`diary_id`, `group_id`, `user_id`, `emoji`),
    KEY `idx_reaction_diary` (`diary_id`, `group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Diary Reactions';

CREATE TABLE IF NOT EXISTS `media_file` (
    `id`           BIGINT       NOT NULL COMMENT 'Media ID',
    `user_id`      BIGINT       NOT NULL COMMENT 'Uploader User ID',
    `oss_key`      VARCHAR(512) NOT NULL COMMENT 'Object key in private bucket',
    `media_type`   VARCHAR(16)  NOT NULL DEFAULT 'IMAGE' COMMENT 'IMAGE / AUDIO / VIDEO',
    `size_bytes`   BIGINT       NULL     COMMENT 'File size in bytes',
    `audit_status` VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING / PASS / REJECT',
    `wx_trace_id`  VARCHAR(128) NULL     COMMENT 'WeChat mediaCheckAsync trace_id',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_media_user` (`user_id`),
    KEY `idx_media_trace` (`wx_trace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Uploaded Media Audit Registry';
