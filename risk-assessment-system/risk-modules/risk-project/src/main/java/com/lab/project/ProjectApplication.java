package com.lab.project;

import com.lab.api.client.AssessmentFeignClient;
import com.lab.api.client.ProjectFeignClient;
import com.lab.api.client.UserFeignClient;
import com.lab.project.client.PythonAssessmentClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 实验项目管理服务启动类
 */
// 扩大包扫描范围，确保能扫描到 risk-common 模块下的配置类和全局异常拦截器
@SpringBootApplication(scanBasePackages = {"com.lab"})
@EnableDiscoveryClient // 开启 Nacos 服务注册与发现
@EnableFeignClients(clients = {
        AssessmentFeignClient.class,
        UserFeignClient.class,
        PythonAssessmentClient.class
}) // 开启 OpenFeign 并指定客户端接口所在的包
@MapperScan("com.lab.project.mapper") // 扫描 MyBatis-Plus 的 Mapper 接口
public class ProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectApplication.class, args);
        System.out.println("=======================================================");
        System.out.println("||       实验项目管理服务 (risk-project) 启动成功        ||");
        System.out.println("=======================================================");
    }
}
