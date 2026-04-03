package com.lab.assessment.domain.python;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PythonAssessResponse {
    @JsonProperty("project_id")
    private Long projectId;

    @JsonProperty("comprehensive_score")
    private Double comprehensiveScore;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("cr_value")
    private Double crValue;

    private String advice;
}
