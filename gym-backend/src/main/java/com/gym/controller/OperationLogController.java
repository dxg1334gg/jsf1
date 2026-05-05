package com.gym.controller;

import com.gym.dto.PageDTO;
import com.gym.entity.OperationLog;
import com.gym.service.OperationLogService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/log")
public class OperationLogController {
    
    @Autowired
    private OperationLogService operationLogService;
    
    @GetMapping("/page")
    public Result<PageVO<OperationLog>> getPage(PageDTO pageDTO) {
        return operationLogService.getPage(pageDTO);
    }
    
    @GetMapping("/{id}")
    public Result<OperationLog> getById(@PathVariable Long id) {
        return operationLogService.getById(id);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return operationLogService.delete(id);
    }
}
