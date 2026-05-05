package com.gym.service.impl;

import com.gym.dto.PageDTO;
import com.gym.entity.CardType;
import com.gym.mapper.CardTypeMapper;
import com.gym.service.CardTypeService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardTypeServiceImpl implements CardTypeService {
    
    @Autowired
    private CardTypeMapper cardTypeMapper;
    
    @Override
    public Result<PageVO<CardType>> getPage(PageDTO pageDTO) {
        int offset = (pageDTO.getPageNum() - 1) * pageDTO.getPageSize();
        List<CardType> list = cardTypeMapper.findByPage(pageDTO.getKeyword(), pageDTO.getStatus(), 
                offset, pageDTO.getPageSize());
        int total = cardTypeMapper.countByPage(pageDTO.getKeyword(), pageDTO.getStatus());
        return Result.success(new PageVO<>((long) total, list));
    }
    
    @Override
    public Result<List<CardType>> getAll() {
        List<CardType> list = cardTypeMapper.findAll();
        return Result.success(list);
    }
    
    @Override
    public Result<CardType> getById(Long id) {
        CardType cardType = cardTypeMapper.findById(id);
        if (cardType == null) {
            return Result.error("会员卡类型不存在");
        }
        return Result.success(cardType);
    }
    
    @Override
    public Result<CardType> add(CardType cardType) {
        cardType.setStatus(1);
        cardTypeMapper.insert(cardType);
        return Result.success(cardType);
    }
    
    @Override
    public Result<Void> update(CardType cardType) {
        CardType exist = cardTypeMapper.findById(cardType.getId());
        if (exist == null) {
            return Result.error("会员卡类型不存在");
        }
        cardTypeMapper.update(cardType);
        return Result.success();
    }
    
    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        CardType cardType = cardTypeMapper.findById(id);
        if (cardType == null) {
            return Result.error("会员卡类型不存在");
        }
        cardTypeMapper.updateStatus(id, status);
        return Result.success();
    }
    
    @Override
    public Result<Void> delete(Long id) {
        CardType cardType = cardTypeMapper.findById(id);
        if (cardType == null) {
            return Result.error("会员卡类型不存在");
        }
        cardTypeMapper.deleteById(id);
        return Result.success();
    }
}
