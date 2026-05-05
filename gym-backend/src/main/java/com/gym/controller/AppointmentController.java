package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Appointment;
import com.gym.service.AppointmentService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @GetMapping("/page")
    public Result<PageVO<Appointment>> getPage(PageDTO pageDTO) {
        return appointmentService.getPage(pageDTO);
    }
    
    @GetMapping("/member/{memberId}")
    public Result<List<Appointment>> getByMemberId(@PathVariable Long memberId) {
        return appointmentService.getByMemberId(memberId);
    }
    
    @GetMapping("/{id}")
    public Result<Appointment> getById(@PathVariable Long id) {
        return appointmentService.getById(id);
    }
    
    @PostMapping("/appointment")
    @OperationLog("预约课程")
    public Result<Appointment> appointment(@RequestParam Long memberId, @RequestParam Long scheduleId) {
        return appointmentService.appointment(memberId, scheduleId);
    }
    
    @PutMapping("/cancel/{id}")
    @OperationLog("取消预约")
    public Result<Void> cancel(@PathVariable Long id) {
        return appointmentService.cancel(id);
    }
    
    @PutMapping("/sign-in/{id}")
    @OperationLog("预约签到")
    public Result<Void> signIn(@PathVariable Long id) {
        return appointmentService.signIn(id);
    }
    
    @GetMapping("/coach")
    public Result<PageVO<Appointment>> getByCoach(
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) Integer checkInStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return appointmentService.getByCoach(coachId, date, checkInStatus, pageNum, pageSize);
    }
    
    @PutMapping("/check-in/{id}")
    @OperationLog("教练确认签到")
    public Result<Void> checkIn(@PathVariable Long id) {
        return appointmentService.checkIn(id);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除预约记录")
    public Result<Void> delete(@PathVariable Long id) {
        return appointmentService.delete(id);
    }
}
