-- Test table
CREATE TABLE IF NOT EXISTS `{table}`
(
    `random` VARCHAR (100)
);

INSERT INTO `{table}` VALUES ("TEST");

DELETE FROM `{table}`;

DROP TABLE IF EXISTS `{table}`;

-- Test stored procedure
DROP PROCEDURE IF EXISTS `mbedwars_test`;

CREATE PROCEDURE `mbedwars_test` ()
BEGIN
END;

CALL `mbedwars_test` ();

DROP PROCEDURE IF EXISTS `mbedwars_test`;