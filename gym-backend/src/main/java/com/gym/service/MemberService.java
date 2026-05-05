package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.Member;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface MemberService {
    Result<PageVO<Member>> getPage(PageDTO pageDTO);
    Result<List<Member>> getAll();
    Result<Member> getById(Long id);
    Result<Member> getByUserId(Long userId);
    Result<Member> add(Member member);
    Result<Void> update(Member member);
    Result<Void> updateStatus(Long id, Integer status);
    Result<Void> delete(Long id);
    Result<Void> renew(Long id, Long cardTypeId);
}
