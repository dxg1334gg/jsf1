package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Schedule;
import com.gym.service.ScheduleService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    
    @Autowired
    private ScheduleService scheduleService;
    
    @GetMapping("/page")
    public Result<PageVO<Schedule>> getPage(PageDTO pageDTO) {
        return scheduleService.getPage(pageDTO);
    }
    
    @GetMapping("/available")
    public Result<List<Schedule>> getAvailable() {
        return scheduleService.getAvailable();
    }
    
    @GetMapping("/{id}")
    public Result<Schedule> getById(@PathVariable Long id) {
        return scheduleService.getById(id);
    }
    
    @PostMapping
    @OperationLog("新增排课")
    public Result<Schedule> add(@RequestBody Schedule schedule) {
        return scheduleService.add(schedule);
    }
    
    @PutMapping
    @OperationLog("修改排课")
    public Result<Void> update(@RequestBody Schedule schedule) {
        return scheduleService.update(schedule);
    }
    
    @PutMapping("/cancel/{id}")
    @OperationLog("取消排课")
    public Result<Void> cancel(@PathVariable Long id) {
        return scheduleService.cancel(id);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除排课")
    public Result<Void> delete(@PathVariable Long id) {
        return scheduleService.delete(id);
    }
    
    @GetMapping("/coach")
    public Result<PageVO<Schedule>> getByCoach(
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return scheduleService.getByCoach(coachId, date, pageNum, pageSize);
    }
}
