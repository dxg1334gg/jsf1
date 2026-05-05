package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.Equipment;
import com.gym.mapper.EquipmentMapper;
import com.gym.service.EquipmentService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EquipmentServiceImpl implements EquipmentService {
    
    @Autowired
    private EquipmentMapper equipmentMapper;
    
    @Override
    public Result<PageVO<Equipment>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Equipment> list = equipmentMapper.findByPage(pageDTO.getKeyword(), pageDTO.getStatus(), pageDTO.getCategory(),
                offset, pageDTO.getPageSize());
        int total = equipmentMapper.countByPage(pageDTO.getKeyword(), pageDTO.getStatus(), pageDTO.getCategory());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<Equipment> getById(Long id) {
        Equipment equipment = equipmentMapper.findById(id);
        if (equipment == null) {
            return Result.error("器械不存在");
        }
        return Result.success(equipment);
    }
    
    @Override
    public Result<Equipment> add(Equipment equipment) {
        equipment.setStatus(1);
        equipmentMapper.insert(equipment);
        return Result.success(equipment);
    }
    
    @Override
    public Result<Void> update(Equipment equipment) {
        Equipment exist = equipmentMapper.findById(equipment.getId());
        if (exist == null) {
            return Result.error("器械不存在");
        }
        equipmentMapper.update(equipment);
        return Result.success();
    }
    
    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        Equipment equipment = equipmentMapper.findById(id);
        if (equipment == null) {
            return Result.error("器械不存在");
        }
        equipmentMapper.updateStatus(id, status);
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        Equipment equipment = equipmentMapper.findById(id);
        if (equipment == null) {
            return Result.error("器械不存在");
        }
        equipmentMapper.deleteById(id);
        return Result.success();
    }
    
    @Override
    public Result<List<Map<String, Object>>> countByStatus() {
        List<Map<String, Object>> list = equipmentMapper.countByStatus();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Equipment>> getAll() {
        List<Equipment> list = equipmentMapper.findAll();
        return Result.success(list);
    }

    @Override
    public Result<List<String>> getAllCategories() {
        List<String> categories = equipmentMapper.findAllCategories();
        return Result.success(categories);
    }
}
