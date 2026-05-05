package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Coach;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface CoachService {
    Result<PageVO<Coach>> getPage(PageDTO pageDTO);
    Result<List<Coach>> getAll();
    Result<Coach> getById(Long id);
    Result<Coach> getByUserId(Long userId);
    Result<Coach> add(Coach coach);
    Result<Void> update(Coach coach);
    Result<Void> delete(Long id);
    Result<Void> updateStatus(Long id, Integer status);
}
