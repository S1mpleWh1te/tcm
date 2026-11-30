-- ============================================================
-- TCM 会员管理系统 数据结构修复脚本
-- 生成时间：2025-11-30
-- 说明：可在已有数据的库上重复执行；执行前请先备份。
--   mysql -uroot -p tcm < db/migration_20251130_bugfix.sql
-- ============================================================

-- 1. 金额字段统一为 decimal(16,2)，避免小数被截断
ALTER TABLE `member`
    MODIFY COLUMN `balance` DECIMAL(16,2) NOT NULL DEFAULT 0.00;

ALTER TABLE `member_consume_record`
    MODIFY COLUMN `consume_price` DECIMAL(16,2) NOT NULL DEFAULT 0.00,
    MODIFY COLUMN `before_balance` DECIMAL(16,2) NOT NULL DEFAULT 0.00,
    MODIFY COLUMN `after_balance` DECIMAL(16,2) NOT NULL DEFAULT 0.00;

-- 2. 允许会员没有医保卡：记录表 card_id 可空（否则无卡会员无法消费/充值）
ALTER TABLE `member_consume_record`
    MODIFY COLUMN `card_id` VARCHAR(64) NULL;
ALTER TABLE `member_recharge_record`
    MODIFY COLUMN `card_id` VARCHAR(128) NULL;
ALTER TABLE `revoke_record`
    MODIFY COLUMN `card_id` VARCHAR(64) NULL;

-- 3. 去掉消费流水的秒级唯一索引：同一秒内可以发生多笔消费
--    （原索引会导致第二笔消费直接失败）
SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'member_consume_record'
      AND index_name = 'record_time_bin_UNIQUE'
);
SET @sql := IF(@idx_exists > 0,
    'ALTER TABLE `member_consume_record` DROP INDEX `record_time_bin_UNIQUE`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 流水按时间查询的普通索引（非唯一）
SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'member_consume_record'
      AND index_name = 'idx_consume_record_time_bin'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `member_consume_record` ADD INDEX `idx_consume_record_time_bin` (`record_time_bin`)',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 诊疗项目编号唯一，避免同编号多条记录导致 getOne 抛异常
--    若历史数据中已存在重复编号，脚本会跳过建索引，请先人工清理重复数据
SET @dup_program := (
    SELECT COUNT(*) FROM (
        SELECT `program_no` FROM `program_info`
        GROUP BY `program_no` HAVING COUNT(*) > 1
    ) t
);
SET @sql := IF(@dup_program = 0,
    'ALTER TABLE `program_info` ADD UNIQUE INDEX `program_no_UNIQUE` (`program_no`)',
    'SELECT ''WARNING: program_info 存在重复 program_no，未创建唯一索引'' AS msg');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
