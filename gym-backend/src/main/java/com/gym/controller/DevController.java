package com.gym.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dev")
public class DevController {
    
    @Autowired
    private UserMapper userMapper;
    
    @GetMapping("/reset-password")
    public Result<String> resetPassword(@RequestParam(required = false) String username) {
        String hashedPassword = BCrypt.hashpw("123456");
        
        if (username != null && !username.isEmpty()) {
            User user = userMapper.findByUsername(username);
            if (user == null) {
                return Result.error("用户不存在: " + username);
            }
            userMapper.updatePassword(user.getId(), hashedPassword);
            return Result.success("用户 " + username + " 密码已重置为123456");
        } else {
            List<User> users = userMapper.findByPage(null, null, null, 0, 1000);
            for (User user : users) {
                userMapper.updatePassword(user.getId(), hashedPassword);
            }
            return Result.success("所有用户密码已重置为123456，共重置 " + users.size() + " 个用户");
        }
    }
    
    @GetMapping("/gen-password")
    public Result<String> genPassword(@RequestParam(defaultValue = "123456") String password) {
        String hashedPassword = BCrypt.hashpw(password);
        boolean check = BCrypt.checkpw(password, hashedPassword);
        return Result.success("原始密码: " + password + ", 哈希值: " + hashedPassword + ", 验证: " + check);
    }
}
