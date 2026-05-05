package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.Schedule;
import com.gym.mapper.ScheduleMapper;
import com.gym.service.ScheduleService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduleServiceImpl implements ScheduleService {
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Override
    public Result<PageVO<Schedule>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Schedule> list = scheduleMapper.findByPage(pageDTO.getKeyword(), pageDTO.getCoachId(), 
                pageDTO.getCourseId(), pageDTO.getStartDate(), pageDTO.getEndDate(), 
                pageDTO.getStatus(), offset, pageDTO.getPageSize());
        
        // 检查并更新过期课程状态
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalTime now = java.time.LocalTime.now();
        for (Schedule schedule : list) {
            if (schedule.getStatus() == 1 && schedule.getScheduleDate() != null) {
                // 检查是否是过去的日期
                if (schedule.getScheduleDate().isBefore(today)) {
                    scheduleMapper.updateStatus(schedule.getId(), 2);
                    schedule.setStatus(2);
                } 
                // 检查是否是今天但已经过了结束时间
                else if (schedule.getScheduleDate().isEqual(today) && schedule.getEndTime() != null && now.isAfter(schedule.getEndTime())) {
                    scheduleMapper.updateStatus(schedule.getId(), 2);
                    schedule.setStatus(2);
                }
            }
        }
        
        int total = scheduleMapper.countByPage(pageDTO.getKeyword(), pageDTO.getCoachId(), 
                pageDTO.getCourseId(), pageDTO.getStartDate(), pageDTO.getEndDate(), pageDTO.getStatus());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<List<Schedule>> getAvailable() {
        List<Schedule> list = scheduleMapper.findAvailable();
        return Result.success(list);
    }
    
    @Override
    public Result<Schedule> getById(Long id) {
        Schedule schedule = scheduleMapper.findById(id);
        if (schedule == null) {
            return Result.error("排课不存在");
        }
        
        // 检查并更新过期课程状态
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalTime now = java.time.LocalTime.now();
        if (schedule.getStatus() == 1 && schedule.getScheduleDate() != null) {
            // 检查是否是过去的日期
            if (schedule.getScheduleDate().isBefore(today)) {
                scheduleMapper.updateStatus(schedule.getId(), 2);
                schedule.setStatus(2);
            } 
            // 检查是否是今天但已经过了结束时间
            else if (schedule.getScheduleDate().isEqual(today) && schedule.getEndTime() != null && now.isAfter(schedule.getEndTime())) {
                scheduleMapper.updateStatus(schedule.getId(), 2);
                schedule.setStatus(2);
            }
        }
        
        return Result.success(schedule);
    }
    
    @Override
    public Result<Schedule> add(Schedule schedule) {
        int conflict = scheduleMapper.countCoachTimeConflict(
            schedule.getCoachId(),
            schedule.getScheduleDate().toString(),
            schedule.getStartTime().toString(),
            schedule.getEndTime().toString(),
            0L
        );
        if (conflict > 0) {
            return Result.error("该教练在此时间段已有其他课程安排，无法排课");
        }
        
        schedule.setStatus(1);
        schedule.setCurrentPeople(0);
        scheduleMapper.insert(schedule);
        return Result.success(schedule);
    }
    
    @Override
    public Result<Void> update(Schedule schedule) {
        Schedule exist = scheduleMapper.findById(schedule.getId());
        if (exist == null) {
            return Result.error("排课不存在");
        }
        
        int conflict = scheduleMapper.countCoachTimeConflict(
            schedule.getCoachId(),
            schedule.getScheduleDate().toString(),
            schedule.getStartTime().toString(),
            schedule.getEndTime().toString(),
            schedule.getId()
        );
        if (conflict > 0) {
            return Result.error("该教练在此时间段已有其他课程安排，无法排课");
        }
        
        scheduleMapper.update(schedule);
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        Schedule schedule = scheduleMapper.findById(id);
        if (schedule == null) {
            return Result.error("排课不存在");
        }
        scheduleMapper.deleteById(id);
        return Result.success();
    }
    
    @Override
    public Result<Void> cancel(Long id) {
        Schedule schedule = scheduleMapper.findById(id);
        if (schedule == null) {
            return Result.error("排课不存在");
        }
        scheduleMapper.updateStatus(id, 0);
        return Result.success();
    }
    
    @Override
    public Result<PageVO<Schedule>> getByCoach(Long coachId, String date, Integer pageNum, Integer pageSize) {
        List<Schedule> list = scheduleMapper.findByCoachId(coachId, date);
        
        // 检查并更新过期课程状态
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalTime now = java.time.LocalTime.now();
        for (Schedule schedule : list) {
            if (schedule.getStatus() == 1 && schedule.getScheduleDate() != null) {
                // 检查是否是过去的日期
                if (schedule.getScheduleDate().isBefore(today)) {
                    scheduleMapper.updateStatus(schedule.getId(), 2);
                    schedule.setStatus(2);
                } 
                // 检查是否是今天但已经过了结束时间
                else if (schedule.getScheduleDate().isEqual(today) && schedule.getEndTime() != null && now.isAfter(schedule.getEndTime())) {
                    scheduleMapper.updateStatus(schedule.getId(), 2);
                    schedule.setStatus(2);
                }
            }
        }
        
        int total = list.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        if (fromIndex < total) {
            list = list.subList(fromIndex, toIndex);
        } else {
            list = java.util.Collections.emptyList();
        }
        return Result.success(new PageVO<>((long) total, list));
    }
}
