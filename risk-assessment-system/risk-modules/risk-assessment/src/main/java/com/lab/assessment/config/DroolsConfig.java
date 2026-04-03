package com.lab.assessment.config;

import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.KieModule;
import org.kie.api.runtime.KieContainer;
import org.kie.internal.io.ResourceFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Drools 规则引擎核心配置类
 */
@Configuration
public class DroolsConfig {

    // 指定规则文件所在的类路径目录 (对应 src/main/resources/rules/)
    private static final String RULES_PATH = "rules/";

    @Bean
    public KieContainer kieContainer() {
        // 1. 获取 KieServices 实例
        KieServices kieServices = KieServices.Factory.get();

        // 2. 创建一个虚拟的文件系统，用于加载规则文件
        KieFileSystem kieFileSystem = kieServices.newKieFileSystem();

        // 3. 加载指定的规则文件 (前面我们写的 risk_rule.drl)
        // 注意：如果以后有多个规则文件，这里可以写一个循环扫描机制，目前暂时硬编码指定单个文件
        kieFileSystem.write(ResourceFactory.newClassPathResource(RULES_PATH + "risk_rule.drl"));

        // 4. 构建所有规则
        KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem);
        kieBuilder.buildAll();

        // 5. 获取编译后的模块并生成 KieContainer 供全局使用
        KieModule kieModule = kieBuilder.getKieModule();
        return kieServices.newKieContainer(kieModule.getReleaseId());
    }
}