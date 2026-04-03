package com.lab.api.dto;


import lombok.Data;

@Data
public class ProjectDTO {
    private Long id;
    private String projectName;
    private Long applicantId;
    private String expType;
    private Boolean hasDangerChemical;
    private String riskLevel;
    private String auditStatus;
}