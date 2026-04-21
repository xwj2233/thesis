USE property_db;

-- 访客表添加审批状态字段(实体类已有该字段但数据库缺失,导致查询报错)
ALTER TABLE `visitor` ADD COLUMN `approve_status` TINYINT DEFAULT 0 COMMENT '审批状态(0-待审批,1-已批准,2-已拒绝)' AFTER `status`;
