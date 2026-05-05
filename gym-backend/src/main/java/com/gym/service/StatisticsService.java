package com.gym.service;

import com.gym.vo.Result;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    Result<Map<String, Object>> getDashboardData();
    Result<List<Map<String, Object>>> getMemberGrowth();
    Result<List<Map<String, Object>>> getCourseAppointment();
    Result<List<Map<String, Object>>> getIncomeStatistics();
    Result<List<Map<String, Object>>> getCardTypeDistribution();
    Result<List<Map<String, Object>>> getCoachSchedule();
    Result<List<Map<String, Object>>> getEquipmentStatus();
    Result<List<Map<String, Object>>> getWeeklyAppointmentRank();
    Result<Map<String, Object>> getMemberStatistics(Long userId);
    Result<Map<String, Object>> getCoachStatistics(Long userId);
}
