-- CATE 1.1.2 → 1.1.3: upgrade existing 1.1.2 databases only, not fresh installs.
-- Repeatable: do not reset chosen nicknames, login names, IDs or timestamps.
USE `cate_demo_v112`;
SET NAMES utf8mb4;
SET @add_nickname = IF(EXISTS (
  SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
    AND table_name = 'consumer' AND column_name = 'nickname'
), 'DO 0', 'ALTER TABLE consumer ADD COLUMN nickname VARCHAR(32) NULL COMMENT ''公开昵称'' AFTER username');
PREPARE add_nickname FROM @add_nickname;
EXECUTE add_nickname;
DEALLOCATE PREPARE add_nickname;

UPDATE consumer
SET nickname = CONCAT('美食用户', id), update_time = update_time
WHERE nickname IS NULL OR nickname = '';

SET @finish_nickname = IF(EXISTS (
  SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
    AND table_name = 'consumer' AND column_name = 'nickname' AND is_nullable = 'YES'
), 'ALTER TABLE consumer MODIFY nickname VARCHAR(32) NOT NULL COMMENT ''公开昵称'',
   MODIFY username VARCHAR(64) NOT NULL COMMENT ''登录账号（不可修改）''', 'DO 0');
PREPARE finish_nickname FROM @finish_nickname;
EXECUTE finish_nickname;
DEALLOCATE PREPARE finish_nickname;
