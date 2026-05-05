package com.gym.controller;

import com.gym.dto.PageDTO;
import com.gym.entity.EquipmentUsage;
import com.gym.service.EquipmentUsageService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-usage")
public class EquipmentUsageController {
    
    @Autowired
    private EquipmentUsageService equipmentUsageService;
    
    @GetMapping("/page")
    public Result<PageVO<EquipmentUsage>> getPage(PageDTO pageDTO) {
        return equipmentUsageService.getPage(pageDTO);
    }
    
    @PostMapping("/start")
    public Result<EquipmentUsage> startUsage(@RequestParam Long equipmentId) {
        return equipmentUsageService.startUsage(equipmentId);
    }
    
    @PostMapping("/end")
    public Result<EquipmentUsage> endUsage(@RequestParam Long equipmentId, @RequestParam(required = false) String remarks) {
        return equipmentUsageService.endUsage(equipmentId, remarks);
    }
    
    @GetMapping("/equipment/{equipmentId}")
    public Result<List<EquipmentUsage>> getByEquipmentId(@PathVariable Long equipmentId) {
        return equipmentUsageService.getByEquipmentId(equipmentId);
    }
    
    @GetMapping("/user/{userId}")
    public Result<List<EquipmentUsage>> getByUserId(@PathVariable Long userId) {
        return equipmentUsageService.getByUserId(userId);
    }
}
