package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.EquipmentRepair;
import com.gym.service.EquipmentRepairService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/equipment-repair")
public class EquipmentRepairController {
    
    @Autowired
    private EquipmentRepairService equipmentRepairService;
    
    @GetMapping("/page")
    public Result<PageVO<EquipmentRepair>> getPage(PageDTO pageDTO) {
        return equipmentRepairService.getPage(pageDTO);
    }
    
    @GetMapping("/{id}")
    public Result<EquipmentRepair> getById(@PathVariable Long id) {
        return equipmentRepairService.getById(id);
    }
    
    @PostMapping
    @OperationLog("新增维修记录")
    public Result<EquipmentRepair> add(@RequestBody EquipmentRepair repair) {
        return equipmentRepairService.add(repair);
    }
    
    @PutMapping
    @OperationLog("修改维修记录")
    public Result<Void> update(@RequestBody EquipmentRepair repair) {
        return equipmentRepairService.update(repair);
    }
    
    @PutMapping("/complete/{id}")
    @OperationLog("完成维修")
    public Result<Void> complete(@PathVariable Long id) {
        return equipmentRepairService.complete(id);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除维修记录")
    public Result<Void> delete(@PathVariable Long id) {
        return equipmentRepairService.delete(id);
    }
}
