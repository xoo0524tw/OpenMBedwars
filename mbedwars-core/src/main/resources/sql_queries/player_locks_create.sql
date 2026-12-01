-- Create table
CREATE TABLE IF NOT EXISTS `{table}`
(
    `player_uuid`
        CHAR (36)
        CHARACTER SET ascii
        COLLATE ascii_bin
        NOT NULL,
    `server_name`
        VARCHAR (100)
        CHARACTER SET utf8
        COLLATE utf8_bin
        NOT NULL,
    PRIMARY KEY (`player_uuid`)
);