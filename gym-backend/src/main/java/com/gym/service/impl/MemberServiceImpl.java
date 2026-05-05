package com.gym.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.gym.dto.PageDTO;
import com.gym.entity.CardType;
import com.gym.entity.Member;
import com.gym.entity.User;
import com.gym.mapper.AppointmentMapper;
import com.gym.mapper.CardTypeMapper;
import com.gym.mapper.MemberMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.MemberService;
import com.gym.utils.PinyinUtils;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberServiceImpl implements MemberService {
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private CardTypeMapper cardTypeMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AppointmentMapper appointmentMapper;
    
    @Override
    public Result<PageVO<Member>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<Member> list = memberMapper.findByPage(pageDTO.getKeyword(), pageDTO.getStatus(), 
                pageDTO.getCardTypeId(), offset, pageDTO.getPageSize(),
                pageDTO.getSortField(), pageDTO.getSortOrder());
        
        LocalDate today = LocalDate.now();
        for (Member member : list) {
            if (member.getStatus() != null && member.getStatus() == 1 && member.getEndDate() != null && member.getEndDate().isBefore(today)) {
                memberMapper.updateStatus(member.getId(), 2);
                member.setStatus(2);
            }
        }
        
        int total = memberMapper.countByPage(pageDTO.getKeyword(), pageDTO.getStatus(), pageDTO.getCardTypeId());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<List<Member>> getAll() {
        List<Member> list = memberMapper.findAll();
        
        LocalDate today = LocalDate.now();
        for (Member member : list) {
            if (member.getStatus() != null && member.getStatus() == 1 && member.getEndDate() != null && member.getEndDate().isBefore(today)) {
                memberMapper.updateStatus(member.getId(), 2);
                member.setStatus(2);
            }
        }
        
        return Result.success(list);
    }
    
    @Override
    public Result<Member> getById(Long id) {
        Member member = memberMapper.findById(id);
        if (member == null) {
            return Result.error("会员不存在");
        }
        
        if (member.getStatus() != null && member.getStatus() == 1 && member.getEndDate() != null && member.getEndDate().isBefore(LocalDate.now())) {
            memberMapper.updateStatus(member.getId(), 2);
            member.setStatus(2);
        }
        
        return Result.success(member);
    }
    
    @Override
    public Result<Member> getByUserId(Long userId) {
        Member member = memberMapper.findByUserId(userId);
        if (member == null) {
            return Result.error("会员不存在");
        }
        return Result.success(member);
    }
    
    @Override
    @Transactional
    public Result<Member> add(Member member) {
        Member existMember = memberMapper.findByMemberNo(member.getMemberNo());
        if (existMember != null) {
            return Result.error("会员编号已存在");
        }
        
        // 检查手机号是否已存在
        Member existMemberByPhone = memberMapper.findByPhone(member.getPhone());
        if (existMemberByPhone != null) {
            return Result.error("该号码已存在");
        }
        
        // 检查用户表中手机号是否已存在
        User existUserByPhone = userMapper.findByPhone(member.getPhone());
        if (existUserByPhone != null) {
            return Result.error("该号码已存在");
        }
        
        User user = new User();
        String username = PinyinUtils.generateUsername(member.getName(), 
            u -> userMapper.findByUsername(u) != null);
        user.setUsername(username);
        user.setPassword(BCrypt.hashpw("123456"));
        user.setRealName(member.getName());
        user.setPhone(member.getPhone());
        user.setAvatar(member.getAvatar());
        user.setRole("member");
        user.setStatus(1);
        userMapper.insert(user);
        
        member.setUserId(user.getId());
        
        if (member.getCardTypeId() != null) {
            CardType cardType = cardTypeMapper.findById(member.getCardTypeId());
            if (cardType != null) {
                member.setStartDate(LocalDate.now());
                member.setEndDate(LocalDate.now().plusDays(cardType.getDurationDays()));
                member.setStatus(1);
            }
        }
        member.setMemberNo("M" + System.currentTimeMillis());
        member.setCardNo("C" + System.currentTimeMillis());
        memberMapper.insert(member);
        return Result.success(member);
    }
    
    @Override
    @Transactional
    public Result<Void> update(Member member) {
        Member existMember = memberMapper.findById(member.getId());
        if (existMember == null) {
            return Result.error("会员不存在");
        }
        
        // 检查手机号是否已存在（如果手机号有变更）
        if (!member.getPhone().equals(existMember.getPhone())) {
            Member existMemberByPhone = memberMapper.findByPhone(member.getPhone());
            if (existMemberByPhone != null) {
                return Result.error("该号码已存在");
            }
            
            // 检查用户表中手机号是否已存在
            User existUserByPhone = userMapper.findByPhone(member.getPhone());
            if (existUserByPhone != null) {
                return Result.error("该号码已存在");
            }
        }
        
        // 保留原有的起始日期、截止日期和状态
        if (member.getStartDate() == null) {
            member.setStartDate(existMember.getStartDate());
        }
        if (member.getEndDate() == null) {
            member.setEndDate(existMember.getEndDate());
        }
        if (member.getStatus() == null) {
            member.setStatus(existMember.getStatus());
        }
        
        memberMapper.update(member);
        
        if (existMember.getUserId() != null) {
            User user = userMapper.findById(existMember.getUserId());
            if (user != null) {
                user.setRealName(member.getName());
                user.setPhone(member.getPhone());
                user.setAvatar(member.getAvatar());
                userMapper.update(user);
            }
        }
        
        return Result.success();
    }
    
    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        Member member = memberMapper.findById(id);
        if (member == null) {
            return Result.error("会员不存在");
        }
        memberMapper.updateStatus(id, status);
        return Result.success();
    }
    
    @Override
    @Transactional
    public Result<Void> delete(Long id) {
        Member member = memberMapper.findById(id);
        if (member == null) {
            return Result.error("会员不存在");
        }
        
        appointmentMapper.deleteByMemberId(id);
        
        if (member.getUserId() != null) {
            userMapper.deleteById(member.getUserId());
        }
        
        memberMapper.deleteById(id);
        return Result.success();
    }
    
    @Override
    public Result<Void> renew(Long id, Long cardTypeId) {
        Member member = memberMapper.findById(id);
        if (member == null) {
            return Result.error("会员不存在");
        }
        CardType cardType = cardTypeMapper.findById(cardTypeId);
        if (cardType == null) {
            return Result.error("会员卡类型不存在");
        }
        
        LocalDate newEndDate = member.getEndDate() != null && member.getEndDate().isAfter(LocalDate.now()) 
                ? member.getEndDate().plusDays(cardType.getDurationDays()) : LocalDate.now().plusDays(cardType.getDurationDays());
        
        member.setCardTypeId(cardTypeId);
        member.setEndDate(newEndDate);
        member.setStatus(1);
        
        memberMapper.update(member);
        return Result.success();
    }
}
