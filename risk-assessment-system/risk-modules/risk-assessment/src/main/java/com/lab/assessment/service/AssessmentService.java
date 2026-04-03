package com.lab.assessment.service;


/**
 * 智能风险评估核心服务接口
 */
public interface AssessmentService {

    /**
     * 执行智能风险评估核心逻辑
     * * 业务流程：
     * 1. 聚合项目与人员基础数据
     * 2. 执行 Drools 规则引擎（硬性资质一票否决/初筛）
     * 3. (后续扩展) 调用 Python 算法服务进行 AHP-LEC 深度量化打分
     *
     * @param projectId 需要评估的实验项目ID
     * @return 评估得出的综合风险等级 (例如: LOW, MID, HIGH)
     */
    String executeAssessment(Long projectId);
}