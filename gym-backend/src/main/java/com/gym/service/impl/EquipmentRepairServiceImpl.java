package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.EquipmentRepair;
import com.gym.mapper.EquipmentMapper;
import com.gym.mapper.EquipmentRepairMapper;
import com.gym.service.EquipmentRepairService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentRepairServiceImpl implements EquipmentRepairService {
    
    @Autowired
    private EquipmentRepairMapper repairMapper;
    
    @Autowired
    private EquipmentMapper equipmentMapper;
    
    @Override
    public Result<PageVO<EquipmentRepair>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<EquipmentRepair> list = repairMapper.findByPage(pageDTO.getEquipmentId(), pageDTO.getStatus(), offset, pageDTO.getPageSize());
        int total = repairMapper.countByPage(pageDTO.getEquipmentId(), pageDTO.getStatus());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<EquipmentRepair> getById(Long id) {
        EquipmentRepair repair = repairMapper.findById(id);
        if (repair == null) {
            return Result.error("维修记录不存在");
        }
        return Result.success(repair);
    }
    
    @Override
    @Transactional
    public Result<EquipmentRepair> add(EquipmentRepair repair) {
        repair.setStatus(0);
        if (repair.getRepairDate() == null) {
            repair.setRepairDate(java.time.LocalDate.now());
        }
        repairMapper.insert(repair);
        equipmentMapper.updateStatus(repair.getEquipmentId(), 0);
        return Result.success(repair);
    }
    
    @Override
    public Result<Void> update(EquipmentRepair repair) {
        EquipmentRepair exist = repairMapper.findById(repair.getId());
        if (exist == null) {
            return Result.error("维修记录不存在");
        }
        repairMapper.update(repair);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> complete(Long id) {
        EquipmentRepair repair = repairMapper.findById(id);
        if (repair == null) {
            return Result.error("维修记录不存在");
        }
        repairMapper.updateStatus(id, 1);
        equipmentMapper.updateStatus(repair.getEquipmentId(), 1);
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        EquipmentRepair repair = repairMapper.findById(id);
        if (repair == null) {
            return Result.error("维修记录不存在");
        }
        repairMapper.deleteById(id);
        return Result.success();
    }
}
