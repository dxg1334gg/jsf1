package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Equipment;
import com.gym.service.EquipmentService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {
    
    @Autowired
    private EquipmentService equipmentService;
    
    @GetMapping("/page")
    public Result<PageVO<Equipment>> getPage(PageDTO pageDTO) {
        return equipmentService.getPage(pageDTO);
    }
    
    @GetMapping("/all")
    public Result<List<Equipment>> getAll() {
        return equipmentService.getAll();
    }
    
    @GetMapping("/categories")
    public Result<List<String>> getAllCategories() {
        return equipmentService.getAllCategories();
    }
    
    @GetMapping("/status-count")
    public Result<List<Map<String, Object>>> countByStatus() {
        return equipmentService.countByStatus();
    }
    
    @GetMapping("/{id}")
    public Result<Equipment> getById(@PathVariable Long id) {
        return equipmentService.getById(id);
    }
    
    @PostMapping
    @OperationLog("新增器械")
    public Result<Equipment> add(@RequestBody Equipment equipment) {
        return equipmentService.add(equipment);
    }
    
    @PutMapping
    @OperationLog("修改器械")
    public Result<Void> update(@RequestBody Equipment equipment) {
        return equipmentService.update(equipment);
    }
    
    @PutMapping("/status")
    @OperationLog("修改器械状态")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        return equipmentService.updateStatus(id, status);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除器械")
    public Result<Void> delete(@PathVariable Long id) {
        return equipmentService.delete(id);
    }
}
