package com.lab.api.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String roleCode; // 角色：STUDENT 或 TEACHER
    /**
     * 🌟 新增：如果是安全员，需传递负责的实验类型
     */
    private String managedExpType;
}