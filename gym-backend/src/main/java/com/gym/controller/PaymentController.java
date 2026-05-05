package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Payment;
import com.gym.service.PaymentService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @GetMapping("/page")
    public Result<PageVO<Payment>> getPage(PageDTO pageDTO) {
        return paymentService.getPage(pageDTO);
    }
    
    @GetMapping("/{id}")
    public Result<Payment> getById(@PathVariable Long id) {
        return paymentService.getById(id);
    }
    
    @PostMapping
    @OperationLog("新增收费记录")
    public Result<Payment> add(@RequestBody Payment payment) {
        return paymentService.add(payment);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除收费记录")
    public Result<Void> delete(@PathVariable Long id) {
        return paymentService.delete(id);
    }
    
    @GetMapping("/sum-today")
    public Result<BigDecimal> sumToday() {
        return paymentService.sumToday();
    }
    
    @GetMapping("/sum-month")
    public Result<BigDecimal> sumThisMonth() {
        return paymentService.sumThisMonth();
    }
    
    @GetMapping("/sum-by-month")
    public Result<List<Map<String, Object>>> sumByMonth() {
        return paymentService.sumByMonth();
    }
    
    @GetMapping("/sum-by-type")
    public Result<List<Map<String, Object>>> sumByTypeGroup() {
        return paymentService.sumByTypeGroup();
    }
    
    @GetMapping("/member/{memberId}")
    public Result<List<Payment>> getByMemberId(@PathVariable Long memberId) {
        return paymentService.getByMemberId(memberId);
    }
}
