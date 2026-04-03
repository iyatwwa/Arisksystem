package com.lab.workflow.service;

import java.util.List;
import java.util.Map;

public interface WorkflowService {
    /**
     * 根据风险等级动态启动审批流程
     * @param projectId 项目ID
     * @param riskLevel 风险等级 (LOW, MID, HIGH)
     */
    void startApprovalProcess(Long projectId, String riskLevel);

    /**
     * 查询指定角色的待办任务
     * @param assignee 办理人账号或角色组
     * @return 任务列表
     */
    List<Map<String, Object>> getPendingTasks(String assignee);

    /**
     * 完成审批任务
     * @param taskId 任务ID
     * @param approved 是否通过
     * @param comment 审批意见
     */
    void completeTask(String taskId, boolean approved, String comment);
}
