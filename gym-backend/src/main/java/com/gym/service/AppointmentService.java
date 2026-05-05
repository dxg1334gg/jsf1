package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Appointment;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface AppointmentService {
    Result<PageVO<Appointment>> getPage(PageDTO pageDTO);
    Result<List<Appointment>> getByMemberId(Long memberId);
    Result<Appointment> getById(Long id);
    Result<Appointment> appointment(Long memberId, Long scheduleId);
    Result<Void> cancel(Long id);
    Result<Void> signIn(Long id);
    Result<PageVO<Appointment>> getByCoach(Long coachId, String date, Integer checkInStatus, Integer pageNum, Integer pageSize);
    Result<Void> checkIn(Long id);
    Result<Void> delete(Long id);
}
