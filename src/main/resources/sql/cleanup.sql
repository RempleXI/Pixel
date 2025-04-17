USE pixel_demo_db;

-- 先删除引用其他表的表
DROP TABLE IF EXISTS storage; -- 首先删除引用 material 表的 storage 表
DROP TABLE IF EXISTS audit;    -- 然后删除引用 account 和 material 表的 audit 表
DROP TABLE IF EXISTS purchase;  -- 然后删除引用 account 和 material 表的 purchase 表
DROP TABLE IF EXISTS comment;   -- 然后删除引用 account 和 material 表的 comment 表

-- 最后删除其他表
DROP TABLE IF EXISTS material;
DROP TABLE IF EXISTS account;
DROP TABLE IF EXISTS material_category;  -- 分类表最后删除，因为它不依赖于其他表
