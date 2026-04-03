package com.lab.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 认证与用户中心服务启动类
 */
// 同样扩大扫描范围，确保能用到 risk-common 里的全局异常拦截和统一返回格式
@SpringBootApplication(scanBasePackages = {"com.lab"})
@EnableDiscoveryClient // 开启 Nacos 服务注册与发现
@MapperScan("com.lab.project.mapper") // 扫描当前模块下的 MyBatis-Plus Mapper 接口
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        System.out.println("=======================================================");
        System.out.println("||       认证与用户中心服务 (risk-auth) 启动成功         ||");
        System.out.println("=======================================================");
    }
}
