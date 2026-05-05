package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.PageDTO;
import com.gym.entity.Coach;
import com.gym.service.CoachService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coach")
public class CoachController {
    
    @Autowired
    private CoachService coachService;
    
    @GetMapping("/page")
    public Result<PageVO<Coach>> getPage(PageDTO pageDTO) {
        return coachService.getPage(pageDTO);
    }
    
    @GetMapping("/all")
    public Result<List<Coach>> getAll() {
        return coachService.getAll();
    }
    
    @GetMapping("/{id}")
    public Result<Coach> getById(@PathVariable Long id) {
        return coachService.getById(id);
    }
    
    @GetMapping("/user/{userId}")
    public Result<Coach> getByUserId(@PathVariable Long userId) {
        return coachService.getByUserId(userId);
    }
    
    @PostMapping
    @OperationLog("新增教练")
    public Result<Coach> add(@RequestBody Coach coach) {
        return coachService.add(coach);
    }
    
    @PutMapping
    @OperationLog("修改教练")
    public Result<Void> update(@RequestBody Coach coach) {
        return coachService.update(coach);
    }
    
    @DeleteMapping("/{id}")
    @OperationLog("删除教练")
    public Result<Void> delete(@PathVariable Long id) {
        return coachService.delete(id);
    }
    
    @PutMapping("/status/{id}")
    @OperationLog("修改教练状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return coachService.updateStatus(id, status);
    }
}
