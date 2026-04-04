package com.lab.api.dto;

import lombok.Data;

/**
 * 实验项目分页查询条件传输对象
 */
@Data
public class ExpProjectQueryDTO {

    /**
     * 当前页码 (默认第 1 页)
     */
    private Long current = 1L;

    /**
     * 每页条数 (默认 10 条)
     */
    private Long size = 10L;

    /**
     * 实验项目名称 (用于前端输入框模糊搜索)
     */
    private String projectName;

    /**
     * 审批状态过滤 (如：PENDING-待审批, PASSED-已通过, REJECTED-已驳回)
     */
    private String auditStatus;

    /**
     * 实验类型过滤 (预留字段，前端如果想按类型筛选可以传这个)
     */
    private String expType;
}