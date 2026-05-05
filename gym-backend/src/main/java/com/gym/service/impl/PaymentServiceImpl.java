package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.Member;
import com.gym.entity.Payment;
import com.gym.mapper.MemberMapper;
import com.gym.mapper.PaymentMapper;
import com.gym.service.PaymentService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PaymentServiceImpl implements PaymentService {
    
    @Autowired
    private PaymentMapper paymentMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Override
    public Result<PageVO<Payment>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Payment> list = paymentMapper.findByPage(pageDTO.getMemberId(), pageDTO.getType(), 
                pageDTO.getKeyword(), pageDTO.getStartDate(), pageDTO.getEndDate(), 
                offset, pageDTO.getPageSize());
        int total = paymentMapper.countByPage(pageDTO.getMemberId(), pageDTO.getType(), 
                pageDTO.getKeyword(), pageDTO.getStartDate(), pageDTO.getEndDate());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<Payment> getById(Long id) {
        Payment payment = paymentMapper.findById(id);
        if (payment == null) {
            return Result.error("收费记录不存在");
        }
        return Result.success(payment);
    }
    
    @Override
    public Result<Payment> add(Payment payment) {
        // 插入支付记录
        paymentMapper.insert(payment);
        
        // 如果是充值类型，更新会员余额
        if ("recharge".equals(payment.getType())) {
            Member member = memberMapper.findById(payment.getMemberId());
            if (member != null) {
                BigDecimal currentBalance = member.getBalance() != null ? member.getBalance() : BigDecimal.ZERO;
                BigDecimal newBalance = currentBalance.add(payment.getAmount());
                member.setBalance(newBalance);
                memberMapper.update(member);
            }
        }
        
        return Result.success(payment);
    }
    
    @Override
    public Result<Void> delete(Long id) {
        Payment payment = paymentMapper.findById(id);
        if (payment == null) {
            return Result.error("收费记录不存在");
        }
        paymentMapper.deleteById(id);
        return Result.success();
    }
    
    @Override
    public Result<BigDecimal> sumToday() {
        BigDecimal total = paymentMapper.sumToday();
        return Result.success(total != null ? total : BigDecimal.ZERO);
    }
    
    @Override
    public Result<BigDecimal> sumThisMonth() {
        BigDecimal total = paymentMapper.sumThisMonth();
        return Result.success(total != null ? total : BigDecimal.ZERO);
    }
    
    @Override
    public Result<List<Map<String, Object>>> sumByMonth() {
        List<Map<String, Object>> list = paymentMapper.sumByMonth();
        return Result.success(list);
    }
    
    @Override
    public Result<List<Map<String, Object>>> sumByTypeGroup() {
        List<Map<String, Object>> list = paymentMapper.sumByTypeGroup();
        return Result.success(list);
    }

    @Override
    public Result<List<Payment>> getByMemberId(Long memberId) {
        List<Payment> list = paymentMapper.findByMemberId(memberId);
        return Result.success(list);
    }
}
