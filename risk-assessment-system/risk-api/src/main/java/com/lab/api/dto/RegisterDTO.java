package com.lab.api.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String roleCode; // 角色：STUDENT 或 TEACHER
}