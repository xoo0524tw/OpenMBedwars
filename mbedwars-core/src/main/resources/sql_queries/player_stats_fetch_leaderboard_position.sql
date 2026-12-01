SELECT `rank`
FROM (SELECT `player_uuid`,
             @rank := @rank+1 AS `rank`
      FROM `{table}`
      WHERE `key` = ?
      ORDER BY `value` DESC) AS T, (SELECT @rank := 0) R /* Reset variable */
WHERE T.`player_uuid` = ?