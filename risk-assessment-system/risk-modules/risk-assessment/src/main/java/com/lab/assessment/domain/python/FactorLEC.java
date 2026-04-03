package com.lab.assessment.domain.python;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FactorLEC {
    @JsonProperty("factor_name")
    private String factorName;

    @JsonProperty("l_value")
    private Double lValue;

    @JsonProperty("e_value")
    private Double eValue;

    @JsonProperty("c_value")
    private Double cValue;

    public FactorLEC(String factorName, Double lValue, Double eValue, Double cValue) {
        this.factorName = factorName;
        this.lValue = lValue;
        this.eValue = eValue;
        this.cValue = cValue;
    }
}