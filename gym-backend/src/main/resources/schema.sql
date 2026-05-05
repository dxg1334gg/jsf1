-- 为gym_equipment表添加category和usage_guide字段
-- 注意：需要手动执行以下SQL语句
-- ALTER TABLE gym_equipment ADD COLUMN category VARCHAR(255);
-- ALTER TABLE gym_equipment ADD COLUMN usage_guide TEXT;

-- 创建器械使用记录表
CREATE TABLE gym_equipment_usage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    equipment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    username VARCHAR(255) NOT NULL,
    equipment_name VARCHAR(255) NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME,
    duration INT,
    remarks TEXT,
    create_time DATETIME NOT NULL
);

-- 添加索引
CREATE INDEX idx_equipment_usage_equipment_id ON gym_equipment_usage(equipment_id);
CREATE INDEX idx_equipment_usage_user_id ON gym_equipment_usage(user_id);
CREATE INDEX idx_equipment_usage_start_time ON gym_equipment_usage(start_time);
