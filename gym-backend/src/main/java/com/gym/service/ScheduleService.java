package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Schedule;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface ScheduleService {
    Result<PageVO<Schedule>> getPage(PageDTO pageDTO);
    Result<List<Schedule>> getAvailable();
    Result<Schedule> getById(Long id);
    Result<Schedule> add(Schedule schedule);
    Result<Void> update(Schedule schedule);
    Result<Void> delete(Long id);
    Result<Void> cancel(Long id);
    Result<PageVO<Schedule>> getByCoach(Long coachId, String date, Integer pageNum, Integer pageSize);
}
