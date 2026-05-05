-- 新增排课数据 (未来一周的课程安排)
INSERT INTO gym_schedule (course_id, coach_id, schedule_date, start_time, end_time, venue, max_people, current_people, status, create_time) VALUES
-- 今天
(1, 1, CURDATE(), '09:00:00', '10:00:00', 'Yoga Room 1', 15, 0, 1, NOW()),
(2, 2, CURDATE(), '10:30:00', '11:15:00', 'Spin Room', 25, 0, 1, NOW()),
(3, 3, CURDATE(), '14:00:00', '15:00:00', 'Strength Area', 10, 0, 1, NOW()),
-- 明天
(4, 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '10:20:00', 'Dance Room', 20, 0, 1, NOW()),
(5, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:30:00', '16:30:00', 'Boxing Room', 12, 0, 1, NOW()),
(6, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '19:00:00', '19:50:00', 'Yoga Room 2', 15, 0, 1, NOW()),
-- 后天
(7, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:30:00', '09:15:00', 'Main Hall', 30, 0, 1, NOW()),
(8, 4, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:00:00', '17:00:00', 'Dance Room', 18, 0, 1, NOW()),
(9, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '18:30:00', '19:30:00', 'Aerial Yoga Room', 10, 0, 1, NOW()),
-- 第四天
(3, 3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00:00', '11:00:00', 'Strength Area', 10, 0, 1, NOW()),
(10, 5, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:30:00', '15:45:00', 'Fight Room', 8, 0, 1, NOW()),
(2, 2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '19:00:00', '19:45:00', 'Spin Room', 25, 0, 1, NOW()),
-- 第五天
(1, 1, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '09:00:00', '10:00:00', 'Yoga Room 1', 15, 0, 1, NOW()),
(4, 4, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '11:00:00', '11:50:00', 'Dance Room', 20, 0, 1, NOW()),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '15:00:00', '16:00:00', 'Strength Area', 10, 0, 1, NOW()),
-- 第六天
(5, 5, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '09:30:00', '10:30:00', 'Boxing Room', 12, 0, 1, NOW()),
(7, 2, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '16:30:00', '17:15:00', 'Main Hall', 30, 0, 1, NOW()),
(6, 1, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '18:30:00', '19:20:00', 'Yoga Room 2', 15, 0, 1, NOW()),
-- 第七天
(8, 4, DATE_ADD(CURDATE(), INTERVAL 6 DAY), '10:00:00', '11:00:00', 'Dance Room', 18, 0, 1, NOW()),
(9, 1, DATE_ADD(CURDATE(), INTERVAL 6 DAY), '14:00:00', '15:00:00', 'Aerial Yoga Room', 10, 0, 1, NOW()),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 6 DAY), '16:00:00', '17:00:00', 'Strength Area', 10, 0, 1, NOW());
