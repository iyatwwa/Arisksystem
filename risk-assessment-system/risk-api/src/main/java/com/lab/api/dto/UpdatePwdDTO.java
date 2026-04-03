package com.lab.api.dto;


import lombok.Data;

@Data
public class UpdatePwdDTO {
    private String oldPassword;
    private String newPassword;
}