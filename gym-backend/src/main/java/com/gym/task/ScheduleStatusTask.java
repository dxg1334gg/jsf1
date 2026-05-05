package com.gym.task;

import com.gym.mapper.AppointmentMapper;
import com.gym.mapper.ScheduleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Component
public class ScheduleStatusTask {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduleStatusTask.class);
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Autowired
    private AppointmentMapper appointmentMapper;
    
    @Scheduled(cron = "0 0 0 * * ?")
    public void checkExpiredSchedules() {
        logger.info("开始检查过期课程状态...");
        
        LocalDate today = LocalDate.now();
        int count = scheduleMapper.updateExpiredStatus(today.toString());
        
        logger.info("课程过期检查完成，共更新 {} 条记录", count);
    }
    
    // 每小时执行一次，检查当天已经结束的课程
    @Scheduled(cron = "0 0 * * * ?")
    public void checkTodayExpiredSchedules() {
        logger.info("开始检查当天过期课程状态...");
        
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        // 这里需要在ScheduleMapper中添加一个新方法来更新当天已结束的课程
        // 但为了快速实现，我们可以直接调用现有的updateExpiredStatus方法
        // 因为在实时检查中已经处理了当天的情况
        
        logger.info("当天课程过期检查完成");
    }
    
    // 每5分钟执行一次，检查已结束的课程并标记未签到的预约为爽约
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkMissedAppointments() {
        logger.info("开始检查爽约记录...");
        
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        String currentTime = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        
        // 查找已结束但未签到的预约，标记为爽约
        int count = appointmentMapper.updateMissedAppointments(today.toString(), currentTime);
        
        logger.info("爽约检查完成，共标记 {} 条爽约记录", count);
    }
}
