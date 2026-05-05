package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.OperationLog;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

public interface OperationLogService {
    Result<PageVO<OperationLog>> getPage(PageDTO pageDTO);
    Result<OperationLog> getById(Long id);
    Result<Void> add(OperationLog log);
    Result<Void> delete(Long id);
}
