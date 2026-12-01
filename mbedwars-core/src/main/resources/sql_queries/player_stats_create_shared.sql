-- Create table
CREATE TABLE IF NOT EXISTS `{table}`
(
    `player_uuid`
        CHAR (36)
        CHARACTER SET ascii
        COLLATE ascii_bin
        NOT NULL,
    `key`
        VARCHAR (50)
        CHARACTER SET ascii
        COLLATE ascii_bin
        NOT NULL,
    `value`
        DECIMAL (20, 5)
        NOT NULL,
    PRIMARY KEY (`player_uuid`, `key`),
    INDEX `ranking_index` (`key`, `value` DESC)
);