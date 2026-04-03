package com.lab.api.client;

import com.lab.api.dto.ProjectDTO;
import com.lab.common.response.Result;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 实验项目服务 Feign 客户端
 * name = "risk-project" 是提供该接口的微服务名称
 * contextId 用于防止存在多个相同的 FeignClient 时发生 Bean 冲突
 */
@FeignClient(name = "risk-project", contextId = "projectClient", path = "/project")
public interface ProjectFeignClient {

    /**
     * 根据项目 ID 获取项目详情
     */
    @GetMapping("/detail/{id}")
    Result<ProjectDTO> getProjectById(@PathVariable("id") Long id);
}
