package com.lab.project.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.common.response.Result;
import com.lab.project.entity.ExpProject;
import com.lab.project.entity.SysUser;
import com.lab.project.service.ExpProjectService;
import com.lab.api.client.UserFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/project/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ExpProjectService projectService;
    // 🌟 核心修改：注入 Feign 客户端，而不是直接注入 Service
    private final UserFeignClient userFeignClient;

    @GetMapping("/stat")
    public Result<Map<String, Object>> getDashboardStat() {
        Map<String, Object> statData = new HashMap<>();

        // 1. 申报总数
        long totalProjects = projectService.count();
        statData.put("totalProjects", totalProjects);

        // 2. 项目通过率
        long passedProjects = projectService.count(new LambdaQueryWrapper<ExpProject>()
                .eq(ExpProject::getAuditStatus, "PASSED"));
        String passRate = totalProjects == 0 ? "0%" :
                String.format("%.1f", (double) passedProjects / totalProjects * 100) + "%";
        statData.put("passRate", passRate);

        // 3. 高危风险拦截数
        long highRiskCount = projectService.count(new LambdaQueryWrapper<ExpProject>()
                .in(ExpProject::getRiskLevel, "HIGH", "EXTREME"));
        statData.put("highRiskCount", highRiskCount);

        // ====================================================
        // 🌟 4. 核心跨服务调用：通过 OpenFeign 找 risk-auth 要数据
        // ====================================================
        try {
            Result<Map<String, Long>> userStatResult = userFeignClient.getUserStat();
            if (userStatResult != null && userStatResult.getData() != null) {
                Map<String, Long> userMap = userStatResult.getData();
                long totalUsers = userMap.getOrDefault("total", 0L);
                long qualifiedUsers = userMap.getOrDefault("qualified", 0L);

                String qualifiedRate = totalUsers == 0 ? "0%" :
                        String.format("%.1f", (double) qualifiedUsers / totalUsers * 100) + "%";
                statData.put("qualifiedRate", qualifiedRate);
            } else {
                statData.put("qualifiedRate", "数据异常");
            }
        } catch (Exception e) {
            // 降级处理：如果 Auth 服务挂了，大屏不能跟着死，给个默认值
            statData.put("qualifiedRate", "服务调用失败");
        }

        // ================= ECharts 图表所需数据 =================
        List<ExpProject> allProjects = projectService.list();

        Map<String, Long> riskDist = allProjects.stream()
                .collect(Collectors.groupingBy(ExpProject::getRiskLevel, Collectors.counting()));
        statData.put("riskDist", riskDist);

        Map<String, Long> typeDist = allProjects.stream()
                .collect(Collectors.groupingBy(ExpProject::getExpType, Collectors.counting()));
        statData.put("typeDist", typeDist);

        return Result.success(statData, "获取大屏数据成功");
    }
}