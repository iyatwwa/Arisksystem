package com.lab.api.dto;
import lombok.Data;

@Data
public class AuditSubmitDTO {
    private Long projectId;
    private Boolean isPass; // true: 同意, false: 驳回
    private String auditComment;
}