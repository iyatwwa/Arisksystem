package com.lab.api.dto;

import lombok.Data;
import java.util.Map;

@Data
public class AssessmentResultDTO {
    private String status;
    private Long projectId;
    private Double finalScore;
    private String riskLevel;
    private String advice;
    // 灵活接收雷达图需要的三个维度的明细数据
    private Map<String, Object> dimensionScores;
}