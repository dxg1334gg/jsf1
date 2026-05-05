package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.EquipmentRepair;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

public interface EquipmentRepairService {
    Result<PageVO<EquipmentRepair>> getPage(PageDTO pageDTO);
    Result<EquipmentRepair> getById(Long id);
    Result<EquipmentRepair> add(EquipmentRepair repair);
    Result<Void> update(EquipmentRepair repair);
    Result<Void> complete(Long id);
    Result<Void> delete(Long id);
}
