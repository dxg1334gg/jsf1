package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.Appointment;
import com.gym.entity.Member;
import com.gym.entity.Schedule;
import com.gym.mapper.AppointmentMapper;
import com.gym.mapper.MemberMapper;
import com.gym.mapper.ScheduleMapper;
import com.gym.service.AppointmentService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {
    
    @Autowired
    private AppointmentMapper appointmentMapper;
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Override
    public Result<PageVO<Appointment>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Appointment> list = appointmentMapper.findByPage(pageDTO.getMemberId(), pageDTO.getStatus(), 
                pageDTO.getKeyword(), offset, pageDTO.getPageSize());
        int total = appointmentMapper.countByPage(pageDTO.getMemberId(), pageDTO.getStatus(), pageDTO.getKeyword());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<List<Appointment>> getByMemberId(Long memberId) {
        List<Appointment> list = appointmentMapper.findByMemberId(memberId);
        return Result.success(list);
    }
    
    @Override
    public Result<Appointment> getById(Long id) {
        Appointment appointment = appointmentMapper.findById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        return Result.success(appointment);
    }
    
    @Override
    @Transactional
    public Result<Appointment> appointment(Long memberId, Long scheduleId) {
        Member member = memberMapper.findById(memberId);
        if (member == null) {
            return Result.error("会员不存在");
        }
        if (member.getStatus() == 0) {
            return Result.error("会员账户已被冻结，无法预约");
        }
        if (member.getStatus() == 2) {
            return Result.error("会员卡已过期，请续费后再预约");
        }
        
        Schedule schedule = scheduleMapper.findById(scheduleId);
        if (schedule == null) {
            return Result.error("排课不存在");
        }
        if (schedule.getStatus() != 1) {
            return Result.error("该课程已取消");
        }
        if (schedule.getCurrentPeople() >= schedule.getMaxPeople()) {
            return Result.error("该课程已满员");
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime classStartTime = LocalDateTime.of(schedule.getScheduleDate(), schedule.getStartTime());
        if (now.isAfter(classStartTime.minusMinutes(30))) {
            return Result.error("开课前30分钟内无法预约");
        }
        
        Appointment exist = appointmentMapper.findByMemberAndSchedule(memberId, scheduleId);
        if (exist != null) {
            return Result.error("您已预约该课程");
        }
        
        int conflict = appointmentMapper.countTimeConflict(
            memberId, 
            schedule.getScheduleDate().toString(),
            schedule.getStartTime().toString(),
            schedule.getEndTime().toString()
        );
        if (conflict > 0) {
            return Result.error("该时间段您已有其他课程预约，无法重复预约");
        }
        
        Appointment appointment = new Appointment();
        appointment.setMemberId(memberId);
        appointment.setScheduleId(scheduleId);
        appointment.setStatus(1);
        appointmentMapper.insert(appointment);
        
        scheduleMapper.increaseCurrentPeople(scheduleId);
        
        return Result.success(appointment);
    }
    
    @Override
    @Transactional
    public Result<Void> cancel(Long id) {
        Appointment appointment = appointmentMapper.findById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        if (appointment.getStatus() != 1) {
            return Result.error("该预约无法取消");
        }
        
        // 检查课程是否已开始
        Schedule schedule = scheduleMapper.findById(appointment.getScheduleId());
        if (schedule == null) {
            return Result.error("排课不存在");
        }
        
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime classStartTime = java.time.LocalDateTime.of(schedule.getScheduleDate(), schedule.getStartTime());
        
        // 检查是否在允许取消的时间范围内（开课前30分钟内无法取消）
        if (now.isAfter(classStartTime.minusMinutes(30))) {
            return Result.error("开课前30分钟内无法取消预约");
        }
        
        appointmentMapper.updateStatus(id, 0, null);
        scheduleMapper.decreaseCurrentPeople(appointment.getScheduleId());
        
        return Result.success();
    }
    
    @Override
    public Result<Void> signIn(Long id) {
        Appointment appointment = appointmentMapper.findById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        if (appointment.getStatus() != 1) {
            return Result.error("该预约无法签到");
        }
        
        String signTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        appointmentMapper.updateStatus(id, 2, signTime);
        
        return Result.success();
    }
    
    @Override
    public Result<PageVO<Appointment>> getByCoach(Long coachId, String date, Integer checkInStatus, Integer pageNum, Integer pageSize) {
        List<Appointment> list = appointmentMapper.findByCoachId(coachId, date, checkInStatus);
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
    
    @Override
    public Result<Void> checkIn(Long id) {
        Appointment appointment = appointmentMapper.findById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        if (appointment.getCheckInStatus() != null && appointment.getCheckInStatus() == 1) {
            return Result.error("已签到，请勿重复操作");
        }
        
        String checkTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        appointmentMapper.updateCheckIn(id, 1, checkTime);
        
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> delete(Long id) {
        Appointment appointment = appointmentMapper.findById(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        
        appointmentMapper.deleteById(id);
        
        return Result.success();
    }
}
