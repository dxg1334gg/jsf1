package com.gym.service;

import com.gym.dto.PageDTO;
import com.gym.entity.CardType;
import com.gym.vo.PageVO;
import com.gym.vo.Result;

import java.util.List;

public interface CardTypeService {
    Result<PageVO<CardType>> getPage(PageDTO pageDTO);
    Result<List<CardType>> getAll();
    Result<CardType> getById(Long id);
    Result<CardType> add(CardType cardType);
    Result<Void> update(CardType cardType);
    Result<Void> updateStatus(Long id, Integer status);
    Result<Void> delete(Long id);
}
