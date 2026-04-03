package com.lab.visual.controller;


import com.lab.common.response.Result;
import com.lab.visual.mapper.VisualMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/visual")
@RequiredArgsConstructor
public class VisualController {

    private final VisualMapper visualMapper;

    /**
     * 获取大屏所需的所有核心指标聚合数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> dashboardData = new HashMap<>();

        // 1. 风险等级分布 (饼图数据)
        dashboardData.put("riskLevelDistribution", visualMapper.countByRiskLevel());

        // 2. 近7日申报趋势 (折线图数据)
        dashboardData.put("dailyTrend", visualMapper.countRecent7DaysTrend());

        // 3. 危化品占比 (柱状图/环形图数据)
        dashboardData.put("dangerChemicalStats", visualMapper.countDangerChemical());

        return Result.success(dashboardData, "数据大屏指标获取成功");
    }
}