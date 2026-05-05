package com.gym.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.gym.dto.LoginDTO;
import com.gym.dto.PageDTO;
import com.gym.dto.RegisterDTO;
import com.gym.entity.Member;
import com.gym.entity.User;
import com.gym.mapper.MemberMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.UserService;
import com.gym.utils.JwtUtils;
import com.gym.vo.LoginVO;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Override
    public Result<LoginVO> login(LoginDTO loginDTO) {
        User user = userMapper.findByUsername(loginDTO.getUsername());
        if (user == null) {
            return Result.error("用户名不存在");
        }
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        // 如果是会员角色，检查会员状态
        if ("member".equals(user.getRole())) {
            Member member = memberMapper.findByUserId(user.getId());
            if (member != null && member.getStatus() != null && member.getStatus() == 0) {
                return Result.error("账号已被冻结，请联系管理员");
            }
        }
        
        if (loginDTO.getRole() != null && !loginDTO.getRole().isEmpty() && !user.getRole().equals(loginDTO.getRole())) {
            return Result.error("角色不匹配");
        }
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setPhone(user.getPhone());
        loginVO.setEmail(user.getEmail());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRole(user.getRole());
        loginVO.setToken(token);
        
        return Result.success(loginVO);
    }
    
    @Override
    @Transactional
    public Result<LoginVO> register(RegisterDTO registerDTO) {
        User existUser = userMapper.findByUsername(registerDTO.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        User existPhone = userMapper.findByPhone(registerDTO.getPhone());
        if (existPhone != null) {
            return Result.error("该号码已存在");
        }
        
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setRole("member");
        user.setStatus(1);
        
        userMapper.insert(user);
        
        Member member = new Member();
        member.setUserId(user.getId());
        member.setMemberNo("M" + System.currentTimeMillis());
        member.setName(user.getRealName());
        member.setPhone(user.getPhone());
        member.setStatus(0);
        member.setBalance(java.math.BigDecimal.ZERO);
        
        memberMapper.insert(member);
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setPhone(user.getPhone());
        loginVO.setEmail(user.getEmail());
        loginVO.setRole(user.getRole());
        loginVO.setToken(token);
        
        return Result.success(loginVO);
    }
    
    @Override
    public Result<PageVO<User>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<User> list = userMapper.findByPage(pageDTO.getKeyword(), null, pageDTO.getStatus(), 
                offset, pageDTO.getPageSize());
        int total = userMapper.countByPage(pageDTO.getKeyword(), null, pageDTO.getStatus());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<User> getById(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }
    
    @Override
    public Result<User> add(User user) {
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        
        // 检查手机号是否已存在
        User existPhone = userMapper.findByPhone(user.getPhone());
        if (existPhone != null) {
            return Result.error("该号码已存在");
        }
        
        user.setPassword(BCrypt.hashpw("123456"));
        user.setStatus(1);
        userMapper.insert(user);
        return Result.success(user);
    }
    
    @Override
    public Result<Void> update(User user) {
        User existUser = userMapper.findById(user.getId());
        if (existUser == null) {
            return Result.error("用户不存在");
        }
        
        // 检查手机号是否已存在（如果手机号有变更）
        if (!user.getPhone().equals(existUser.getPhone())) {
            User existPhone = userMapper.findByPhone(user.getPhone());
            if (existPhone != null) {
                return Result.error("该号码已存在");
            }
        }
        
        userMapper.update(user);
        return Result.success();
    }
    
    @Override
    public Result<Void> updatePassword(Long id, String oldPassword, String newPassword) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        userMapper.updatePassword(id, BCrypt.hashpw(newPassword));
        return Result.success();
    }
    
    @Override
    public Result<Void> resetPassword(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        userMapper.updatePassword(id, BCrypt.hashpw("123456"));
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        userMapper.deleteById(id);
        return Result.success();
    }
    
    @Override
    public Result<Void> updateAvatar(Long id, String avatar) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setAvatar(avatar);
        userMapper.update(user);
        return Result.success();
    }
}
