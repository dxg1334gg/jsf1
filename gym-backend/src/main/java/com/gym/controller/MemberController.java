package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Member;
import com.gym.service.MemberService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/member")
public class MemberController {
    
    @Autowired
    private MemberService memberService;
    
    @GetMapping("/page")
    public Result<PageVO<Member>> getPage(PageDTO pageDTO) {
        return memberService.getPage(pageDTO);
    }
    
    @GetMapping("/all")
    public Result<java.util.List<Member>> getAll() {
        return memberService.getAll();
    }
    
    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        return memberService.getById(id);
    }
    
    @GetMapping("/user/{userId}")
    public Result<Member> getByUserId(@PathVariable Long userId) {
        return memberService.getByUserId(userId);
    }
    
    @PostMapping
    @OperationLog("新增会员")
    public Result<Member> add(@RequestBody Member member) {
        return memberService.add(member);
    }
    
    @PutMapping
    @OperationLog("修改会员")
    public Result<Void> update(@RequestBody Member member) {
        return memberService.update(member);
    }
    
    @PutMapping("/status")
    @OperationLog("修改会员状态")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        return memberService.updateStatus(id, status);
    }
    
    @PutMapping("/renew")
    @OperationLog("会员续费")
    public Result<Void> renew(@RequestParam Long id, @RequestParam Long cardTypeId) {
        return memberService.renew(id, cardTypeId);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除会员")
    public Result<Void> delete(@PathVariable Long id) {
        return memberService.delete(id);
    }
}
