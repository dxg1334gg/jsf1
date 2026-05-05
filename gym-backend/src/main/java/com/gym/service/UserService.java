package com.gym.service;

import com.gym.dto.LoginDTO;
import com.gym.dto.PageDTO;
import com.gym.dto.RegisterDTO;
import com.gym.entity.User;
import com.gym.vo.LoginVO;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

public interface UserService {
    Result<LoginVO> login(LoginDTO loginDTO);
    Result<LoginVO> register(RegisterDTO registerDTO);
    Result<PageVO<User>> getPage(PageDTO pageDTO);
    Result<User> getById(Long id);
    Result<User> add(User user);
    Result<Void> update(User user);
    Result<Void> updatePassword(Long id, String oldPassword, String newPassword);
    Result<Void> resetPassword(Long id);
    Result<Void> delete(Long id);
    Result<Void> updateAvatar(Long id, String avatar);
}
