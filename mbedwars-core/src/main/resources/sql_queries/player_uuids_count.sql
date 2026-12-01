SELECT COUNT(*)
FROM (SELECT DISTINCT *
      FROM (SELECT `player_uuid`
            FROM `{table_stats}`
            UNION ALL
            SELECT `player_uuid`
            FROM `{table_properties}`
            UNION ALL
            SELECT `player_uuid`
            FROM `{table_achievements}`) AS `player_uuid`) AS `count`;