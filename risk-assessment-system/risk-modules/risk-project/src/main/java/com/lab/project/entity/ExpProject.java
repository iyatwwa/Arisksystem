package com.lab.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实验项目申报实体类
 */
@Data
@TableName("exp_project")
public class ExpProject {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String projectName;
    private Long applicantId;
    private String expType;
    private String labLocation;

    /**
     * 是否涉及危化品 (Boolean在MyBatisPlus中会自动映射tinyint 0/1)
     */
    private Boolean hasDangerChemical;



    /**
     * 预计参与人数
     */
    private Integer participantCount;

    /**
     * 实验目的与内容
     */
    private String description;

    /**
     * 特种设备使用 (前端数组通过 join(',') 转换成的逗号分隔字符串)
     */
    private String specialEquipments;



    /**
     * 风险等级: LOW, MID, HIGH, EXTREME
     */
    private String riskLevel;

    /**
     * 审批状态: DRAFT (草稿), PENDING (待审批), PASSED (已通过), REJECTED (已驳回)
     * (注：为了和前端字典对齐，这里注释里的状态我更新为了前端实际使用的枚举值)
     */
    private String auditStatus;

    /**
     * 审核意见 / 驳回理由
     */
    private String auditComment;

    // --- 实验频次与规模 ---
    private String expCycle;
    private String contactFrequency;

    // --- 危险源辨识 ---
    private String dangerChemicalsDetail; // 建议前端传 JSON 字符串
    private String bioHazardLevel;
    private String envRiskOps;
    private String ventilationNeed;

    // --- 安全防护与应急 ---
    private String ppeUsed;
    private String wasteDisposal;
    private String emergencyPlanUrl;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
