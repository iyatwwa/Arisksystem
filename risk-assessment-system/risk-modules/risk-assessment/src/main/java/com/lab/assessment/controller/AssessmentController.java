package com.lab.assessment.controller;


import com.lab.assessment.service.impl.AssessmentServiceImpl;
import com.lab.common.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 智能风险评估对外接口
 */
@Slf4j
@RestController
@RequestMapping("/assess")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentServiceImpl assessmentService;

    /**
     * 触发项目评估 (供 risk-project 服务通过 Feign 远程调用)
     * * @param projectId 实验项目主键ID
     * @return 统一返回结果，data 中包含最终的风险等级 (HIGH, MID, LOW 等)
     */
    @PostMapping("/doAssess")
    public Result<String> doAssess(@RequestParam("projectId") Long projectId) {
        log.info(">>> 接收到项目评估请求，项目ID: {}", projectId);
        try {
            // 调用 Service 层执行评估逻辑 (内部包含了 Drools 规则匹配)
            String riskLevel = assessmentService.executeAssessment(projectId);
            log.info("<<< 项目ID: {} 评估完成，输出风险等级: {}", projectId, riskLevel);

            return Result.success(riskLevel, "智能评估执行成功");

        } catch (Exception e) {
            log.error("xxx 项目ID: {} 评估过程发生异常: ", projectId, e);
            // 出现异常时返回统一错误格式
            return Result.fail("评估失败: " + e.getMessage());
        }
    }
}