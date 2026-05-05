-- =============================================
-- 健身房管理系统数据库脚本
-- 数据库名称: gym_management
-- 创建时间: 2024
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS gym_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE gym_management;

-- =============================================
-- 1. 用户表
-- =============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    role VARCHAR(20) NOT NULL DEFAULT 'member' COMMENT '角色(admin/staff/coach/member)',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户表测试数据 (密码均为123456，使用BCrypt加密)
INSERT INTO sys_user (username, password, real_name, phone, email, avatar, role, status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '系统管理员', '13800138000', 'admin@gym.com', NULL, 'admin', 1),
('staff01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '张前台', '13800138001', 'staff01@gym.com', NULL, 'staff', 1),
('staff02', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '李前台', '13800138002', 'staff02@gym.com', NULL, 'staff', 1),
('coach01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '王教练', '13800138003', 'coach01@gym.com', NULL, 'coach', 1),
('coach02', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '刘教练', '13800138004', 'coach02@gym.com', NULL, 'coach', 1),
('coach03', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '陈教练', '13800138005', 'coach03@gym.com', NULL, 'coach', 1),
('coach04', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '赵教练', '13800138006', 'coach04@gym.com', NULL, 'coach', 1),
('coach05', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '孙教练', '13800138007', 'coach05@gym.com', NULL, 'coach', 1),
('member01', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '周会员', '13900139001', 'member01@qq.com', NULL, 'member', 1),
('member02', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '吴会员', '13900139002', 'member02@qq.com', NULL, 'member', 1),
('member03', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '郑会员', '13900139003', 'member03@qq.com', NULL, 'member', 1),
('member04', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '王会员', '13900139004', 'member04@qq.com', NULL, 'member', 1),
('member05', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '李会员', '13900139005', 'member05@qq.com', NULL, 'member', 1),
('member06', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '张会员', '13900139006', 'member06@qq.com', NULL, 'member', 1),
('member07', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '刘会员', '13900139007', 'member07@qq.com', NULL, 'member', 1),
('member08', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '陈会员', '13900139008', 'member08@qq.com', NULL, 'member', 1),
('member09', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '杨会员', '13900139009', 'member09@qq.com', NULL, 'member', 1),
('member10', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '黄会员', '13900139010', 'member10@qq.com', NULL, 'member', 1),
('member11', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '赵会员', '13900139011', 'member11@qq.com', NULL, 'member', 1),
('member12', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3pPTCGNljPe.ZdWuoLPm', '孙会员', '13900139012', 'member12@qq.com', NULL, 'member', 1);

-- =============================================
-- 2. 会员卡类型表
-- =============================================
DROP TABLE IF EXISTS gym_card_type;
CREATE TABLE gym_card_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '类型名称',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    duration_days INT NOT NULL COMMENT '有效天数',
    discount DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡类型表';

-- 会员卡类型测试数据
INSERT INTO gym_card_type (name, price, duration_days, discount, description, status) VALUES
('月卡', 199.00, 30, 1.00, '适合短期体验的会员，有效期为30天', 1),
('季卡', 499.00, 90, 0.85, '季度会员卡，享受85折优惠，有效期为90天', 1),
('半年卡', 899.00, 180, 0.80, '半年会员卡，享受8折优惠，有效期为180天', 1),
('年卡', 1599.00, 365, 0.75, '年度会员卡，享受75折优惠，有效期为365天', 1),
('至尊卡', 2999.00, 730, 0.70, '两年至尊会员卡，享受7折优惠，有效期为730天', 1),
('私教卡', 3999.00, 365, 1.00, '私教专属会员卡，包含一定数量的私教课程', 1);

-- =============================================
-- 3. 会员表
-- =============================================
DROP TABLE IF EXISTS gym_member;
CREATE TABLE gym_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '关联用户ID',
    member_no VARCHAR(20) NOT NULL COMMENT '会员编号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) DEFAULT '男' COMMENT '性别',
    phone VARCHAR(20) COMMENT '手机号',
    card_type_id BIGINT COMMENT '会员卡类型ID',
    card_no VARCHAR(50) COMMENT '会员卡号',
    start_date DATE COMMENT '会员卡开始日期',
    end_date DATE COMMENT '会员卡结束日期',
    status TINYINT DEFAULT 1 COMMENT '状态(0冻结1正常2过期)',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    avatar VARCHAR(255) COMMENT '头像',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_member_no (member_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 会员测试数据
INSERT INTO gym_member (user_id, member_no, name, gender, phone, card_type_id, card_no, start_date, end_date, status, balance) VALUES
(9, 'M202401001', '周会员', '男', '13900139001', 4, 'C202401001', '2024-01-01', '2024-12-31', 1, 500.00),
(10, 'M202401002', '吴会员', '女', '13900139002', 3, 'C202401002', '2024-01-15', '2024-07-15', 1, 300.00),
(11, 'M202401003', '郑会员', '男', '13900139003', 5, 'C202401003', '2024-02-01', '2026-02-01', 1, 1000.00),
(12, 'M202401004', '王会员', '女', '13900139004', 2, 'C202401004', '2024-02-15', '2024-05-15', 1, 200.00),
(13, 'M202401005', '李会员', '男', '13900139005', 4, 'C202401005', '2024-03-01', '2025-03-01', 1, 800.00),
(14, 'M202401006', '张会员', '女', '13900139006', 1, 'C202401006', '2024-03-15', '2024-04-15', 2, 100.00),
(15, 'M202401007', '刘会员', '男', '13900139007', 6, 'C202401007', '2024-04-01', '2025-04-01', 1, 2000.00),
(16, 'M202401008', '陈会员', '女', '13900139008', 3, 'C202401008', '2024-04-15', '2024-10-15', 1, 400.00),
(17, 'M202401009', '杨会员', '男', '13900139009', 4, 'C202401009', '2024-05-01', '2025-05-01', 1, 600.00),
(18, 'M202401010', '黄会员', '女', '13900139010', 2, 'C202401010', '2024-05-15', '2024-08-15', 1, 350.00),
(19, 'M202401011', '赵会员', '男', '13900139011', 5, 'C202401011', '2024-06-01', '2026-06-01', 1, 1500.00),
(20, 'M202401012', '孙会员', '女', '13900139012', 1, 'C202401012', '2024-06-15', '2024-07-15', 0, 50.00);

-- =============================================
-- 4. 教练表
-- =============================================
DROP TABLE IF EXISTS gym_coach;
CREATE TABLE gym_coach (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '关联用户ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) DEFAULT '男' COMMENT '性别',
    phone VARCHAR(20) COMMENT '手机号',
    specialty VARCHAR(200) COMMENT '专长',
    introduction TEXT COMMENT '简介',
    photo VARCHAR(255) COMMENT '照片',
    status TINYINT DEFAULT 1 COMMENT '状态(0离职1在职)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- 教练测试数据
INSERT INTO gym_coach (user_id, name, gender, phone, specialty, introduction, status) VALUES
(4, '王教练', '男', '13800138003', '瑜伽、普拉提', '国家一级瑜伽教练，从业10年，擅长哈他瑜伽、空中瑜伽、普拉提等多种课程。曾获得全国瑜伽大赛冠军。', 1),
(5, '刘教练', '女', '13800138004', '动感单车、有氧操', '专业动感单车教练，从业8年，课程风格热情奔放，深受会员喜爱。', 1),
(6, '陈教练', '男', '13800138005', '力量训练、健美', '前国家队健美运动员，从业12年，擅长增肌减脂训练，帮助众多会员实现身材蜕变。', 1),
(7, '赵教练', '女', '13800138006', '舞蹈、形体塑造', '专业舞蹈教练，从业6年，擅长爵士舞、拉丁舞、形体塑造等课程。', 1),
(8, '孙教练', '男', '13800138007', '拳击、格斗', '专业拳击教练，从业9年，曾获得省级拳击比赛冠军，擅长拳击、散打、MMA等格斗项目。', 1);

-- =============================================
-- 5. 课程表
-- =============================================
DROP TABLE IF EXISTS gym_course;
CREATE TABLE gym_course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    description TEXT COMMENT '课程描述',
    duration INT NOT NULL COMMENT '时长(分钟)',
    max_people INT DEFAULT 20 COMMENT '最大人数',
    image VARCHAR(255) COMMENT '课程图片',
    status TINYINT DEFAULT 1 COMMENT '状态(0下架1上架)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 课程测试数据
INSERT INTO gym_course (name, description, duration, max_people, status) VALUES
('哈他瑜伽', '哈他瑜伽是最流行的瑜伽流派之一，适合所有水平的练习者。通过体式练习和呼吸控制，帮助您放松身心，提高身体柔韧性。', 60, 15, 1),
('动感单车', '高强度的有氧运动课程，跟随音乐节奏骑行，燃烧脂肪，增强心肺功能。适合想要快速减脂的会员。', 45, 25, 1),
('力量训练', '专业的力量训练课程，针对不同肌群进行训练，帮助您增肌塑形。教练会根据个人情况制定训练计划。', 60, 10, 1),
('爵士舞', '充满活力的舞蹈课程，学习最新的爵士舞动作，提高身体协调性，释放压力。', 50, 20, 1),
('拳击基础', '学习拳击的基本技巧，包括出拳、防守、步法等。既能锻炼身体，又能学习防身技能。', 60, 12, 1),
('普拉提', '普拉提是一种低冲击的运动方式，专注于核心力量训练，改善体态，预防腰背疼痛。', 50, 15, 1),
('有氧操', '跟随动感的音乐，进行全身有氧运动，燃烧卡路里，提高心肺功能。适合所有健身水平。', 45, 30, 1),
('拉丁舞', '学习桑巴、恰恰、伦巴等拉丁舞，感受热情奔放的舞蹈魅力，同时锻炼身体。', 60, 18, 1),
('空中瑜伽', '使用吊床辅助进行瑜伽练习，可以完成更多高难度体式，增强核心力量和柔韧性。', 60, 10, 1),
('格斗训练', '综合格斗训练课程，包括拳击、散打、柔术等多种格斗技术，全面提高身体素质。', 75, 8, 1);

-- =============================================
-- 6. 排课表
-- =============================================
DROP TABLE IF EXISTS gym_schedule;
CREATE TABLE gym_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    schedule_date DATE NOT NULL COMMENT '排课日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    venue VARCHAR(100) COMMENT '场地',
    max_people INT DEFAULT 20 COMMENT '最大人数',
    current_people INT DEFAULT 0 COMMENT '当前预约人数',
    status TINYINT DEFAULT 1 COMMENT '状态(0已取消1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排课表';

-- 排课测试数据（最近一周的排课）
INSERT INTO gym_schedule (course_id, coach_id, schedule_date, start_time, end_time, venue, max_people, current_people, status) VALUES
(1, 1, CURDATE(), '09:00:00', '10:00:00', '瑜伽室A', 15, 8, 1),
(2, 2, CURDATE(), '10:00:00', '10:45:00', '单车房', 25, 20, 1),
(3, 3, CURDATE(), '14:00:00', '15:00:00', '力量训练区', 10, 6, 1),
(4, 4, CURDATE(), '15:00:00', '15:50:00', '舞蹈室', 20, 12, 1),
(5, 5, CURDATE(), '18:00:00', '19:00:00', '拳击室', 12, 10, 1),
(6, 1, CURDATE(), '19:00:00', '19:50:00', '瑜伽室B', 15, 5, 1),
(7, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '09:45:00', '有氧操房', 30, 25, 1),
(8, 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '11:00:00', '舞蹈室', 18, 14, 1),
(9, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '15:00:00', '瑜伽室A', 10, 8, 1),
(10, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:00:00', '16:15:00', '拳击室', 8, 6, 1),
(1, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00', '10:00:00', '瑜伽室A', 15, 10, 1),
(2, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:00:00', '10:45:00', '单车房', 25, 22, 1),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00:00', '15:00:00', '力量训练区', 10, 8, 1),
(4, 4, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '15:00:00', '15:50:00', '舞蹈室', 20, 15, 1),
(5, 5, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '18:00:00', '19:00:00', '拳击室', 12, 11, 1),
(6, 1, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '09:00:00', '09:50:00', '瑜伽室B', 15, 7, 1),
(7, 2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00:00', '10:45:00', '有氧操房', 30, 28, 1),
(8, 4, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:00:00', '15:00:00', '舞蹈室', 18, 16, 1),
(9, 1, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '15:00:00', '16:00:00', '瑜伽室A', 10, 9, 1),
(10, 5, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '18:00:00', '19:15:00', '拳击室', 8, 7, 1);

-- =============================================
-- 7. 器械表
-- =============================================
DROP TABLE IF EXISTS gym_equipment;
CREATE TABLE gym_equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '器械名称',
    model VARCHAR(100) COMMENT '型号',
    purchase_date DATE COMMENT '购买日期',
    price DECIMAL(10,2) COMMENT '价格',
    status TINYINT DEFAULT 1 COMMENT '状态(0维修中1正常2报废)',
    image VARCHAR(255) COMMENT '图片',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='器械表';

-- 器械测试数据
INSERT INTO gym_equipment (name, model, purchase_date, price, status, remark) VALUES
('跑步机', 'Technogym Run Personal', '2023-01-15', 35000.00, 1, '意大利进口高端跑步机'),
('跑步机', 'Technogym Run Personal', '2023-01-15', 35000.00, 1, '意大利进口高端跑步机'),
('跑步机', 'Life Fitness T5', '2022-06-20', 28000.00, 1, '美国力健商用跑步机'),
('跑步机', 'Life Fitness T5', '2022-06-20', 28000.00, 0, '美国力健商用跑步机，正在维修'),
('椭圆机', 'Precor EFX 835', '2023-03-10', 25000.00, 1, '美国必确椭圆机'),
('椭圆机', 'Precor EFX 835', '2023-03-10', 25000.00, 1, '美国必确椭圆机'),
('动感单车', 'Schwinn IC4', '2022-09-05', 8000.00, 1, '美国施文动感单车'),
('动感单车', 'Schwinn IC4', '2022-09-05', 8000.00, 1, '美国施文动感单车'),
('动感单车', 'Schwinn IC4', '2022-09-05', 8000.00, 1, '美国施文动感单车'),
('动感单车', 'Schwinn IC4', '2022-09-05', 8000.00, 1, '美国施文动感单车'),
('动感单车', 'Schwinn IC4', '2022-09-05', 8000.00, 1, '美国施文动感单车'),
('史密斯机', 'Hammer Strength', '2023-02-20', 45000.00, 1, '美国汉默力量史密斯机'),
('龙门架', 'Life Fitness Pro2', '2023-02-20', 38000.00, 1, '美国力健龙门架'),
('哑铃套装', 'Rubber Dumbbell Set', '2022-08-15', 15000.00, 1, '橡胶哑铃套装2.5-40kg'),
('杠铃套装', 'Olympic Barbell Set', '2022-08-15', 12000.00, 1, '奥林匹克杠铃套装'),
('卧推凳', 'Adjustable Bench', '2022-07-10', 5000.00, 1, '可调节卧推凳'),
('卧推凳', 'Adjustable Bench', '2022-07-10', 5000.00, 1, '可调节卧推凳'),
('坐姿推胸机', 'Hammer Strength', '2023-04-05', 22000.00, 1, '美国汉默力量坐姿推胸机'),
('高位下拉机', 'Life Fitness Pro2', '2023-04-05', 18000.00, 1, '美国力健高位下拉机'),
('坐姿划船机', 'Life Fitness Pro2', '2023-04-05', 18000.00, 0, '美国力健坐姿划船机，正在维修'),
('腿举机', 'Hammer Strength', '2023-05-10', 28000.00, 1, '美国汉默力量腿举机'),
('腿弯举机', 'Life Fitness Pro2', '2023-05-10', 15000.00, 1, '美国力健腿弯举机'),
('拳击沙袋', 'Everlast Heavy Bag', '2022-10-20', 3000.00, 1, '美国Everlast拳击沙袋'),
('拳击沙袋', 'Everlast Heavy Bag', '2022-10-20', 3000.00, 2, '美国Everlast拳击沙袋，已报废'),
('速度球', 'Speed Bag Platform', '2022-10-20', 2000.00, 1, '速度球训练台');

-- =============================================
-- 8. 维修记录表
-- =============================================
DROP TABLE IF EXISTS gym_equipment_repair;
CREATE TABLE gym_equipment_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    equipment_id BIGINT NOT NULL COMMENT '器械ID',
    fault_desc VARCHAR(500) NOT NULL COMMENT '故障描述',
    repair_date DATE COMMENT '维修日期',
    cost DECIMAL(10,2) COMMENT '维修费用',
    status TINYINT DEFAULT 0 COMMENT '状态(0维修中1已完成)',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- 维修记录测试数据
INSERT INTO gym_equipment_repair (equipment_id, fault_desc, repair_date, cost, status, remark) VALUES
(4, '跑步机履带打滑，需要更换履带', '2024-03-15', 2000.00, 0, '已联系厂家，等待配件'),
(20, '坐姿划船机钢丝绳断裂', '2024-03-18', 800.00, 0, '已购买配件，正在维修'),
(24, '拳击沙袋外皮破损严重', '2024-02-20', 500.00, 1, '已更换新沙袋'),
(3, '跑步机显示屏不亮', '2024-01-10', 1500.00, 1, '更换显示屏主板'),
(13, '龙门架滑轮卡顿', '2024-02-05', 300.00, 1, '清洁润滑滑轮');

-- =============================================
-- 9. 预约表
-- =============================================
DROP TABLE IF EXISTS gym_appointment;
CREATE TABLE gym_appointment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    schedule_id BIGINT NOT NULL COMMENT '排课ID',
    appointment_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    status TINYINT DEFAULT 1 COMMENT '状态(0已取消1已预约2已签到)',
    sign_time DATETIME COMMENT '签到时间',
    check_in_status TINYINT DEFAULT 0 COMMENT '签到状态(0未签到1已签到)',
    check_in_time DATETIME COMMENT '签到确认时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 预约测试数据
INSERT INTO gym_appointment (member_id, schedule_id, appointment_time, status, sign_time) VALUES
(1, 1, '2024-03-20 08:30:00', 2, '2024-03-20 08:55:00'),
(2, 1, '2024-03-20 08:35:00', 2, '2024-03-20 08:50:00'),
(3, 2, '2024-03-20 09:30:00', 2, '2024-03-20 09:55:00'),
(4, 2, '2024-03-20 09:35:00', 1, NULL),
(5, 3, '2024-03-20 13:00:00', 1, NULL),
(6, 4, '2024-03-20 14:00:00', 0, NULL),
(7, 5, '2024-03-20 17:00:00', 1, NULL),
(8, 6, '2024-03-20 18:00:00', 1, NULL),
(1, 7, '2024-03-21 08:30:00', 1, NULL),
(2, 8, '2024-03-21 09:00:00', 1, NULL),
(3, 9, '2024-03-21 13:00:00', 1, NULL),
(4, 10, '2024-03-21 14:00:00', 1, NULL),
(5, 11, '2024-03-22 08:30:00', 1, NULL),
(6, 12, '2024-03-22 09:00:00', 1, NULL),
(7, 13, '2024-03-22 13:00:00', 1, NULL),
(8, 14, '2024-03-22 14:00:00', 1, NULL),
(9, 1, '2024-03-20 08:40:00', 2, '2024-03-20 08:58:00'),
(10, 2, '2024-03-20 09:40:00', 2, '2024-03-20 09:52:00'),
(11, 3, '2024-03-20 13:10:00', 1, NULL),
(12, 4, '2024-03-20 14:10:00', 1, NULL);

-- =============================================
-- 10. 收费记录表
-- =============================================
DROP TABLE IF EXISTS gym_payment;
CREATE TABLE gym_payment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    type VARCHAR(20) NOT NULL COMMENT '类型(card/renew/private/product)',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    payment_method VARCHAR(20) DEFAULT 'cash' COMMENT '支付方式',
    description VARCHAR(500) COMMENT '描述',
    operator_id BIGINT COMMENT '操作员ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收费记录表';

-- 收费记录测试数据
INSERT INTO gym_payment (member_id, type, amount, payment_method, description, operator_id, create_time) VALUES
(1, 'card', 1599.00, 'wechat', '办理年卡', 2, '2024-01-01 10:00:00'),
(2, 'card', 899.00, 'alipay', '办理半年卡', 2, '2024-01-15 11:00:00'),
(3, 'card', 2999.00, 'cash', '办理至尊卡', 2, '2024-02-01 09:30:00'),
(4, 'card', 499.00, 'wechat', '办理季卡', 2, '2024-02-15 14:00:00'),
(5, 'card', 1599.00, 'alipay', '办理年卡', 2, '2024-03-01 10:30:00'),
(6, 'card', 199.00, 'cash', '办理月卡', 2, '2024-03-15 15:00:00'),
(7, 'card', 3999.00, 'wechat', '办理私教卡', 2, '2024-04-01 09:00:00'),
(8, 'card', 899.00, 'alipay', '办理半年卡', 2, '2024-04-15 11:30:00'),
(1, 'renew', 1599.00, 'wechat', '年卡续费', 2, '2024-06-01 10:00:00'),
(2, 'renew', 899.00, 'alipay', '半年卡续费', 2, '2024-07-15 11:00:00'),
(1, 'private', 500.00, 'wechat', '购买私教课程10节', 2, '2024-02-20 14:00:00'),
(3, 'private', 800.00, 'cash', '购买私教课程20节', 2, '2024-03-10 15:00:00'),
(5, 'product', 200.00, 'alipay', '购买蛋白粉', 2, '2024-03-20 16:00:00'),
(7, 'product', 150.00, 'wechat', '购买运动毛巾', 2, '2024-04-05 17:00:00'),
(9, 'card', 1599.00, 'wechat', '办理年卡', 2, '2024-05-01 10:00:00'),
(10, 'card', 499.00, 'alipay', '办理季卡', 2, '2024-05-15 11:00:00'),
(11, 'card', 2999.00, 'cash', '办理至尊卡', 2, '2024-06-01 09:30:00'),
(12, 'card', 199.00, 'wechat', '办理月卡', 2, '2024-06-15 14:00:00'),
(4, 'renew', 499.00, 'alipay', '季卡续费', 2, '2024-05-15 10:00:00'),
(6, 'renew', 499.00, 'cash', '月卡续费升级季卡', 2, '2024-04-15 11:00:00');

-- =============================================
-- 11. 操作日志表
-- =============================================
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作名称',
    method VARCHAR(200) COMMENT '方法名',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    status TINYINT DEFAULT 1 COMMENT '状态(0失败1成功)',
    error_msg TEXT COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 操作日志测试数据
INSERT INTO sys_operation_log (user_id, username, operation, method, ip, status, create_time) VALUES
(1, 'admin', '用户登录', 'login', '127.0.0.1', 1, '2024-03-20 08:00:00'),
(2, 'staff01', '用户登录', 'login', '127.0.0.1', 1, '2024-03-20 08:05:00'),
(2, 'staff01', '新增会员', 'addMember', '127.0.0.1', 1, '2024-03-20 09:00:00'),
(2, 'staff01', '会员续费', 'renewMember', '127.0.0.1', 1, '2024-03-20 10:00:00'),
(1, 'admin', '新增课程', 'addCourse', '127.0.0.1', 1, '2024-03-20 11:00:00'),
(1, 'admin', '新增教练', 'addCoach', '127.0.0.1', 1, '2024-03-20 14:00:00'),
(2, 'staff01', '新增排课', 'addSchedule', '127.0.0.1', 1, '2024-03-20 15:00:00'),
(1, 'admin', '新增器械', 'addEquipment', '127.0.0.1', 1, '2024-03-20 16:00:00'),
(9, 'member01', '用户登录', 'login', '127.0.0.1', 1, '2024-03-20 17:00:00'),
(9, 'member01', '预约课程', 'appointment', '127.0.0.1', 1, '2024-03-20 17:05:00'),
(9, 'member01', '签到', 'signIn', '127.0.0.1', 1, '2024-03-20 17:30:00'),
(2, 'staff01', '用户登出', 'logout', '127.0.0.1', 1, '2024-03-20 18:00:00'),
(1, 'admin', '用户登出', 'logout', '127.0.0.1', 1, '2024-03-20 18:30:00');

-- =============================================
-- 创建索引
-- =============================================
CREATE INDEX idx_member_user_id ON gym_member(user_id);
CREATE INDEX idx_member_card_type ON gym_member(card_type_id);
CREATE INDEX idx_schedule_course ON gym_schedule(course_id);
CREATE INDEX idx_schedule_coach ON gym_schedule(coach_id);
CREATE INDEX idx_schedule_date ON gym_schedule(schedule_date);
CREATE INDEX idx_appointment_member ON gym_appointment(member_id);
CREATE INDEX idx_appointment_schedule ON gym_appointment(schedule_id);
CREATE INDEX idx_payment_member ON gym_payment(member_id);
CREATE INDEX idx_payment_time ON gym_payment(create_time);
CREATE INDEX idx_equipment_status ON gym_equipment(status);
CREATE INDEX idx_repair_equipment ON gym_equipment_repair(equipment_id);
CREATE INDEX idx_log_user ON sys_operation_log(user_id);
CREATE INDEX idx_log_time ON sys_operation_log(create_time);
