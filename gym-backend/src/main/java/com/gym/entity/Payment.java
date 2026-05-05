package com.gym.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Payment implements Serializable {
    private Long id;
    private Long memberId;
    private String type;
    private BigDecimal amount;
    private String paymentMethod;
    private String description;
    private Long operatorId;
    private String memberName;
    private String operatorName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
