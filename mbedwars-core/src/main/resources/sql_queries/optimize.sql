DELETE
FROM `{table_stats}`
WHERE `value` = .0;

DELETE
FROM `{table_stats}`
WHERE `key` = "bedwars:rank" OR `key` = "bedwars:cache_rank";

DELETE
FROM `{table_properties}`
WHERE `id` = "bedwars:skin_texture_last_update";

-- Might throw an error
DROP PROCEDURE IF EXISTS `mbedwars_player_stats_update`;
DROP PROCEDURE IF EXISTS `mbedwars_player_achievements_update`;
DROP PROCEDURE IF EXISTS `mbedwars_player_properties_update`;

ALTER TABLE `{table_stats}`
    DROP INDEX `player_uuid_index`,
    ADD PRIMARY KEY (`player_uuid`, `key`);

ALTER TABLE `{table_achievements}`
    DROP INDEX `player_uuid_index`,
    ADD PRIMARY KEY (`player_uuid`, `id`);

ALTER TABLE `{table_properties}`
    DROP INDEX `player_uuid_index`,
    ADD PRIMARY KEY (`player_uuid`, `id`);