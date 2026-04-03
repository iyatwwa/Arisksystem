package com.lab.assessment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 智能风险评估服务启动类
 */
// 同样需要扩大包扫描范围，以引入公共配置
@SpringBootApplication(scanBasePackages = {"com.lab"},exclude = {DataSourceAutoConfiguration.class})
@EnableDiscoveryClient // 开启 Nacos 服务注册与发现
@EnableFeignClients(basePackages = "com.lab.api.client") // 允许调用 risk-project 和 risk-auth
public class AssessmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AssessmentApplication.class, args);
        System.out.println("=======================================================");
        System.out.println("||      智能风险评估服务 (risk-assessment) 启动成功      ||");
        System.out.println("=======================================================");
    }
}
