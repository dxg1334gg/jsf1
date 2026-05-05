package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.OperationLog;
import com.gym.mapper.OperationLogMapper;
import com.gym.service.OperationLogService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Override
    public Result<PageVO<OperationLog>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<OperationLog> list = operationLogMapper.findByPage(pageDTO.getKeyword(), pageDTO.getStatus(), 
                pageDTO.getStartDate(), pageDTO.getEndDate(), offset, pageDTO.getPageSize());
        int total = operationLogMapper.countByPage(pageDTO.getKeyword(), pageDTO.getStatus(), 
                pageDTO.getStartDate(), pageDTO.getEndDate());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<OperationLog> getById(Long id) {
        OperationLog log = operationLogMapper.findById(id);
        if (log == null) {
            return Result.error("日志不存在");
        }
        return Result.success(log);
    }
    
    @Override
    public Result<Void> add(OperationLog log) {
        operationLogMapper.insert(log);
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        OperationLog log = operationLogMapper.findById(id);
        if (log == null) {
            return Result.error("日志不存在");
        }
        operationLogMapper.deleteById(id);
        return Result.success();
    }
}
