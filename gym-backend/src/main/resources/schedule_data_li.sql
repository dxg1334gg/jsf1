-- 为李四教练新增排课数据
INSERT INTO gym_schedule (course_id, coach_id, schedule_date, start_time, end_time, venue, max_people, current_people, status, create_time) VALUES
-- 今天
(1, 7, CURDATE(), '16:00:00', '17:00:00', 'Yoga Room 3', 12, 0, 1, NOW()),
(3, 7, CURDATE(), '19:00:00', '20:00:00', 'Strength Area', 8, 0, 1, NOW()),
-- 明天
(2, 7, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '08:45:00', 'Spin Room', 20, 0, 1, NOW()),
(5, 7, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:00:00', '16:00:00', 'Boxing Room', 10, 0, 1, NOW()),
-- 后天
(4, 7, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:00:00', '10:50:00', 'Dance Room', 15, 0, 1, NOW()),
(7, 7, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '18:00:00', '18:45:00', 'Main Hall', 25, 0, 1, NOW()),
-- 第四天
(6, 7, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '09:00:00', '09:50:00', 'Yoga Room 2', 12, 0, 1, NOW()),
(8, 7, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:00:00', '15:00:00', 'Dance Room', 15, 0, 1, NOW()),
-- 第五天
(9, 7, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '11:00:00', '12:00:00', 'Aerial Yoga Room', 8, 0, 1, NOW()),
(10, 7, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '16:30:00', '17:45:00', 'Fight Room', 6, 0, 1, NOW()),
-- 第六天
(1, 7, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '08:30:00', '09:30:00', 'Yoga Room 1', 12, 0, 1, NOW()),
(3, 7, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '15:30:00', '16:30:00', 'Strength Area', 8, 0, 1, NOW()),
-- 第七天
(2, 7, DATE_ADD(CURDATE(), INTERVAL 6 DAY), '10:30:00', '11:15:00', 'Spin Room', 20, 0, 1, NOW()),
(4, 7, DATE_ADD(CURDATE(), INTERVAL 6 DAY), '19:00:00', '19:50:00', 'Dance Room', 15, 0, 1, NOW());
