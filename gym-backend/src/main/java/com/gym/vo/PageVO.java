package com.gym.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class PageVO<T> implements Serializable {
    private Long total;
    private List<T> list;

    public PageVO() {
    }

    public PageVO(Long total, List<T> list) {
        this.total = total;
        this.list = list;
    }
}
