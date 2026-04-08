package com.lab.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户准入资质申请记录实体类
 */
@Data
@TableName("sys_qualification_apply")
public class SysQualificationApply {

    /**
     * 申请单ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请人ID (关联 sys_user)
     */
    private Long userId;

    /**
     * 申请理由或培训成绩简述
     */
    private String reason;

    /**
     * 状态: PENDING(待审), PASSED(通过), REJECTED(驳回)
     */
    private String auditStatus;

    /**
     * 安全员驳回理由
     */
    private String auditComment;

    /**
     * 申请时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
