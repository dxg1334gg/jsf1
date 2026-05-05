package com.gym.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EquipmentRepair implements Serializable {
    private Long id;
    private Long equipmentId;
    private String faultDesc;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate repairDate;
    
    private BigDecimal cost;
    private Integer status;
    private String remark;
    private String equipmentName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
