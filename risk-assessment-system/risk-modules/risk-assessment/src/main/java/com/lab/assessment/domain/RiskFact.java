package com.lab.assessment.domain;

import lombok.Data;

@Data
public class RiskFact {
    private Long projectId;
    private Boolean hasDangerChemical;    // 是否涉及危化品
    private Integer qualificationStatus;  // 申报人资质状态 (0-未认证, 1-已认证)

    // 引擎输出结果
    private String resultRiskLevel;       // 评估出的风险等级
    private String advice;                // 智能建议
}
