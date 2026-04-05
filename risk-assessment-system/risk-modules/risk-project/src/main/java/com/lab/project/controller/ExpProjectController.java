package com.lab.project.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.api.dto.AssessmentResultDTO;
import com.lab.api.dto.AuditSubmitDTO;
import com.lab.api.dto.ExpProjectQueryDTO;
import com.lab.api.dto.ProjectQueryDTO;
import com.lab.common.response.Result;
import com.lab.project.client.PythonAssessmentClient;
import com.lab.project.entity.ExpProject;
import com.lab.project.service.ExpProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
@Slf4j
@RestController
@RequestMapping("/project")
@RequiredArgsConstructor
public class ExpProjectController {

    private final ExpProjectService expProjectService;
    private final PythonAssessmentClient pythonClient;// 注入 Feign 客户端

    /**
     * 🌟 新增：提供给 risk-assessment 或前端查询项目详情的接口
     */
    @GetMapping("/detail/{id}")
    public Result<ExpProject> getProjectById(@PathVariable("id") Long id) {
        ExpProject project = expProjectService.getById(id);
        if (project == null) {
            return Result.fail("项目不存在");
        }
        return Result.success(project, "查询成功");
    }

    /**
     * 🌟 分页查询实验项目列表 (支持安全员数据隔离)
     */
    @PostMapping("/page")
    public Result<Page<ExpProject>> getProjectPage(@RequestBody ExpProjectQueryDTO queryDTO, HttpServletRequest request) {

        // 构建 MyBatis-Plus 的分页对象
        Page<ExpProject> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());

        // 将分页对象、前端查询条件、以及请求头(包含网关注入的角色和负责类型)一起交给 Service
        Page<ExpProject> result = expProjectService.getPendingList(page, queryDTO, request);

        return Result.success(result, "查询列表成功");
    }
    /**
     * 🌟 新增：管理员提交审批结果
     */
    @PostMapping("/audit")
    public Result<Void> submitAuditResult(@RequestBody AuditSubmitDTO dto) {
        expProjectService.auditProject(dto);
        return Result.success(null, "审批结果已成功记录！");
    }
    /**
     * 🌟 接收前端的表单提交
     */
    @PostMapping("/submit")
    public Result<Long> submitProject(@RequestBody ExpProject project,HttpServletRequest request) {
        // ==========================================
        // 🌟新增：从请求头获取真实的当前登录用户 ID
        // ==========================================
        String userIdStr = request.getHeader("X-User-Id");
        if (userIdStr != null && !userIdStr.isEmpty()) {
            project.setApplicantId(Long.parseLong(userIdStr));
        } else {
            // 兜底防御：如果没有拿到用户信息，直接阻断，防止产生脏数据
            throw new RuntimeException("非法请求：未获取到当前登录用户信息，请重新登录！");
        }
        // 1. 设置初始状态
        project.setAuditStatus("PENDING");

        // 🌟 2. 跨语言呼叫 Python AI 引擎进行深度 AHP-LEC 评估
        try {
            log.info("正在向 Python 引擎发送评估请求...");
            // 发起 HTTP 请求，Java 对象会被自动序列化为 JSON 发给 Python
            AssessmentResultDTO aiResult = pythonClient.getRiskAssessment(project);

            log.info("Python 引擎评估完成，风险等级：{}，综合得分：{}",
                    aiResult.getRiskLevel(), aiResult.getFinalScore());

            // 将 AI 算出的终极风险等级赋给当前项目
            project.setRiskLevel(aiResult.getRiskLevel());

            // 如果你在数据库加了 final_score 和 advice 字段，这里也可以顺便存起来
            // project.setFinalScore(aiResult.getFinalScore());
            // project.setAiAdvice(aiResult.getAdvice());

        } catch (Exception e) {
            // 微服务经典容错机制：如果 Python 服务挂了或者网络抖动，不能让整个申报流程死掉
            log.error("调用 Python 评估引擎失败，触发熔断降级策略", e);
            project.setRiskLevel("HIGH"); // 降级策略：默认给予高风险，交由人工严审
        }

        // 3. 落库保存
        expProjectService.save(project);

        return Result.success(project.getId(), "项目申报成功，智能评估已完成！");
    }

    /**
     * 🌟 全量分页查询实验项目列表 (支持多条件组合与数据隔离)
     */
    @PostMapping("/queryList")
    public Result<Page<ExpProject>> queryProjectList(@RequestBody ExpProjectQueryDTO queryDTO, HttpServletRequest request) {
        Page<ExpProject> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        Page<ExpProject> result = expProjectService.queryAllList(page, queryDTO, request);
        return Result.success(result, "全量查询成功");
    }

}
