package com.lab.api.client;


import com.lab.api.dto.UserDTO;
import com.lab.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户与认证服务 Feign 客户端
 */
@FeignClient(name = "risk-auth", contextId = "userClient", path = "/user")
public interface UserFeignClient {

    /**
     * 根据用户 ID 获取用户资质与基础信息
     */
    @GetMapping("/info/{id}")
    Result<UserDTO> getUserById(@PathVariable("id") Long id);
}
