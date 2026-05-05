package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Equipment;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;
import java.util.Map;

public interface EquipmentService {
    Result<PageVO<Equipment>> getPage(PageDTO pageDTO);
    Result<Equipment> getById(Long id);
    Result<Equipment> add(Equipment equipment);
    Result<Void> update(Equipment equipment);
    Result<Void> updateStatus(Long id, Integer status);
    Result<Void> delete(Long id);
    Result<List<Map<String, Object>>> countByStatus();
    Result<List<Equipment>> getAll();
    Result<List<String>> getAllCategories();
}
