package com.lab.assessment.domain.python;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class PythonAssessRequest {
    @JsonProperty("project_id")
    private Long projectId;

    private List<FactorLEC> factors;

    @JsonProperty("ahp_matrix")
    private List<Double> ahpMatrix;
}