package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.EquipmentUsage;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface EquipmentUsageService {
    Result<PageVO<EquipmentUsage>> getPage(PageDTO pageDTO);
    Result<EquipmentUsage> startUsage(Long equipmentId);
    Result<EquipmentUsage> endUsage(Long equipmentId, String remarks);
    Result<List<EquipmentUsage>> getByEquipmentId(Long equipmentId);
    Result<List<EquipmentUsage>> getByUserId(Long userId);
}
