package com.gym.controller;

import com.gym.dto.PageDTO;
import com.gym.entity.CardType;
import com.gym.service.CardTypeService;
import com.gym.vo.PageVO;
import com.gym.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/card-type")
public class CardTypeController {
    
    @Autowired
    private CardTypeService cardTypeService;
    
    @GetMapping("/page")
    public Result<PageVO<CardType>> getPage(PageDTO pageDTO) {
        return cardTypeService.getPage(pageDTO);
    }
    
    @GetMapping("/all")
    public Result<List<CardType>> getAll() {
        return cardTypeService.getAll();
    }
    
    @GetMapping("/{id}")
    public Result<CardType> getById(@PathVariable Long id) {
        return cardTypeService.getById(id);
    }
    
    @PostMapping
    public Result<CardType> add(@RequestBody CardType cardType) {
        return cardTypeService.add(cardType);
    }
    
    @PutMapping
    public Result<Void> update(@RequestBody CardType cardType) {
        return cardTypeService.update(cardType);
    }
    
    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        return cardTypeService.updateStatus(id, status);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return cardTypeService.delete(id);
    }
}
