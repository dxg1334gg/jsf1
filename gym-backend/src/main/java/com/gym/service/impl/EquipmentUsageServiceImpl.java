package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.Equipment;
import com.gym.entity.EquipmentUsage;
import com.gym.mapper.EquipmentMapper;
import com.gym.mapper.EquipmentUsageMapper;
import com.gym.service.EquipmentUsageService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class EquipmentUsageServiceImpl implements EquipmentUsageService {
    
    @Autowired
    private EquipmentUsageMapper equipmentUsageMapper;
    
    @Autowired
    private EquipmentMapper equipmentMapper;
    
    @Autowired
    private HttpServletRequest request;
    
    private Long getCurrentUserId() {
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            return (Long) userId;
        }
        return null;
    }
    
    @Override
    public Result<PageVO<EquipmentUsage>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<EquipmentUsage> list = equipmentUsageMapper.findByPage(
                pageDTO.getEquipmentId(), pageDTO.getUserId(), pageDTO.getStartDate(), pageDTO.getEndDate(),
                offset, pageDTO.getPageSize());
        int total = equipmentUsageMapper.countByPage(
                pageDTO.getEquipmentId(), pageDTO.getUserId(), pageDTO.getStartDate(), pageDTO.getEndDate());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<EquipmentUsage> startUsage(Long equipmentId) {
        // 检查器械是否存在
        Equipment equipment = equipmentMapper.findById(equipmentId);
        if (equipment == null) {
            return Result.error("器械不存在");
        }
        
        // 检查器械状态是否正常
        if (equipment.getStatus() != 1) {
            return Result.error("器械状态异常，无法使用");
        }
        
        // 获取当前登录用户ID
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return Result.error("用户未登录");
        }
        
        // 检查是否已经在使用中
        EquipmentUsage activeUsage = equipmentUsageMapper.findActiveUsage(equipmentId, currentUserId);
        if (activeUsage != null) {
            return Result.error("该器械正在被使用中");
        }
        
        // 创建使用记录
        EquipmentUsage usage = new EquipmentUsage();
        usage.setEquipmentId(equipmentId);
        usage.setUserId(currentUserId);
        usage.setUsername("用户"); // 用户名从用户信息获取
        usage.setEquipmentName(equipment.getName());
        usage.setStartTime(LocalDateTime.now());
        
        equipmentUsageMapper.insert(usage);
        return Result.success(usage);
    }
    
    @Override
    public Result<EquipmentUsage> endUsage(Long equipmentId, String remarks) {
        // 获取当前登录用户ID
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return Result.error("用户未登录");
        }
        
        // 查找正在使用的记录
        EquipmentUsage activeUsage = equipmentUsageMapper.findActiveUsage(equipmentId, currentUserId);
        if (activeUsage == null) {
            return Result.error("未找到该器械的使用记录");
        }
        
        // 更新使用记录
        LocalDateTime endTime = LocalDateTime.now();
        activeUsage.setEndTime(endTime);
        activeUsage.setDuration((int) ChronoUnit.MINUTES.between(activeUsage.getStartTime(), endTime));
        activeUsage.setRemarks(remarks);
        
        equipmentUsageMapper.update(activeUsage);
        return Result.success(activeUsage);
    }
    
    @Override
    public Result<List<EquipmentUsage>> getByEquipmentId(Long equipmentId) {
        PageDTO pageDTO = new PageDTO();
        pageDTO.setEquipmentId(equipmentId);
        pageDTO.setPageNum(1);
        pageDTO.setPageSize(100);
        
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<EquipmentUsage> list = equipmentUsageMapper.findByPage(
                equipmentId, null, null, null, offset, pageDTO.getPageSize());
        return Result.success(list);
    }
    
    @Override
    public Result<List<EquipmentUsage>> getByUserId(Long userId) {
        PageDTO pageDTO = new PageDTO();
        pageDTO.setUserId(userId);
        pageDTO.setPageNum(1);
        pageDTO.setPageSize(100);
        
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<EquipmentUsage> list = equipmentUsageMapper.findByPage(
                null, userId, null, null, offset, pageDTO.getPageSize());
        return Result.success(list);
    }
}
