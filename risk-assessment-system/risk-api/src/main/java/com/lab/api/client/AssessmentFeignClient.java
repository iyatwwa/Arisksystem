package com.lab.api.client;

import com.lab.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "risk-assessment", contextId = "assessmentClient", path = "/assess")
public interface AssessmentFeignClient {

    /**
     * 触发智能风险评估
     */
    @PostMapping("/doAssess")
    Result<String> doAssess(@RequestParam("projectId") Long projectId);
}
