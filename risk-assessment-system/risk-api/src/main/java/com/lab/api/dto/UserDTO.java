package com.lab.api.dto;


import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String realName;
    private String roleCode;

    /**
     * 人员资质状态：0-未认证, 1-已通过安全考试
     * (风险评估规则引擎极其依赖此字段)
     */
    private Integer qualificationStatus;
}
