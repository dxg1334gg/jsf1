package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Payment;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PaymentService {
    Result<PageVO<Payment>> getPage(PageDTO pageDTO);
    Result<Payment> getById(Long id);
    Result<Payment> add(Payment payment);
    Result<Void> delete(Long id);
    Result<BigDecimal> sumToday();
    Result<BigDecimal> sumThisMonth();
    Result<List<Map<String, Object>>> sumByMonth();
    Result<List<Map<String, Object>>> sumByTypeGroup();
    Result<List<Payment>> getByMemberId(Long memberId);
}
