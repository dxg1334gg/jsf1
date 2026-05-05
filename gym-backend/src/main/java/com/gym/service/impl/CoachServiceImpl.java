package com.gym.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.gym.dto.PageDTO;
import com.gym.entity.Coach;
import com.gym.entity.User;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.ScheduleMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.CoachService;
import com.gym.utils.PinyinUtils;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CoachServiceImpl implements CoachService {
    
    @Autowired
    private CoachMapper coachMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Override
    public Result<PageVO<Coach>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Coach> list = coachMapper.findByPage(pageDTO.getKeyword(), pageDTO.getStatus(), 
                offset, pageDTO.getPageSize());
        int total = coachMapper.countByPage(pageDTO.getKeyword(), pageDTO.getStatus());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<List<Coach>> getAll() {
        List<Coach> list = coachMapper.findAll();
        return Result.success(list);
    }
    
    @Override
    public Result<Coach> getById(Long id) {
        Coach coach = coachMapper.findById(id);
        if (coach == null) {
            return Result.error("教练不存在");
        }
        return Result.success(coach);
    }
    
    @Override
    public Result<Coach> getByUserId(Long userId) {
        Coach coach = coachMapper.findByUserId(userId);
        if (coach == null) {
            return Result.error("教练不存在");
        }
        return Result.success(coach);
    }
    
    @Override
    @Transactional
    public Result<Coach> add(Coach coach) {
        User user = new User();
        String username = PinyinUtils.generateUsername(coach.getName(), 
            u -> userMapper.findByUsername(u) != null);
        user.setUsername(username);
        user.setPassword(BCrypt.hashpw("123456"));
        user.setRealName(coach.getName());
        user.setPhone(coach.getPhone());
        user.setRole("coach");
        user.setStatus(1);
        userMapper.insert(user);
        
        coach.setUserId(user.getId());
        coach.setStatus(1);
        coachMapper.insert(coach);
        return Result.success(coach);
    }
    
    @Override
    public Result<Void> update(Coach coach) {
        Coach exist = coachMapper.findById(coach.getId());
        if (exist == null) {
            return Result.error("教练不存在");
        }
        coachMapper.update(coach);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> delete(Long id) {
        Coach coach = coachMapper.findById(id);
        if (coach == null) {
            return Result.error("教练不存在");
        }
        
        int futureSchedules = scheduleMapper.countFutureByCoachId(id);
        if (futureSchedules > 0) {
            return Result.error("该教练有" + futureSchedules + "个未开始的课程，无法删除");
        }
        
        if (coach.getUserId() != null) {
            userMapper.deleteById(coach.getUserId());
        }
        
        coachMapper.deleteById(id);
        return Result.success();
    }
    
    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        Coach coach = coachMapper.findById(id);
        if (coach == null) {
            return Result.error("教练不存在");
        }
        coachMapper.updateStatus(id, status);
        if (coach.getUserId() != null) {
            userMapper.updateStatus(coach.getUserId(), status);
        }
        return Result.success();
    }
}
