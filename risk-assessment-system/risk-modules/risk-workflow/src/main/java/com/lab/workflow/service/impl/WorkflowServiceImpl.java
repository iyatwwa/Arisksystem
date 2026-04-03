package com.lab.workflow.service.impl;

import com.lab.common.exception.BusinessException;
import com.lab.workflow.service.WorkflowService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowServiceImpl implements WorkflowService {

    private final RuntimeService runtimeService;
    private final TaskService taskService;

    /**
     * 根据风险等级动态启动审批流程
     * @param projectId 项目ID
     * @param riskLevel 风险等级 (LOW, MID, HIGH)
     */
    public void startApprovalProcess(Long projectId, String riskLevel) {
        // 1. 设置流程变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("projectId", projectId);
        variables.put("riskLevel", riskLevel);

        // 动态决定审批节点 (此处可在BPMN文件中配置网关，也可以在这里动态传参给BPMN的分配人)
        if ("LOW".equals(riskLevel)) {
            variables.put("needExpertAudit", false);
            log.info("低风险项目，启动简易审批流...");
        } else if ("HIGH".equals(riskLevel) || "EXTREME".equals(riskLevel)) {
            variables.put("needExpertAudit", true);
            log.info("高风险项目，启动多级严格审批流...");
        } else {
            variables.put("needExpertAudit", false);
        }

        // 2. 启动流程实例 (假设BPMN文件定义的Process ID为 'riskApprovalProcess')
        try {
            runtimeService.startProcessInstanceByKey("riskApprovalProcess", String.valueOf(projectId), variables);
            log.info("项目 {} 的审批流程已成功启动", projectId);
        } catch (Exception e) {
            log.error("工作流启动失败", e);
            throw new BusinessException("工作流引擎异常，无法启动审批");
        }
    }

    /**
     * 查询指定角色的待办任务
     * @param assignee 办理人账号或角色组
     */
    public List<Map<String, Object>> getPendingTasks(String assignee) {
        List<Task> tasks = taskService.createTaskQuery()
                .taskAssignee(assignee)
                .orderByTaskCreateTime().desc()
                .list();

        // 转换为返回给前端的DTO格式
        return tasks.stream().map(task -> {
            Map<String, Object> map = new HashMap<>();
            map.put("taskId", task.getId());
            map.put("taskName", task.getName());
            map.put("projectId", taskService.getVariable(task.getId(), "projectId"));
            map.put("createTime", task.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }

    /**
     * 完成审批任务
     */
    public void completeTask(String taskId, boolean approved, String comment) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approved);
        variables.put("auditComment", comment);

        taskService.complete(taskId, variables);
        log.info("任务 {} 已完成，审批结果: {}", taskId, approved ? "通过" : "驳回");
        // TODO: 可在此处发消息到 MQ，通知 risk-project 更新项目的最终 audit_status 状态
    }
}
