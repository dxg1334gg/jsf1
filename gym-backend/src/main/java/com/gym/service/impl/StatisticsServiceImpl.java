package com.gym.service.impl;

import com.gym.entity.Coach;
import com.gym.entity.Member;
import com.gym.mapper.*;
import com.gym.service.StatisticsService;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private CoachMapper coachMapper;
    
    @Autowired
    private EquipmentMapper equipmentMapper;
    
    @Autowired
    private AppointmentMapper appointmentMapper;
    
    @Autowired
    private PaymentMapper paymentMapper;
    
    @Autowired
    private CardTypeMapper cardTypeMapper;
    
    @Override
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        data.put("memberCount", memberMapper.countAll());
        data.put("activeMemberCount", memberMapper.countByStatus(1));
        data.put("coachCount", coachMapper.countActive());
        data.put("todayIncome", paymentMapper.sumToday());
        data.put("monthIncome", paymentMapper.sumThisMonth());
        data.put("appointmentCount", appointmentMapper.countByStatus(1));
        data.put("signedCount", appointmentMapper.countByStatus(2));
        return Result.success(data);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getMemberGrowth() {
        List<Map<String, Object>> list = memberMapper.countByMonth();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getCourseAppointment() {
        List<Map<String, Object>> list = appointmentMapper.countByCourseTop5();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getIncomeStatistics() {
        List<Map<String, Object>> list = paymentMapper.sumByMonth();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getCardTypeDistribution() {
        List<Map<String, Object>> list = cardTypeMapper.countByType();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getCoachSchedule() {
        List<Map<String, Object>> list = coachMapper.countBySchedule();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getEquipmentStatus() {
        List<Map<String, Object>> list = equipmentMapper.countByStatus();
        List<Map<String, Object>> result = new ArrayList<>();
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(0, "维修中");
        statusMap.put(1, "正常");
        statusMap.put(2, "报废");
        for (Map<String, Object> item : list) {
            Map<String, Object> map = new HashMap<>();
            Integer status = (Integer) item.get("status");
            map.put("name", statusMap.getOrDefault(status, "未知"));
            map.put("value", item.get("count"));
            result.add(map);
        }
        return Result.success(result);
    }
    
    @Override
    public Result<List<Map<String, Object>>> getWeeklyAppointmentRank() {
        List<Map<String, Object>> list = appointmentMapper.countByCourseTop5();
        return Result.success(list);
    }

    @Override
    public Result<Map<String, Object>> getMemberStatistics(Long userId) {
        Map<String, Object> data = new HashMap<>();
        try {
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 获取会员信息
            Member memberInfo = memberMapper.findByUserId(userId);
            if (memberInfo == null) {
                return Result.error("会员信息不存在");
            }
            
            Long memberId = memberInfo.getId();
            
            // 获取课程数量
            Integer courseCount = appointmentMapper.countByMemberId(memberId);
            data.put("courseCount", courseCount);
            
            // 获取余额
            BigDecimal balance = memberInfo.getBalance();
            data.put("balance", balance != null ? balance : BigDecimal.ZERO);
            
            // 获取健身次数（已签到的预约）
            Integer fitnessCount = appointmentMapper.countCheckedByMemberId(memberId);
            data.put("fitnessCount", fitnessCount);
            
            // 获取会员卡有效期
            LocalDate endDate = memberInfo.getEndDate();
            if (endDate != null) {
                // 计算有效期天数
                LocalDate now = LocalDate.now();
                int days = (int) java.time.temporal.ChronoUnit.DAYS.between(now, endDate);
                data.put("cardValidDays", days > 0 ? days + "天" : "已过期");
            } else {
                data.put("cardValidDays", "未设置");
            }
            
            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取会员统计数据失败");
        }
    }

    @Override
    public Result<Map<String, Object>> getCoachStatistics(Long userId) {
        Map<String, Object> data = new HashMap<>();
        try {
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 获取教练信息
            Coach coachInfo = coachMapper.findByUserId(userId);
            if (coachInfo == null) {
                return Result.error("教练信息不存在");
            }
            
            Long coachId = coachInfo.getId();
            
            // 获取本月课程数量
            Integer monthlyCourseCount = appointmentMapper.countByCoachIdThisMonth(coachId);
            data.put("monthlyCourseCount", monthlyCourseCount);
            
            // 获取本月收入
            BigDecimal monthlyIncome = paymentMapper.sumByCoachIdThisMonth(coachId);
            data.put("monthlyIncome", monthlyIncome != null ? monthlyIncome : BigDecimal.ZERO);
            
            // 获取学员数量
            Integer studentCount = appointmentMapper.countStudentsByCoachId(coachId);
            data.put("studentCount", studentCount);
            
            // 获取签到次数
            Integer checkinCount = appointmentMapper.countCheckedByCoachId(coachId);
            data.put("checkinCount", checkinCount);
            
            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取教练统计数据失败");
        }
    }

    // 获取当前登录用户ID
    private Integer getCurrentUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        // 从请求属性中获取用户ID，这里假设用户ID已经在登录时设置到请求属性中
        return (Integer) request.getAttribute("userId");
    }
}
