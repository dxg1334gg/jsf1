package com.gym.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class PageDTO implements Serializable {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private Integer status;
    private Long cardTypeId;
    private String type;
    private Long memberId;
    private Long coachId;
    private Long courseId;
    private String startDate;
    private String endDate;
    private Long equipmentId;
    private String category;
    private Long userId;
    private String sortField;
    private String sortOrder;
}
