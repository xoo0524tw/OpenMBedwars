-- Create table
CREATE TABLE IF NOT EXISTS `{table}`
(
    `player_uuid` CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    `id` VARCHAR(50) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    `value` VARCHAR(8192) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    PRIMARY KEY (`player_uuid`, `id`)
);

-- Increase value size
ALTER TABLE `{table}`
    MODIFY COLUMN `value` VARCHAR(8192) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL;

-- Create player names table
-- We can't use the properties table as we need to index the name (for which the property column is too large)
CREATE TABLE IF NOT EXISTS `{table_names}`
(
    `player_uuid` CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    `username` VARCHAR(16) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    UNIQUE (`username`) USING BTREE
);