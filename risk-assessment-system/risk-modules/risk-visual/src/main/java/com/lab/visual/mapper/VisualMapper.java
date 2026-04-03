package com.lab.visual.mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface VisualMapper {

    /**
     * 统计各风险等级的项目数量 (用于 ECharts 饼图)
     */
    @Select("SELECT risk_level AS name, COUNT(*) AS value FROM exp_project GROUP BY risk_level")
    List<Map<String, Object>> countByRiskLevel();

    /**
     * 统计最近7天的项目申报趋势 (用于 ECharts 折线图)
     */
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count " +
            "FROM exp_project " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(create_time) ORDER BY date ASC")
    List<Map<String, Object>> countRecent7DaysTrend();

    /**
     * 统计涉及危化品与不涉及的数量对比 (用于 ECharts 柱状图)
     */
    @Select("SELECT IF(has_danger_chemical=1, '涉及危化品', '常规项目') AS category, COUNT(*) AS num " +
            "FROM exp_project GROUP BY has_danger_chemical")
    List<Map<String, Object>> countDangerChemical();
}
