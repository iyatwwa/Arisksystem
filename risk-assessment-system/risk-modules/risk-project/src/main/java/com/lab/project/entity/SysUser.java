package com.lab.project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体类
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String password;
    private String realName;
    private String roleCode;

    /**
     * 人员资质状态：0-未认证, 1-已通过安全考试
     * （这个字段对后续的准入规则引擎非常重要）
     */
    private Integer qualificationStatus;

    private LocalDateTime createTime;
    /**
     * 安全员负责的实验类型
     */
    private String managedExpType;
}
