package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.dto.LoginDTO;
import com.gym.dto.PageDTO;
import com.gym.dto.RegisterDTO;
import com.gym.entity.User;
import com.gym.service.UserService;
import com.gym.vo.LoginVO;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    @OperationLog("用户登录")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        return userService.login(loginDTO);
    }
    
    @PostMapping("/logout")
    @OperationLog("用户登出")
    public Result<Void> logout() {
        return Result.success();
    }
    
    @PostMapping("/register")
    @OperationLog("用户注册")
    public Result<LoginVO> register(@RequestBody RegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }
    
    @GetMapping("/info")
    public Result<User> getInfo(@RequestAttribute Long userId) {
        return userService.getById(userId);
    }
}
