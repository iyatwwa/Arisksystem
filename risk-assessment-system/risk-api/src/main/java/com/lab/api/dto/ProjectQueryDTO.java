package com.lab.api.dto;

import lombok.Data;

@Data
public class ProjectQueryDTO {
    // 当前页码 (默认第1页)
    private Integer pageNum = 1;
    // 每页条数 (默认10条)
    private Integer pageSize = 10;

    // 申报人ID (用于只查"我的"项目)
    private Long applicantId;

    // 项目名称关键字 (模糊查询)
    private String keyword;

    // 风险等级 (精确匹配)
    private String riskLevel;

    // 审批状态 (精确匹配)
    private String auditStatus;
}