CREATE TABLE IF NOT EXISTS `{table}`
(
    `player_uuid` CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    `id` VARCHAR(50) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    `earn_date` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY `player_uuid_index` (`player_uuid`, `id`)
);