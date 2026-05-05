package com.gym.controller;

import com.gym.dto.PageDTO;
import com.gym.entity.User;
import com.gym.service.UserService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/page")
    public Result<PageVO<User>> getPage(PageDTO pageDTO) {
        return userService.getPage(pageDTO);
    }
    
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return userService.getById(id);
    }
    
    @PostMapping
    public Result<User> add(@RequestBody User user) {
        return userService.add(user);
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        return userService.update(user);
    }
    
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestParam Long id, @RequestParam String oldPassword, @RequestParam String newPassword) {
        return userService.updatePassword(id, oldPassword, newPassword);
    }
    
    @PutMapping("/reset-password/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        return userService.resetPassword(id);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return userService.delete(id);
    }
    
    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@RequestParam Long id, @RequestParam String avatar) {
        return userService.updateAvatar(id, avatar);
    }
}
