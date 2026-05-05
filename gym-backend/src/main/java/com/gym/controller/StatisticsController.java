package com.gym.controller;

import com.gym.service.StatisticsService;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        return statisticsService.getDashboardData();
    }
    
    @GetMapping("/member-growth")
    public Result<List<Map<String, Object>>> getMemberGrowth() {
        return statisticsService.getMemberGrowth();
    }
    
    @GetMapping("/course-appointment")
    public Result<List<Map<String, Object>>> getCourseAppointment() {
        return statisticsService.getCourseAppointment();
    }
    
    @GetMapping("/income")
    public Result<List<Map<String, Object>>> getIncomeStatistics() {
        return statisticsService.getIncomeStatistics();
    }
    
    @GetMapping("/card-type-distribution")
    public Result<List<Map<String, Object>>> getCardTypeDistribution() {
        return statisticsService.getCardTypeDistribution();
    }
    
    @GetMapping("/coach-schedule")
    public Result<List<Map<String, Object>>> getCoachSchedule() {
        return statisticsService.getCoachSchedule();
    }
    
    @GetMapping("/equipment-status")
    public Result<List<Map<String, Object>>> getEquipmentStatus() {
        return statisticsService.getEquipmentStatus();
    }
    
    @GetMapping("/weekly-rank")
    public Result<List<Map<String, Object>>> getWeeklyAppointmentRank() {
        return statisticsService.getWeeklyAppointmentRank();
    }
    
    @GetMapping("/member")
    public Result<Map<String, Object>> getMemberStatistics(@RequestAttribute Long userId) {
        return statisticsService.getMemberStatistics(userId);
    }
    
    @GetMapping("/coach")
    public Result<Map<String, Object>> getCoachStatistics(@RequestAttribute Long userId) {
        return statisticsService.getCoachStatistics(userId);
    }
}
